/*
 * Copyright 2021-2026 original authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package example.smoke

import groovy.transform.CompileStatic
import example.readback.InputValueReadbackAssertions
import io.micronaut.context.ApplicationContext
import io.micronaut.graphql.tools.client.GraphQLHttpClient
import io.micronaut.graphql.tools.client.GraphQLRequest
import io.micronaut.graphql.tools.client.GraphQLResponse
import io.micronaut.graphql.tools.client.GraphQLSession
import io.micronaut.graphql.tools.client.OperationType
import io.micronaut.http.HttpRequest
import io.micronaut.http.client.HttpClient
import io.micronaut.serde.ObjectMapper

import java.net.URI
import java.util.Map
import java.util.Objects

/**
 * The native smoke test of the client (#681): Spock cannot run in a native image, so this executable runs the scenarios of the
 * client tests of the `serdeTest` source set against the native application and a cookie response fixture.
 * Their addresses are passed as arguments. It exits with a non-zero status on the first failure.
 */
@CompileStatic
class ClientSmoke {

    static void main(String[] args) {
        String url = args[0]
        URI firstEndpoint = URI.create(args[2])
        URI secondEndpoint = URI.create(args[3])
        int status = 1
        URI address = URI.create(url)
        ApplicationContext context = null
        try {
            int programmaticScenarios = programmaticClient(firstEndpoint, secondEndpoint)
            // a client of the path "/" resolves against the server address of the configuration; a client of a service id, against its urls
            context = ApplicationContext.run([
                    'micronaut.server.host'               : address.host,
                    'micronaut.server.port'               : address.port,
                    'micronaut.http.services.example.urls': url,
                    'micronaut.http.services.generated.urls': url,
                    'micronaut.http.services.cookie-limits.urls': args[1],
                    'micronaut.graphql.tools.client.max-session-cookies': 2,
                    'micronaut.graphql.tools.client.max-session-cookie-bytes': 8
            ] as Map<String, Object>)
            int scenarios = context.getBean(SmokeScenarios).run() + programmaticScenarios
            scenarios += InputValueReadbackAssertions.verify(context.getBean(ObjectMapper))
            System.out.println("Client smoke test passed: ${scenarios} scenarios against ${url}")
            status = 0
        } catch (Throwable failure) {
            failure.printStackTrace(System.out)
        } finally {
            context?.close()
        }
        System.exit(status)
    }

    private static int programmaticClient(URI firstEndpoint, URI secondEndpoint) {
        ObjectMapper.CloseableObjectMapper mapper = null
        HttpClient borrowedTransport = null
        GraphQLHttpClient.Managed firstClient = null
        GraphQLHttpClient.Managed secondClient = null
        try {
            mapper = ObjectMapper.create(Map.of(), 'io.micronaut.graphql.tools.client')
            borrowedTransport = HttpClient.create(firstEndpoint.resolve('/').toURL())
            firstClient = GraphQLHttpClient.builder()
                    .endpoint(firstEndpoint)
                    .objectMapper(mapper)
                    .httpClient(borrowedTransport)
                    .sessionHeaders(Map.of('X-Client', 'programmatic', 'X-Mode', 'default'))
                    .build()
            GraphQLSession firstSession = firstClient.newSession(Map.of('x-mode', 'first', 'X-Session', 'alpha'))
            GraphQLSession secondSession = firstClient.newSession(Map.of('X-Session', 'beta'))

            secondClient = GraphQLHttpClient.builder()
                    .endpoint(secondEndpoint)
                    .objectMapper(mapper)
                    .sessionHeaders(Map.of('X-Client', 'other', 'X-Mode', 'second', 'X-Session', 'other'))
                    .build()
            GraphQLSession otherEndpointSession = secondClient.newSession()

            GraphQLRequest<Map<String, Object>> read = GraphQLRequest.builder()
                    .document('query Read { endpoint client mode session cookie }')
                    .build()
            GraphQLRequest<Map<String, Object>> change = GraphQLRequest.builder()
                    .document('mutation Change { changed }')
                    .operationType(OperationType.MUTATION)
                    .build()
            GraphQLRequest<Map<String, Object>> partial = GraphQLRequest.builder().document('query Partial { available }').build()

            Map<String, Object> first = firstSession.executeBlocking(read).dataOrThrow()
            Map<String, Object> second = secondSession.executeBlocking(read).dataOrThrow()
            Map<String, Object> firstAgain = firstSession.executeBlocking(read).dataOrThrow()
            Map<String, Object> secondAgain = secondSession.executeBlocking(read).dataOrThrow()
            Map<String, Object> otherEndpoint = otherEndpointSession.executeBlocking(read).dataOrThrow()
            Map<String, Object> otherEndpointAgain = otherEndpointSession.executeBlocking(read).dataOrThrow()

            expect('the first endpoint', first.get('endpoint'), 'first')
            expect('a fixed header', first.get('client'), 'programmatic')
            expect('a session header overrides the default', first.get('mode'), 'first')
            expect('a session header', first.get('session'), 'alpha')
            expect('no cookie before the first response', first.get('cookie'), null)
            expect('the default session header', second.get('mode'), 'default')
            expect('the second session header', second.get('session'), 'beta')
            expect('sessions start without cookies', second.get('cookie'), null)
            expect('the first session keeps its cookie', firstAgain.get('cookie'), 'session=alpha')
            expect('the second session keeps its own cookie', secondAgain.get('cookie'), 'session=beta')
            expect('the second endpoint', otherEndpoint.get('endpoint'), 'second')
            expect('the second client default header', otherEndpoint.get('mode'), 'second')
            expect('the second endpoint starts without cookies', otherEndpoint.get('cookie'), null)
            expect('the second client keeps an independent cookie', otherEndpointAgain.get('cookie'), 'session=other')

            expect('a programmatic mutation', firstClient.executeBlocking(change).dataOrThrow(), Map.of('changed', true))
            GraphQLResponse<Map<String, Object>> partialResponse = firstClient.executeBlocking(partial)
            expect('partial response status', partialResponse.httpResponse().code(), 502)
            expect('partial response data', partialResponse.data().get('available'), 'partial')
            expect('partial response error', partialResponse.errors().first().message(), 'field unavailable')
            expect('partial response error path', partialResponse.errors().first().path(), ['available'] as List<Object>)

            firstClient.close()
            firstClient = null
            expect('the borrowed transport remains open',
                    borrowedTransport.toBlocking().exchange(HttpRequest.GET(firstEndpoint), String).code(), 200)
            System.out.println('Programmatic client scenario passed before application startup')
            return 1
        } finally {
            firstClient?.close()
            secondClient?.close()
            borrowedTransport?.close()
            mapper?.close()
        }
    }

    private static void expect(String scenario, Object actual, Object expected) {
        if (!Objects.equals(actual, expected)) {
            throw new IllegalStateException("${scenario}: expected <${expected}> but was <${actual}>")
        }
    }
}

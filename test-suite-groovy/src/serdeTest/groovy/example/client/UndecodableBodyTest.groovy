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
package example.client

import com.sun.net.httpserver.HttpServer
import io.micronaut.graphql.tools.client.GraphQLHttpClient
import io.micronaut.graphql.tools.client.GraphQLRequest
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.exceptions.GraphQLClientException
import io.micronaut.graphql.tools.client.exceptions.GraphQLTransportException
import io.micronaut.test.extensions.spock.annotation.MicronautTest
import io.micronaut.test.support.TestPropertyProvider
import jakarta.inject.Inject
import spock.lang.Specification

import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

@MicronautTest
class UndecodableBodyTest extends Specification implements TestPropertyProvider {

    static HttpServer server
    static volatile int status = 200
    static volatile String body = ''

    @Inject
    @GraphQLClient('proxy')
    GraphQLHttpClient client

    @Override
    Map<String, String> getProperties() {
        if (server != null) {
            return props()
        }
        server = HttpServer.create(new InetSocketAddress('localhost', 0), 0)
        server.createContext('/') { exchange ->
            byte[] bytes = body.getBytes('UTF-8')
            exchange.responseHeaders.add('Content-Type', 'application/json')
            exchange.sendResponseHeaders(status, bytes.length)
            exchange.responseBody.write(bytes)
            exchange.close()
        }
        server.start()
        props()
    }

    private static Map<String, String> props() {
        ['micronaut.server.port': '-1', 'micronaut.http.services.proxy.read-timeout': '30s',
         'micronaut.http.services.proxy.url': "http://localhost:${server.address.port}".toString()]
    }

    def cleanupSpec() {
        server?.stop(0)
    }

    private Throwable failureOfASessionCall(int answerStatus, String answerBody) {
        status = answerStatus
        body = answerBody
        def session = client.newSession()
        def executor = Executors.newSingleThreadExecutor()
        try {
            executor.submit { session.executeBlocking(GraphQLRequest.builder().document('{ a }').build()) }.get(2, TimeUnit.SECONDS)
            null
        } catch (ExecutionException e) {
            e.cause
        } finally {
            executor.shutdownNow()
        }
    }

    def 'a plain text body declared as JSON on a failure status is a transport failure'() {
        when:
        // tag::plain-body[]
        def e = failureOfASessionCall(502, 'Bad Gateway')

        then:
        e instanceof GraphQLTransportException
        e.status == 502
        e.body == 'Bad Gateway'
        e.headers.get('Content-Type').startsWith('application/json')
        // end::plain-body[]
    }

    def 'the body of a failure is bounded'() {
        when:
        def e = failureOfASessionCall(502, 'x' * 100000)

        then:
        e instanceof GraphQLTransportException
        e.body.length() == GraphQLTransportException.MAX_BODY_LENGTH
    }

    def 'a success status with an invalid JSON body is a decode error'() {
        when:
        def e = failureOfASessionCall(200, '{"data": nope}')

        then:
        e instanceof GraphQLClientException
        e.code == 'decode-error'
    }

    def 'a success status with a plain text body is a transport failure'() {
        when:
        def e = failureOfASessionCall(200, 'OK')

        then:
        e instanceof GraphQLTransportException
        e.status == 200
        e.body == 'OK'
    }

    def 'a GraphQL body on a failure status is a response'() {
        given:
        status = 502
        body = '{"errors":[{"message":"upstream"}]}'

        when:
        def response = client.executeBlocking(GraphQLRequest.builder().document('{ a }').build())

        then:
        response.httpResponse().code() == 502
        response.errors()[0].message() == 'upstream'
    }
}

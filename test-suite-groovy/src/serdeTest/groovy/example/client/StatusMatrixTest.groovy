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
import io.micronaut.graphql.tools.client.GraphQLError
import io.micronaut.graphql.tools.client.GraphQLHttpClient
import io.micronaut.graphql.tools.client.GraphQLRequest
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.exceptions.GraphQLTransportException
import io.micronaut.test.extensions.spock.annotation.MicronautTest
import io.micronaut.test.support.TestPropertyProvider
import jakarta.inject.Inject
import spock.lang.Specification

@MicronautTest
class StatusMatrixTest extends Specification implements TestPropertyProvider {

    static final List<Integer> STATUSES = [200, 299, 300, 302, 400, 401, 403, 404, 405, 429, 500, 502, 503]
    static final String GRAPHQL = '{"data":{"a":1}}'
    static final List<String> NOT_GRAPHQL = ['{"message":"Not GraphQL"}', '<html>oops</html>', 'Bad Gateway', '']

    static HttpServer server
    static volatile int status = 200
    static volatile String body = ''

    @Inject
    @GraphQLClient('matrix')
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
            exchange.responseHeaders.add('X-Probe', "status-${status}".toString())
            exchange.sendResponseHeaders(status, bytes.length == 0 ? -1L : (long) bytes.length)
            if (bytes.length > 0) {
                exchange.responseBody.write(bytes)
            }
            exchange.close()
        }
        server.start()
        props()
    }

    private static Map<String, String> props() {
        ['micronaut.server.port': '-1', 'micronaut.http.services.matrix.read-timeout': '30s',
         'micronaut.http.services.matrix.url': "http://localhost:${server.address.port}".toString()]
    }

    def cleanupSpec() {
        server?.stop(0)
    }

    private static boolean isResponse(int s) {
        (s >= 200 && s < 300) || (s >= 400 && s < 600 && s != 404)
    }

    private send(int answerStatus, String answerBody) {
        status = answerStatus
        body = answerBody
        client.executeBlocking(GraphQLRequest.builder().document('{ a }').build())
    }

    private GraphQLTransportException transportFailure(int s, String raw) {
        try {
            send(s, raw)
        } catch (GraphQLTransportException e) {
            return e
        }
        null
    }

    private void assertTransportFailure(int s, String raw) {
        def e = transportFailure(s, raw)
        assert e != null: "status $s"
        assert e.status == s
        assert e.headers.get('X-Probe') == "status-$s".toString()
        assert e.body == raw.take(GraphQLTransportException.MAX_BODY_LENGTH)
    }

    def 'a GraphQL body is a response or a transport failure by status'() {
        expect:
        STATUSES.each { s ->
            if (isResponse(s)) {
                def response = send(s, GRAPHQL)
                assert response.httpResponse().code() == s
                assert response.httpResponse().headers.get('X-Probe') == "status-$s".toString()
                assert response.data().a == 1
            } else {
                assertTransportFailure(s, GRAPHQL)
            }
        }
    }

    def 'a body that is not GraphQL is a transport failure on every status'() {
        expect:
        STATUSES.each { s -> NOT_GRAPHQL.each { raw -> assertTransportFailure(s, raw) } }
    }

    def 'error entries expose JavaBean getters'() {
        given:
        def json = '''{"errors":[{"message":"Unavailable","locations":[{"line":2,"column":3}],"path":["a",1],
                "extensions":{"code":"UNAVAILABLE"}},{}]}'''

        when:
        def response = send(200, json)
        def (error, empty) = response.getErrors()

        then:
        error.getMessage() == 'Unavailable'
        error.getLocations() == [new GraphQLError.Location(2, 3)]
        error.getLocations()[0].getLine() == 2
        error.getLocations()[0].getColumn() == 3
        error.getPath() == ['a', 1]
        error.getExtensions() == [code: 'UNAVAILABLE']
        error.message == error.getMessage()
        error.locations == error.getLocations()
        error.path == error.getPath()
        error.extensions == error.getExtensions()
        error.locations[0].line == 2
        error.locations[0].column == 3

        empty.getMessage() == ''
        empty.getLocations() == []
        empty.getPath() == []
        empty.getExtensions() == [:]
    }

    def 'a long body is cut to the bound on every status'() {
        expect:
        STATUSES.each { s ->
            assertTransportFailure(s, 'x' * 100000)
            assert transportFailure(s, 'x' * 100000).body.length() == GraphQLTransportException.MAX_BODY_LENGTH
        }
    }
}

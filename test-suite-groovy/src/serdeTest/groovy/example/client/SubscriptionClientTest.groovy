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

import groovy.transform.Canonical
import io.micronaut.graphql.tools.client.GraphQLRequest
import io.micronaut.graphql.tools.client.GraphQLResponse
import io.micronaut.graphql.tools.client.GraphQLWebSocketClient
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.exceptions.GraphQLConnectionRejectedException
import io.micronaut.graphql.tools.client.exceptions.GraphQLConnectionTimeoutException
import io.micronaut.graphql.tools.client.exceptions.GraphQLSubprotocolException
import io.micronaut.graphql.tools.client.exceptions.GraphQLSubscriptionException
import io.micronaut.serde.annotation.Serdeable
import io.micronaut.test.extensions.spock.annotation.MicronautTest
import jakarta.inject.Inject
import reactor.core.publisher.Flux
import spock.lang.IgnoreIf
import spock.lang.Specification
import spock.util.concurrent.PollingConditions

import java.time.Duration

// the JDK HTTP client has no WebSocket support
@IgnoreIf({ System.getProperty('graphql.test.http-client') == 'jdk' })
@MicronautTest
class SubscriptionClientTest extends Specification {

    // tag::models[]
    @Serdeable
    @Canonical
    static class Tick {
        int ticks
    }

    @Serdeable
    @Canonical
    static class Credentials {
        String token
    }
    // end::models[]

    // tag::client[]
    @Inject
    @GraphQLClient(id = '/', webSocketEndpoint = '/subscriptions')
    GraphQLWebSocketClient client
    // end::client[]

    @Inject
    @GraphQLClient(id = '/', webSocketEndpoint = '/legacy-subscriptions')
    GraphQLWebSocketClient legacy

    private static final Duration WAIT = Duration.ofSeconds(10)

    def setup() {
        SubscriptionServer.reset()
    }

    private static GraphQLRequest<Tick> ticks(boolean hang) {
        GraphQLRequest.builder(Tick)
                .document('subscription Ticks($hang: Boolean) { ticks }')
                .operationName('Ticks')
                .variable('hang', hang)
                .build()
    }

    def 'an authenticated subscription streams the results'() {
        when:
        // tag::authenticated[]
        List<GraphQLResponse<Tick>> results = Flux.from(client.subscribe(ticks(false), new Credentials('secret')))
                .collectList().block(WAIT)

        then:
        results*.data() == [new Tick(1), new Tick(2), new Tick(3)]
        // end::authenticated[]
        SubscriptionServer.RECEIVED[0] == '{"type":"connection_init","payload":{"token":"secret"}}'
    }

    def 'a map is a connection payload too'() {
        expect:
        Flux.from(client.subscribe(ticks(false), [token: 'secret'])).collectList().block(WAIT).size() == 3
    }

    def 'a rejection is its own exception'() {
        when:
        // tag::rejected[]
        Flux.from(client.subscribe(ticks(false), new Credentials('wrong'))).blockLast(WAIT)

        then:
        GraphQLConnectionRejectedException rejected = thrown()
        rejected.closeCode == 4403
        // end::rejected[]
        rejected.code == 'connection-rejected'
    }

    def 'a missing acknowledgement is its own exception'() {
        when:
        // tag::ack-timeout[]
        Flux.from(client.subscribe(ticks(false), new Credentials('silent'))).blockLast(WAIT)

        then:
        GraphQLConnectionTimeoutException timeout = thrown()
        timeout.timeout == Duration.ofMillis(500)
        // end::ack-timeout[]
        timeout.code == 'connection-ack-timeout'
    }

    def 'a transport close code is reported with the code'() {
        when:
        // tag::close-code[]
        Flux.from(client.subscribe(ticks(false), new Credentials('expired'))).blockLast(WAIT)

        then:
        GraphQLSubscriptionException closed = thrown()
        closed.closeCode == 4401
        // end::close-code[]
        closed.code == 'subscription-closed'
    }

    def 'cancelling sends complete and closes with normal closure'() {
        when:
        // tag::cancel[]
        List<GraphQLResponse<Tick>> first = Flux.from(client.subscribe(ticks(true), new Credentials('secret')))
                .take(1).collectList().block(WAIT)

        then:
        first*.data() == [new Tick(1)]
        // end::cancel[]
        new PollingConditions(timeout: 10).eventually {
            assert SubscriptionServer.CLOSES.contains(1000)
            assert SubscriptionServer.RECEIVED.last() == '{"id":"1","type":"complete"}'
        }
    }

    def 'a server that speaks another subprotocol is named'() {
        when:
        // tag::subprotocol[]
        Flux.from(legacy.subscribe(ticks(false))).blockLast(WAIT)

        then:
        GraphQLSubprotocolException mismatch = thrown()
        mismatch.offered == 'graphql-transport-ws'
        mismatch.negotiated == ''
        // end::subprotocol[]
        mismatch.message.contains('graphql-transport-ws')
    }
}

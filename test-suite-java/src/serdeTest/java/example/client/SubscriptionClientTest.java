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
package example.client;

import io.micronaut.graphql.tools.client.GraphQLRequest;
import io.micronaut.graphql.tools.client.GraphQLResponse;
import io.micronaut.graphql.tools.client.GraphQLWebSocketClient;
import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.graphql.tools.client.exceptions.GraphQLConnectionRejectedException;
import io.micronaut.graphql.tools.client.exceptions.GraphQLConnectionTimeoutException;
import io.micronaut.graphql.tools.client.exceptions.GraphQLSubprotocolException;
import io.micronaut.graphql.tools.client.exceptions.GraphQLSubscriptionException;
import io.micronaut.serde.annotation.Serdeable;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfSystemProperty;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// the JDK HTTP client has no WebSocket support
@DisabledIfSystemProperty(named = "graphql.test.http-client", matches = "jdk")
@MicronautTest
class SubscriptionClientTest {

    // tag::models[]
    @Serdeable
    record Tick(int ticks) {
    }

    @Serdeable
    record Credentials(String token) {
    }
    // end::models[]

    // tag::client[]
    @Inject
    @GraphQLClient(id = "/", webSocketEndpoint = "/subscriptions")
    GraphQLWebSocketClient client;
    // end::client[]

    @Inject
    @GraphQLClient(id = "/", webSocketEndpoint = "/legacy-subscriptions")
    GraphQLWebSocketClient legacy;

    private static final Duration WAIT = Duration.ofSeconds(10);
    private static final String COMPLETE = "{\"id\":\"1\",\"type\":\"complete\"}";

    @BeforeEach
    void reset() {
        SubscriptionServer.reset();
    }

    private static GraphQLRequest<Tick> ticks(boolean hang) {
        return GraphQLRequest.builder(Tick.class)
                .document("subscription Ticks($hang: Boolean) { ticks }")
                .operationName("Ticks")
                .variable("hang", hang)
                .build();
    }

    @Test
    void anAuthenticatedSubscriptionStreamsTheResults() {
        // tag::authenticated[]
        List<GraphQLResponse<Tick>> results = Flux.from(client.subscribe(ticks(false), new Credentials("secret")))
                .collectList().block(WAIT);

        assertEquals(List.of(new Tick(1), new Tick(2), new Tick(3)), results.stream().map(GraphQLResponse::data).toList());
        // end::authenticated[]
        assertEquals("{\"type\":\"connection_init\",\"payload\":{\"token\":\"secret\"}}", SubscriptionServer.RECEIVED.get(0));
    }

    @Test
    void aMapIsAConnectionPayloadToo() {
        List<GraphQLResponse<Tick>> results = Flux.from(client.subscribe(ticks(false), Map.of("token", "secret"))).collectList().block(WAIT);

        assertEquals(3, results.size());
    }

    @Test
    void aRejectionIsItsOwnException() {
        // tag::rejected[]
        GraphQLConnectionRejectedException rejected = assertThrows(GraphQLConnectionRejectedException.class,
                () -> Flux.from(client.subscribe(ticks(false), new Credentials("wrong"))).blockLast(WAIT));

        assertEquals(4403, rejected.getCloseCode());
        // end::rejected[]
        assertEquals("connection-rejected", rejected.getCode());
    }

    @Test
    void aMissingAcknowledgementIsItsOwnException() {
        // tag::ack-timeout[]
        GraphQLConnectionTimeoutException timeout = assertThrows(GraphQLConnectionTimeoutException.class,
                () -> Flux.from(client.subscribe(ticks(false), new Credentials("silent"))).blockLast(WAIT));

        assertEquals(Duration.ofMillis(500), timeout.getTimeout());
        // end::ack-timeout[]
        assertEquals("connection-ack-timeout", timeout.getCode());
    }

    @Test
    void aTransportCloseCodeIsReportedWithTheCode() {
        // tag::close-code[]
        GraphQLSubscriptionException closed = assertThrows(GraphQLSubscriptionException.class,
                () -> Flux.from(client.subscribe(ticks(false), new Credentials("expired"))).blockLast(WAIT));

        assertEquals(4401, closed.getCloseCode());
        // end::close-code[]
        assertEquals("subscription-closed", closed.getCode());
    }

    @Test
    void cancellingSendsCompleteAndClosesWithNormalClosure() throws InterruptedException {
        // tag::cancel[]
        List<GraphQLResponse<Tick>> first = Flux.from(client.subscribe(ticks(true), new Credentials("secret")))
                .take(1).collectList().block(WAIT);

        assertEquals(List.of(new Tick(1)), first.stream().map(GraphQLResponse::data).toList());
        // end::cancel[]
        long deadline = System.nanoTime() + WAIT.toNanos();
        while ((!SubscriptionServer.CLOSES.contains(1000) || !COMPLETE.equals(SubscriptionServer.RECEIVED.get(SubscriptionServer.RECEIVED.size() - 1)))
                && System.nanoTime() < deadline) {
            Thread.sleep(20);
        }
        assertTrue(SubscriptionServer.CLOSES.contains(1000));
        assertEquals(COMPLETE, SubscriptionServer.RECEIVED.get(SubscriptionServer.RECEIVED.size() - 1));
    }

    @Test
    void aServerThatSpeaksAnotherSubprotocolIsNamed() {
        // tag::subprotocol[]
        GraphQLSubprotocolException mismatch = assertThrows(GraphQLSubprotocolException.class,
                () -> Flux.from(legacy.subscribe(ticks(false))).blockLast(WAIT));

        assertEquals("graphql-transport-ws", mismatch.getOffered());
        assertEquals("", mismatch.getNegotiated());
        // end::subprotocol[]
        assertTrue(mismatch.getMessage().contains("graphql-transport-ws"));
    }
}

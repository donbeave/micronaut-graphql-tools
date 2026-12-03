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

import io.micronaut.context.annotation.Property;
import io.micronaut.graphql.tools.client.GraphQLRequest;
import io.micronaut.graphql.tools.client.GraphQLResponse;
import io.micronaut.graphql.tools.client.GraphQLWebSocketClient;
import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.graphql.tools.client.exceptions.GraphQLConnectionRejectedException;
import io.micronaut.graphql.tools.client.exceptions.GraphQLConnectionTimeoutException;
import io.micronaut.graphql.tools.client.exceptions.GraphQLSubprotocolException;
import io.micronaut.graphql.tools.client.exceptions.GraphQLSubscriptionException;
import io.micronaut.graphql.tools.client.exceptions.GraphQLSubscriptionOverflowException;
import io.micronaut.serde.annotation.Serdeable;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfSystemProperty;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// the JDK HTTP client has no WebSocket support
@DisabledIfSystemProperty(named = "graphql.test.http-client", matches = "jdk")
@MicronautTest
@Property(name = "micronaut.graphql.tools.client.subscriptions.max-pending-results", value = "2")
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

    private static GraphQLRequest<Tick> ticks(boolean hang, String label) {
        return ticks(hang, label, 3);
    }

    private static GraphQLRequest<Tick> ticks(boolean hang, String label, int count) {
        return GraphQLRequest.builder(Tick.class)
                .document("subscription Ticks($hang: Boolean, $label: String, $count: Int) { ticks }")
                .operationName("Ticks")
                .variable("hang", hang)
                .variable("label", label)
                .variable("count", count)
                .build();
    }

    private static GraphQLRequest<Tick> ticks(boolean hang) {
        return ticks(hang, UUID.randomUUID().toString());
    }

    @Test
    void anAuthenticatedSubscriptionStreamsTheResults() {
        // tag::authenticated[]
        String label = UUID.randomUUID().toString();
        List<GraphQLResponse<Tick>> results = Flux.from(client.subscribe(ticks(false, label), new Credentials("secret")))
                .collectList().block(WAIT);

        assertEquals(List.of(new Tick(1), new Tick(2), new Tick(3)), results.stream().map(GraphQLResponse::data).toList());
        // end::authenticated[]
        assertEquals("{\"type\":\"connection_init\",\"payload\":{\"token\":\"secret\"}}", SubscriptionServer.connection(label).received.get(0));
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

        assertEquals(Duration.ofSeconds(3), timeout.getTimeout());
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
    void cancellingSendsCompleteAndClosesWithNormalClosure() throws Exception {
        // tag::cancel[]
        String label = UUID.randomUUID().toString();
        List<GraphQLResponse<Tick>> first = Flux.from(client.subscribe(ticks(true, label, 1), new Credentials("secret")))
                .take(1).collectList().block(WAIT);

        assertEquals(List.of(new Tick(1)), first.stream().map(GraphQLResponse::data).toList());
        // end::cancel[]
        SubscriptionServer.Connection connection = SubscriptionServer.connection(label);
        assertEquals(1000, connection.closed.get(WAIT.toSeconds(), TimeUnit.SECONDS));
        assertEquals(COMPLETE, connection.received.get(connection.received.size() - 1));
    }

    @Test
    void anAuthenticatedSubscriptionFailsWhenItsConfiguredPendingResultLimitIsExceeded() throws Exception {
        String label = UUID.randomUUID().toString();
        CountDownLatch terminal = new CountDownLatch(1);
        AtomicInteger results = new AtomicInteger();
        AtomicBoolean completed = new AtomicBoolean();
        AtomicReference<Throwable> failure = new AtomicReference<>();
        AtomicReference<Subscription> demand = new AtomicReference<>();

        client.subscribe(ticks(true, label), new Credentials("secret")).subscribe(new Subscriber<>() {
            @Override
            public void onSubscribe(Subscription subscription) {
                // Keep demand at zero so the server's three results exceed the configured limit of two.
                demand.set(subscription);
            }

            @Override
            public void onNext(GraphQLResponse<Tick> result) {
                results.incrementAndGet();
            }

            @Override
            public void onError(Throwable throwable) {
                failure.set(throwable);
                terminal.countDown();
            }

            @Override
            public void onComplete() {
                completed.set(true);
                terminal.countDown();
            }
        });

        boolean terminated = terminal.await(WAIT.toSeconds(), TimeUnit.SECONDS);
        if (!terminated) {
            demand.get().cancel();
        }
        assertTrue(terminated);
        assertTrue(failure.get() instanceof GraphQLSubscriptionOverflowException);
        GraphQLSubscriptionOverflowException overflow = (GraphQLSubscriptionOverflowException) failure.get();
        assertEquals("subscription-overflow", overflow.getCode());
        assertEquals(1008, overflow.getCloseCode());
        assertEquals(0, results.get());
        assertFalse(completed.get());
        assertEquals(1008, SubscriptionServer.connection(label).closed.get(WAIT.toSeconds(), TimeUnit.SECONDS));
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

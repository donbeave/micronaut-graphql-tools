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

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micronaut.graphql.tools.client.GraphQLHttpClient;
import io.micronaut.graphql.tools.client.GraphQLRequest;
import io.micronaut.graphql.tools.client.GraphQLResponse;
import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.graphql.tools.micrometer.GraphQLMetrics;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import io.opentelemetry.sdk.trace.data.SpanData;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@MicronautTest(environments = ClientObservabilityFixtures.ENVIRONMENT)
class ClientObservabilityTest {

    @Inject
    @GraphQLClient("/")
    GraphQLHttpClient client;

    @Inject
    ExampleClient declarativeClient;

    @Inject
    MeterRegistry meters;

    @Inject
    InMemorySpanExporter spanExporter;

    // tag::client-metrics[]
    @Test
    void aClientCallHasATimerAndOutboundSpanTaggedByOperationAndType() throws InterruptedException {
        GraphQLRequest<Map<String, Object>> request = GraphQLRequest.builder()
                .document("query ClientMetrics { allBooks { title } }")
                .operationName("ClientMetrics")
                .build();

        spanExporter.reset();
        GraphQLResponse<Map<String, Object>> response = client.executeBlocking(request);

        assertTrue(response.errors().isEmpty());
        Timer timer = awaitClientTimer("ClientMetrics");
        assertEquals(1L, timer.count());

        SpanData span = awaitClientSpan("ClientMetrics");
        assertEquals(SpanKind.CLIENT, span.getKind());
        assertEquals("ClientMetrics", span.getAttributes().get(AttributeKey.stringKey("graphql.operation.name")));
        assertEquals("query", span.getAttributes().get(AttributeKey.stringKey("graphql.operation.type")));
    }
    // end::client-metrics[]

    @Test
    void aDeclarativeClientCallHasATimerTaggedByOperationAndType() throws InterruptedException {
        GraphQLResponse<List<ExampleClient.Book>> response = declarativeClient.allBooks();

        assertTrue(response.errors().isEmpty());
        assertEquals(5, response.data().size());
        Timer timer = awaitClientTimer("allBooks");
        assertEquals(1L, timer.count());
    }

    private Timer awaitClientTimer(String operationName) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (System.nanoTime() < deadline) {
            Timer timer = meters.find(GraphQLMetrics.CLIENT_REQUEST_TIMER)
                    .tags(GraphQLMetrics.OPERATION_TAG, operationName, GraphQLMetrics.OPERATION_TYPE_TAG, "query",
                            GraphQLMetrics.OUTCOME_TAG, GraphQLMetrics.SUCCESS)
                    .timer();
            if (timer != null && timer.count() > 0) {
                return timer;
            }
            Thread.sleep(10);
        }
        throw new AssertionError("Timed out waiting for the client request timer for " + operationName);
    }

    private SpanData awaitClientSpan(String operationName) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (System.nanoTime() < deadline) {
            for (SpanData span : spanExporter.getFinishedSpanItems()) {
                if (span.getKind() == SpanKind.CLIENT && operationName.equals(
                        span.getAttributes().get(AttributeKey.stringKey("graphql.operation.name")))) {
                    return span;
                }
            }
            Thread.sleep(10);
        }
        throw new AssertionError("Timed out waiting for the outbound client span for " + operationName);
    }
}

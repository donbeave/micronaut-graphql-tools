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

import io.micrometer.core.instrument.MeterRegistry
import io.micrometer.core.instrument.Timer
import io.micronaut.graphql.tools.client.GraphQLHttpClient
import io.micronaut.graphql.tools.client.GraphQLRequest
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.micrometer.GraphQLMetrics
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import io.opentelemetry.api.common.AttributeKey
import io.opentelemetry.api.trace.SpanKind
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter
import io.opentelemetry.sdk.trace.data.SpanData
import jakarta.inject.Inject
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.concurrent.TimeUnit

@MicronautTest(environments = [ClientObservabilityFixtures.ENVIRONMENT])
class ClientObservabilityTest {

    @Inject
    @GraphQLClient("/")
    lateinit var client: GraphQLHttpClient

    @Inject
    lateinit var declarativeClient: ExampleClient

    @Inject
    lateinit var meters: MeterRegistry

    @Inject
    lateinit var spanExporter: InMemorySpanExporter

    // tag::client-metrics[]
    @Test
    fun aClientCallHasATimerAndOutboundSpanTaggedByOperationAndType() {
        val request = GraphQLRequest.builder()
            .document("query ClientMetrics { allBooks { title } }")
            .operationName("ClientMetrics")
            .build()

        spanExporter.reset()
        val response = client.executeBlocking(request)

        assertTrue(response.errors().isEmpty())
        val timer = awaitClientTimer("ClientMetrics")
        assertEquals(1L, timer.count())

        val span = awaitClientSpan("ClientMetrics")
        assertEquals(SpanKind.CLIENT, span.kind)
        assertEquals("ClientMetrics", span.attributes.get(AttributeKey.stringKey("graphql.operation.name")))
        assertEquals("query", span.attributes.get(AttributeKey.stringKey("graphql.operation.type")))
    }
    // end::client-metrics[]

    @Test
    fun aDeclarativeClientCallHasATimerTaggedByOperationAndType() = runBlocking {
        val response = declarativeClient.allBooks()

        assertTrue(response.errors().isEmpty())
        assertEquals(5, response.data()!!.size)
        val timer = awaitClientTimer("allBooks")
        assertEquals(1L, timer.count())
    }

    private fun awaitClientTimer(operationName: String): Timer {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5)
        while (System.nanoTime() < deadline) {
            val timer = meters.find(GraphQLMetrics.CLIENT_REQUEST_TIMER)
                .tags(
                    GraphQLMetrics.OPERATION_TAG, operationName,
                    GraphQLMetrics.OPERATION_TYPE_TAG, "query",
                    GraphQLMetrics.OUTCOME_TAG, GraphQLMetrics.SUCCESS
                )
                .timer()
            if (timer != null && timer.count() > 0) {
                return timer
            }
            Thread.sleep(10)
        }
        throw AssertionError("Timed out waiting for the client request timer for $operationName")
    }

    private fun awaitClientSpan(operationName: String): SpanData {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5)
        while (System.nanoTime() < deadline) {
            val span = spanExporter.finishedSpanItems.firstOrNull { candidate ->
                candidate.kind == SpanKind.CLIENT &&
                    candidate.attributes.get(AttributeKey.stringKey("graphql.operation.name")) == operationName
            }
            if (span != null) {
                return span
            }
            Thread.sleep(10)
        }
        throw AssertionError("Timed out waiting for the outbound client span for $operationName")
    }
}

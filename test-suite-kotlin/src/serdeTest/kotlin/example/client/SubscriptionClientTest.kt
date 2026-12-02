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

import io.micronaut.graphql.tools.client.GraphQLRequest
import io.micronaut.graphql.tools.client.GraphQLWebSocketClient
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.exceptions.GraphQLConnectionRejectedException
import io.micronaut.graphql.tools.client.exceptions.GraphQLConnectionTimeoutException
import io.micronaut.graphql.tools.client.exceptions.GraphQLSubprotocolException
import io.micronaut.graphql.tools.client.exceptions.GraphQLSubscriptionException
import io.micronaut.serde.annotation.Serdeable
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.condition.DisabledIfSystemProperty
import reactor.core.publisher.Flux
import java.time.Duration
import java.util.UUID
import java.util.concurrent.TimeUnit

// the JDK HTTP client has no WebSocket support
@DisabledIfSystemProperty(named = "graphql.test.http-client", matches = "jdk")
@MicronautTest
class SubscriptionClientTest(
    // tag::client[]
    @GraphQLClient(id = "/", webSocketEndpoint = "/subscriptions") private val client: GraphQLWebSocketClient,
    // end::client[]
    @GraphQLClient(id = "/", webSocketEndpoint = "/legacy-subscriptions") private val legacy: GraphQLWebSocketClient
) {

    // tag::models[]
    @Serdeable
    data class Tick(val ticks: Int)

    @Serdeable
    data class Credentials(val token: String)
    // end::models[]

    private fun ticks(hang: Boolean, label: String = UUID.randomUUID().toString()): GraphQLRequest<Tick> =
        GraphQLRequest.builder(Tick::class.java)
            .document("subscription Ticks(\$hang: Boolean, \$label: String) { ticks }")
            .operationName("Ticks")
            .variable("hang", hang)
            .variable("label", label)
            .build()

    @Test
    fun anAuthenticatedSubscriptionStreamsTheResults() {
        // tag::authenticated[]
        val label = UUID.randomUUID().toString()
        val results = Flux.from(client.subscribe(ticks(false, label), Credentials("secret")))
            .collectList().block(WAIT)!!

        assertEquals(listOf(Tick(1), Tick(2), Tick(3)), results.map { it.data() })
        // end::authenticated[]
        assertEquals("{\"type\":\"connection_init\",\"payload\":{\"token\":\"secret\"}}", SubscriptionServer.connection(label).received[0])
    }

    @Test
    fun aMapIsAConnectionPayloadToo() {
        val results = Flux.from(client.subscribe(ticks(false), mapOf("token" to "secret"))).collectList().block(WAIT)!!

        assertEquals(3, results.size)
    }

    @Test
    fun aRejectionIsItsOwnException() {
        // tag::rejected[]
        val rejected = assertThrows(GraphQLConnectionRejectedException::class.java) {
            Flux.from(client.subscribe(ticks(false), Credentials("wrong"))).blockLast(WAIT)
        }

        assertEquals(4403, rejected.closeCode)
        // end::rejected[]
        assertEquals("connection-rejected", rejected.code)
    }

    @Test
    fun aMissingAcknowledgementIsItsOwnException() {
        // tag::ack-timeout[]
        val timeout = assertThrows(GraphQLConnectionTimeoutException::class.java) {
            Flux.from(client.subscribe(ticks(false), Credentials("silent"))).blockLast(WAIT)
        }

        assertEquals(Duration.ofMillis(500), timeout.timeout)
        // end::ack-timeout[]
        assertEquals("connection-ack-timeout", timeout.code)
    }

    @Test
    fun aTransportCloseCodeIsReportedWithTheCode() {
        // tag::close-code[]
        val closed = assertThrows(GraphQLSubscriptionException::class.java) {
            Flux.from(client.subscribe(ticks(false), Credentials("expired"))).blockLast(WAIT)
        }

        assertEquals(4401, closed.closeCode)
        // end::close-code[]
        assertEquals("subscription-closed", closed.code)
    }

    @Test
    fun cancellingSendsCompleteAndClosesWithNormalClosure() {
        // tag::cancel[]
        val label = UUID.randomUUID().toString()
        val first = Flux.from(client.subscribe(ticks(true, label), Credentials("secret")))
            .take(1).collectList().block(WAIT)!!

        assertEquals(listOf(Tick(1)), first.map { it.data() })
        // end::cancel[]
        val connection = SubscriptionServer.connection(label)
        assertEquals(1000, connection.closed.get(WAIT.seconds, TimeUnit.SECONDS))
        assertEquals(COMPLETE, connection.received.last())
    }

    @Test
    fun aServerThatSpeaksAnotherSubprotocolIsNamed() {
        // tag::subprotocol[]
        val mismatch = assertThrows(GraphQLSubprotocolException::class.java) {
            Flux.from(legacy.subscribe(ticks(false))).blockLast(WAIT)
        }

        assertEquals("graphql-transport-ws", mismatch.offered)
        assertEquals("", mismatch.negotiated)
        // end::subprotocol[]
        assertTrue(mismatch.message!!.contains("graphql-transport-ws"))
    }

    companion object {
        private val WAIT: Duration = Duration.ofSeconds(10)
        private const val COMPLETE = "{\"id\":\"1\",\"type\":\"complete\"}"
    }
}

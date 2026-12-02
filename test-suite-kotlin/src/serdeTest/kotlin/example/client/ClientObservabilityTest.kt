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
import io.micronaut.graphql.tools.client.GraphQLHttpClient
import io.micronaut.graphql.tools.client.GraphQLRequest
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.micrometer.GraphQLMetrics
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

@MicronautTest(environments = [ClientObservabilityFixtures.ENVIRONMENT])
class ClientObservabilityTest {

    @Inject
    @GraphQLClient("/")
    lateinit var client: GraphQLHttpClient

    @Inject
    lateinit var declarativeClient: ExampleClient

    @Inject
    lateinit var meters: MeterRegistry

    // tag::client-metrics[]
    @Test
    fun aClientCallHasATimerTaggedByOperationAndType() {
        val request = GraphQLRequest.builder()
            .document("query ClientMetrics { allBooks { title } }")
            .operationName("ClientMetrics")
            .build()

        val response = client.executeBlocking(request)

        assertTrue(response.errors().isEmpty())
        val timer = meters.find(GraphQLMetrics.CLIENT_REQUEST_TIMER)
            .tags(
                GraphQLMetrics.OPERATION_TAG, "ClientMetrics",
                GraphQLMetrics.OPERATION_TYPE_TAG, "query",
                GraphQLMetrics.OUTCOME_TAG, GraphQLMetrics.SUCCESS
            )
            .timer()
        assertNotNull(timer)
        assertEquals(1L, timer.count())
    }
    // end::client-metrics[]

    @Test
    fun aDeclarativeClientCallHasATimerTaggedByOperationAndType() = runBlocking {
        val response = declarativeClient.allBooks()

        assertTrue(response.errors().isEmpty())
        assertEquals(5, response.data()!!.size)
        val timer = meters.find(GraphQLMetrics.CLIENT_REQUEST_TIMER)
            .tags(
                GraphQLMetrics.OPERATION_TAG, "allBooks",
                GraphQLMetrics.OPERATION_TYPE_TAG, "query",
                GraphQLMetrics.OUTCOME_TAG, GraphQLMetrics.SUCCESS
            )
            .timer()
        assertNotNull(timer)
        assertEquals(1L, timer.count())
    }
}

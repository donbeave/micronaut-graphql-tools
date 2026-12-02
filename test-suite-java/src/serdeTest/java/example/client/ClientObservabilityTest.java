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
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

    // tag::client-metrics[]
    @Test
    void aClientCallHasATimerTaggedByOperationAndType() {
        GraphQLRequest<Map<String, Object>> request = GraphQLRequest.builder()
                .document("query ClientMetrics { allBooks { title } }")
                .operationName("ClientMetrics")
                .build();

        GraphQLResponse<Map<String, Object>> response = client.executeBlocking(request);

        assertTrue(response.errors().isEmpty());
        Timer timer = meters.find(GraphQLMetrics.CLIENT_REQUEST_TIMER)
                .tags(GraphQLMetrics.OPERATION_TAG, "ClientMetrics", GraphQLMetrics.OPERATION_TYPE_TAG, "query",
                        GraphQLMetrics.OUTCOME_TAG, GraphQLMetrics.SUCCESS)
                .timer();
        assertNotNull(timer);
        assertEquals(1L, timer.count());
    }
    // end::client-metrics[]

    @Test
    void aDeclarativeClientCallHasATimerTaggedByOperationAndType() {
        GraphQLResponse<List<ExampleClient.Book>> response = declarativeClient.allBooks();

        assertTrue(response.errors().isEmpty());
        assertEquals(5, response.data().size());
        Timer timer = meters.find(GraphQLMetrics.CLIENT_REQUEST_TIMER)
                .tags(GraphQLMetrics.OPERATION_TAG, "allBooks", GraphQLMetrics.OPERATION_TYPE_TAG, "query",
                        GraphQLMetrics.OUTCOME_TAG, GraphQLMetrics.SUCCESS)
                .timer();
        assertNotNull(timer);
        assertEquals(1L, timer.count());
    }
}

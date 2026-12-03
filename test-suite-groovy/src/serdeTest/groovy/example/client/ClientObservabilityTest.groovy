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
import io.micronaut.test.extensions.spock.annotation.MicronautTest
import jakarta.inject.Inject
import spock.lang.Specification

import java.util.concurrent.TimeUnit

@MicronautTest(environments = ClientObservabilityFixtures.ENVIRONMENT)
class ClientObservabilityTest extends Specification {

    @Inject
    @GraphQLClient('/')
    GraphQLHttpClient client

    @Inject
    ExampleClient declarativeClient

    @Inject
    MeterRegistry meters

    // tag::client-metrics[]
    def 'a client call has a timer tagged by operation and type'() {
        when:
        def request = GraphQLRequest.builder()
                .document('query ClientMetrics { allBooks { title } }')
                .operationName('ClientMetrics')
                .build()
        def response = client.executeBlocking(request)

        then:
        response.errors().isEmpty()
        Timer timer = awaitClientTimer('ClientMetrics')
        timer.count() == 1
    }
    // end::client-metrics[]

    def 'a declarative client call has a timer tagged by operation and type'() {
        when:
        def response = declarativeClient.allBooks()

        then:
        response.errors().isEmpty()
        response.data().size() == 5
        Timer timer = awaitClientTimer('allBooks')
        timer.count() == 1
    }

    private Timer awaitClientTimer(String operationName) {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5)
        while (System.nanoTime() < deadline) {
            Timer timer = meters.find(GraphQLMetrics.CLIENT_REQUEST_TIMER)
                    .tags(GraphQLMetrics.OPERATION_TAG, operationName, GraphQLMetrics.OPERATION_TYPE_TAG, 'query',
                            GraphQLMetrics.OUTCOME_TAG, GraphQLMetrics.SUCCESS)
                    .timer()
            if (timer != null && timer.count() > 0) {
                return timer
            }
            Thread.sleep(10L)
        }
        throw new IllegalStateException("Timed out waiting for the client request timer for ${operationName}")
    }
}

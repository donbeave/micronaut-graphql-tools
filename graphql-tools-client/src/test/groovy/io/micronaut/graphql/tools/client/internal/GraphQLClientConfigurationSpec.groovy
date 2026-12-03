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
package io.micronaut.graphql.tools.client.internal

import io.micronaut.context.exceptions.ConfigurationException
import spock.lang.Specification

class GraphQLClientConfigurationSpec extends Specification {

    void "pending subscription result limit defaults to 64 and accepts a positive value"() {
        given:
        def subscriptions = new GraphQLClientConfiguration.Subscriptions()

        expect:
        subscriptions.maxPendingResults == 64

        when:
        subscriptions.maxPendingResults = 8

        then:
        subscriptions.maxPendingResults == 8
    }

    void "pending subscription result limit must be positive"() {
        when:
        new GraphQLClientConfiguration.Subscriptions().setMaxPendingResults(0)

        then:
        def e = thrown(ConfigurationException)
        e.message == 'micronaut.graphql.tools.client.subscriptions.max-pending-results must be positive: 0'
    }
}

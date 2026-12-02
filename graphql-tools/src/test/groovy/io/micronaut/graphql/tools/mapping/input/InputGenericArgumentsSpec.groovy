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
package io.micronaut.graphql.tools.mapping.input

import io.micronaut.graphql.tools.AbstractSpec
import org.intellij.lang.annotations.Language

class InputGenericArgumentsSpec extends AbstractSpec {

    static final String SPEC_NAME = 'InputGenericArgumentsSpecJava'

    @Language('GraphQL')
    static final String SCHEMA = """
schema {
  query: Query
}

type Query {
  regions(selections: [PriceSelectionInput!]!): String!
  supers(selections: [PriceSelectionInput!]!): String!
  markets(selections: [PriceSelectionInput!]!): String!
}

input PriceSelectionInput {
  country: String!
}
"""

    void "Java wildcard upper and lower bounds and Collection input arguments convert to their element type"() {
        given:
        startContext(SCHEMA, SPEC_NAME)

        when:
        def upper = executeQuery('{ regions(selections: [{country: "US"}]) }')
        def lower = executeQuery('{ supers(selections: [{country: "GB"}]) }')
        def collection = executeQuery('{ markets(selections: [{country: "US"}, {country: "FR"}]) }')

        then:
        upper.errors.isEmpty()
        upper.data.regions == 'JavaPriceSelection:US'
        lower.errors.isEmpty()
        lower.data.supers == 'JavaPriceSelection:GB'
        collection.errors.isEmpty()
        collection.data.markets == 'ArrayList:US FR'
    }
}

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

import graphql.ExecutionResult
import graphql.language.StringValue
import graphql.schema.Coercing
import graphql.schema.GraphQLScalarType
import io.micronaut.context.annotation.Bean
import io.micronaut.context.annotation.Factory
import io.micronaut.context.annotation.Requires
import io.micronaut.graphql.tools.AbstractSpec
import io.micronaut.graphql.tools.annotation.GraphQLInput
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.mapping.GraphQLScalarMapping
import jakarta.inject.Singleton
import org.intellij.lang.annotations.Language

class InputConversionErrorsSpec extends AbstractSpec {

    static final String SPEC_NAME = 'InputConversionErrorsSpec'

    @Language('GraphQL')
    static final String SCHEMA = """
scalar Code

schema {
  query: Query
}

type Query {
  box(box: BoxInput!): String
}

input BoxInput {
  items: [ItemInput!]!
}

input ItemInput {
  code: Code!
}
"""

    void "a nested input conversion failure has a public GraphQL error and hides its private cause"() {
        given:
        startContext(SCHEMA, SPEC_NAME)

        when:
        def result = executeQuery('''{ box(box: {items: [{code: "11111111-1111-1111-1111-111111111111"}, {code: "nope"}]}) }''')

        then:
        result.errors.size() == 1
        def error = result.errors[0].toSpecification()
        error.message == 'Invalid value for argument Query.box(box) at items[1].code: the value is not accepted by the scalar Code.'
        error.path == ['box']
        error.extensions == [code: 'INPUT_CONVERSION_FAILED', coordinate: 'Query.box(box)',
                             inputPath: ['items', 1, 'code'], classification: 'DataFetchingException']
        noInternals(result)
    }

    private static boolean noInternals(ExecutionResult result) {
        String body = result.toSpecification().toString()
        return !body.contains('java.') && !body.contains('com.') && !body.contains('io.micronaut') &&
                !body.contains('UUID') && !body.contains('\tat ')
    }

    @Requires(property = 'spec.name', value = SPEC_NAME)
    @Factory
    static class Scalars {
        @Bean
        @Singleton
        GraphQLScalarMapping code() {
            GraphQLScalarType scalar = GraphQLScalarType.newScalar().name('Code')
                    .coercing(new Coercing<Object, String>() {
                        @Override
                        String serialize(Object value) { value.toString() }

                        @Override
                        Object parseValue(Object value) { value }

                        @Override
                        Object parseLiteral(Object value) { ((StringValue) value).value }
                    }).build()
            return GraphQLScalarMapping.builder(scalar).outputClasses(UUID).inputClasses(UUID).build()
        }
    }

    @Requires(property = 'spec.name', value = SPEC_NAME)
    @Singleton
    @GraphQLRootResolver
    static class Query {
        String box(BoxInput box) { box.items.size().toString() }
    }

    @GraphQLInput
    static class BoxInput {
        List<ItemInput> items
    }

    @GraphQLInput
    static class ItemInput {
        UUID code
    }
}

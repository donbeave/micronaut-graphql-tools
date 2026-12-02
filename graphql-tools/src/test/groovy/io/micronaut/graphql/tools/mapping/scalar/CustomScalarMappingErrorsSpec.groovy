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
package io.micronaut.graphql.tools.mapping.scalar

import com.tailrocks.graphql.datetime.LocalDateScalar
import graphql.scalars.ExtendedScalars
import io.micronaut.context.annotation.Bean
import io.micronaut.context.annotation.Factory
import io.micronaut.context.annotation.Requires
import io.micronaut.context.exceptions.BeanInstantiationException
import io.micronaut.graphql.tools.AbstractSpec
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.binding.BindingCode
import io.micronaut.graphql.tools.exceptions.SchemaBindingException
import io.micronaut.graphql.tools.mapping.GraphQLScalarMapping
import jakarta.inject.Singleton
import org.intellij.lang.annotations.Language

import java.time.LocalDate

/** Retains the empty supported-class set for a scalar mapping without input classes. */
class CustomScalarMappingErrorsSpec extends AbstractSpec {

    static final String SPEC_JSON_OUTPUT = 'CustomScalarMappingErrorsSpecJsonOutput'
    static final String SPEC_PRIMITIVE_NON_NULL = 'CustomScalarMappingErrorsSpecPrimitiveNonNull'
    static final String SPEC_OUTPUT_ONLY = 'CustomScalarMappingErrorsSpecOutputOnly'

    void "a custom JSON scalar accepts a map subclass as output"() {
        given:
        @Language('GraphQL')
        String schema = '''
scalar JSON

schema {
  query: Query
}

type Query {
  attributes: JSON
}
'''
        startContext(schema, SPEC_JSON_OUTPUT, ['micronaut.graphql.tools.strict': false])

        when:
        def result = executeQuery('{ attributes }')

        then:
        result.errors.isEmpty()
        result.data.attributes instanceof LinkedHashMap
        result.data.attributes == [size: 'XL']
    }

    void "a non-null custom scalar dispatches to a primitive argument"() {
        given:
        @Language('GraphQL')
        String schema = '''
scalar Count

schema {
  query: Query
}

type Query {
  repeat(times: Count!): String
}
'''
        startContext(schema, SPEC_PRIMITIVE_NON_NULL)

        when:
        def result = executeQuery('{ repeat(times: 3) }')

        then:
        result.errors.isEmpty()
        result.data.repeat == 'xxx'
    }

    void "an output-only scalar exposes an empty supported class set"() {
        given:
        @Language('GraphQL')
        String schema = '''
scalar LocalDate

schema {
  query: Query
}

type Query {
  echo(date: LocalDate): LocalDate
}
'''
        startContext(schema, SPEC_OUTPUT_ONLY)

        when:
        getGraphQLBean()

        then:
        def e = thrown(BeanInstantiationException)
        e.cause instanceof SchemaBindingException
        e.cause.code == BindingCode.INCORRECT_CLASS_MAPPING
        e.cause.supportedClasses == [] as Set
    }

    @Requires(property = 'spec.name', value = SPEC_OUTPUT_ONLY)
    @Factory
    static class OutputOnlyScalars {

        @Bean
        @Singleton
        GraphQLScalarMapping localDate() {
            GraphQLScalarMapping.builder(LocalDateScalar.create(null, false, null))
                    .outputClasses(LocalDate)
                    .build()
        }

    }

    @Requires(property = 'spec.name', value = SPEC_OUTPUT_ONLY)
    @Singleton
    @GraphQLRootResolver
    static class OutputOnlyQuery {

        LocalDate echo(LocalDate date) {
            date
        }

    }

    @Requires(property = 'spec.name', value = SPEC_JSON_OUTPUT)
    @Factory
    static class JsonOutputScalars {

        @Bean
        @Singleton
        GraphQLScalarMapping json() {
            GraphQLScalarMapping.of(ExtendedScalars.Json, Map)
        }

    }

    @Requires(property = 'spec.name', value = SPEC_JSON_OUTPUT)
    @Singleton
    @GraphQLRootResolver
    static class JsonOutputQuery {

        LinkedHashMap<String, Object> attributes() {
            [size: 'XL']
        }

    }

    @Requires(property = 'spec.name', value = SPEC_PRIMITIVE_NON_NULL)
    @Factory
    static class CountScalars {

        @Bean
        @Singleton
        GraphQLScalarMapping count() {
            GraphQLScalarMapping.of(
                    graphql.schema.GraphQLScalarType.newScalar(ExtendedScalars.GraphQLLong).name('Count').build(),
                    Long)
        }

    }

    @Requires(property = 'spec.name', value = SPEC_PRIMITIVE_NON_NULL)
    @Singleton
    @GraphQLRootResolver
    static class PrimitiveNonNullQuery {

        String repeat(long times) {
            'x' * times
        }

    }

}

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

    static final String SPEC_OUTPUT_ONLY = 'CustomScalarMappingErrorsSpecOutputOnly'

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

}

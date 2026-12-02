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

import graphql.scalars.ExtendedScalars
import graphql.schema.GraphQLScalarType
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

import java.time.LocalDate

/** Direct mapping contracts and the negative diagnostic assertion that the corpus cannot express. */
class GraphQLScalarMappingSpec extends AbstractSpec {

    static final String BROKEN_BARE = 'GraphQLScalarMappingSpec.brokenBare'

    void "a broken unrelated GraphQLScalarType bean does not hide the missing mapping error"() {
        given:
        startContext('''
scalar LocalDate

schema { query: Query }

type Query {
  today: LocalDate
}
''', BROKEN_BARE)

        when:
        getGraphQLBean()

        then:
        def e = thrown(BeanInstantiationException)
        e.cause instanceof SchemaBindingException
        e.cause.code == BindingCode.SCALAR_MAPPING_NOT_PROVIDED
        e.cause.scalarName == 'LocalDate'
        !e.cause.message.contains('Found a GraphQLScalarType bean')
    }

    void "a mapping must declare output or input classes"() {
        when:
        GraphQLScalarMapping.builder(ExtendedScalars.Json).build()

        then:
        def e = thrown(IllegalArgumentException)
        e.message == 'The mapping of the scalar JSON declares neither output nor input classes.'
    }

    void "primitives match their wrapper classes"() {
        given:
        def mapping = GraphQLScalarMapping.of(ExtendedScalars.GraphQLLong, Long)

        expect:
        mapping.isOutputClass(long)
        mapping.isInputClass(long)
        mapping.isOutputClass(Long)
        !mapping.isInputClass(Number)
        !mapping.isOutputClass(Number)
    }

    @Requires(property = 'spec.name', value = BROKEN_BARE)
    @Factory
    static class BrokenScalarTypes {

        @Bean
        @Singleton
        GraphQLScalarType brokenScalar() {
            throw new IllegalStateException('broken scalar bean')
        }

    }

    @Requires(property = 'spec.name', value = BROKEN_BARE)
    @Singleton
    @GraphQLRootResolver
    static class Query {

        LocalDate today() {
            null
        }

    }

}

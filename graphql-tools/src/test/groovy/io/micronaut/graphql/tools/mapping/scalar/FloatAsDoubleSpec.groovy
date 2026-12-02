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

import io.micronaut.context.annotation.Requires
import io.micronaut.context.exceptions.BeanInstantiationException
import io.micronaut.graphql.tools.AbstractSpec
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.binding.BindingCode
import io.micronaut.graphql.tools.exceptions.SchemaBindingException
import jakarta.inject.Singleton
import org.intellij.lang.annotations.Language

/** Retains the structured diagnostic for a Float field mapped to an unsupported Java class. */
class FloatAsDoubleSpec extends AbstractSpec {

    static final String SPEC_NAME_MISMATCH = 'FloatAsDoubleSpecMismatch'

    void "a Float field exposes its provided and supported classes"() {
        given:
        @Language('GraphQL')
        String schema = '''
schema {
  query: Query
}

type Query {
  ratio: Float
}
'''
        startContext(schema, SPEC_NAME_MISMATCH)

        when:
        getGraphQLBean()

        then:
        def e = thrown(BeanInstantiationException)
        e.cause instanceof SchemaBindingException
        e.cause.code == BindingCode.INCORRECT_CLASS_MAPPING
        e.cause.providedClass == Long
        e.cause.supportedClasses == [float, Float, double, Double] as HashSet
    }

    @Requires(property = 'spec.name', value = SPEC_NAME_MISMATCH)
    @Singleton
    @GraphQLRootResolver
    static class MismatchQuery {

        Long ratio() {
            1L
        }

    }

}

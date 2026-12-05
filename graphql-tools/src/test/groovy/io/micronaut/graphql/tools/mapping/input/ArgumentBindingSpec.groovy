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

import jakarta.inject.Singleton
import io.micronaut.context.annotation.Requires
import io.micronaut.context.exceptions.BeanInstantiationException
import io.micronaut.graphql.tools.AbstractSpec
import io.micronaut.graphql.tools.annotation.GraphQLArgument
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import org.intellij.lang.annotations.Language
import io.micronaut.graphql.tools.exceptions.SchemaBindingException
import io.micronaut.graphql.tools.binding.BindingCode

class ArgumentBindingSpec extends AbstractSpec {

    static final String SPEC_MISNAMED = "ArgumentBindingSpecMisnamed"
    static final String SPEC_DUPLICATE = "ArgumentBindingSpecDuplicate"
    static final String SPEC_EXTRA = "ArgumentBindingSpecExtra"
    static final String SPEC_MISSING = "ArgumentBindingSpecMissing"
    static final String SPEC_BAD_OVERRIDE = "ArgumentBindingSpecBadOverride"

    @Language("GraphQL")
    static final String SCHEMA_PAGE = """
schema {
  query: Query
}

type Query {
  page(first: Int!, offset: Int!): String!
}
"""

    void "a misnamed parameter fails the startup and names the coordinate and the parameter"() {
        given:
        startContext(SCHEMA_PAGE, SPEC_MISNAMED)

        when:
        getGraphQLBean()

        then:
        def e = thrown(BeanInstantiationException)
        e.cause instanceof SchemaBindingException
        e.cause.getCode() == BindingCode.ARGUMENT_MISMATCH
        e.cause.message.contains("The method parameter 'count' has no GraphQL argument with that name " +
                "(arguments: [first, offset])")
        e.cause.message.contains('@GraphQLArgument("<argument name>")')
        e.cause.message.contains('GraphQL coordinate: Query.page')
        e.cause.mappingContext.graphQlField == 'page'
    }

    void "two parameters bound to one argument fail the startup"() {
        given:
        startContext(SCHEMA_PAGE, SPEC_DUPLICATE)

        when:
        getGraphQLBean()

        then:
        def e = thrown(BeanInstantiationException)
        e.cause instanceof SchemaBindingException
        e.cause.getCode() == BindingCode.ARGUMENT_MISMATCH
        e.cause.message.contains("More than one method parameter is bound to the GraphQL argument 'first'")
        e.cause.message.contains('GraphQL coordinate: Query.page')
    }

    void "an extra parameter fails the startup"() {
        given:
        startContext(SCHEMA_PAGE, SPEC_EXTRA)

        when:
        getGraphQLBean()

        then:
        def e = thrown(BeanInstantiationException)
        e.cause instanceof SchemaBindingException
        e.cause.getCode() == BindingCode.ARGUMENT_MISMATCH
        e.cause.message.contains('too many arguments')
        e.cause.message.contains('page(Int first, Int offset)')
    }

    void "a missing parameter fails the startup"() {
        given:
        startContext(SCHEMA_PAGE, SPEC_MISSING)

        when:
        getGraphQLBean()

        then:
        def e = thrown(BeanInstantiationException)
        e.cause instanceof SchemaBindingException
        e.cause.getCode() == BindingCode.ARGUMENT_MISMATCH
        e.cause.message.contains('too few arguments')
        e.cause.message.contains('GraphQL coordinate: Query.page')
    }

    void "a mistyped @GraphQLArgument value names the Java parameter and the requested argument"() {
        given:
        startContext(SCHEMA_PAGE, SPEC_BAD_OVERRIDE)

        when:
        getGraphQLBean()

        then:
        def e = thrown(BeanInstantiationException)
        e.cause instanceof SchemaBindingException
        e.cause.getCode() == BindingCode.ARGUMENT_MISMATCH
        e.cause.message.contains("The method parameter 'first' is bound by @GraphQLArgument(\"frist\")")
        e.cause.message.contains('(arguments: [first, offset])')
        e.cause.message.contains('GraphQL coordinate: Query.page')
    }

    @Requires(property = 'spec.name', value = SPEC_MISNAMED)
    @Singleton
    @GraphQLRootResolver
    static class MisnamedQuery {
        String page(Integer count, Integer offset) { null }
    }

    @Requires(property = 'spec.name', value = SPEC_DUPLICATE)
    @Singleton
    @GraphQLRootResolver
    static class DuplicateQuery {
        String page(Integer first, @GraphQLArgument('first') Integer offset) { null }
    }

    @Requires(property = 'spec.name', value = SPEC_EXTRA)
    @Singleton
    @GraphQLRootResolver
    static class ExtraQuery {
        String page(Integer first, Integer offset, Integer limit) { null }
    }

    @Requires(property = 'spec.name', value = SPEC_MISSING)
    @Singleton
    @GraphQLRootResolver
    static class MissingQuery {
        String page(Integer first) { null }
    }

    @Requires(property = 'spec.name', value = SPEC_BAD_OVERRIDE)
    @Singleton
    @GraphQLRootResolver
    static class BadOverrideQuery {
        String page(@GraphQLArgument('frist') Integer first, Integer offset) { null }
    }

}

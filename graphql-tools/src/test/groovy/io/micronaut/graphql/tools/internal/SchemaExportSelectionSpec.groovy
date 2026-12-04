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
package io.micronaut.graphql.tools.internal

import graphql.GraphQL
import graphql.schema.GraphQLSchema
import graphql.schema.idl.RuntimeWiring
import graphql.schema.idl.SchemaGenerator
import graphql.schema.idl.SchemaParser
import io.micronaut.context.annotation.Factory
import io.micronaut.context.annotation.Requires
import io.micronaut.graphql.tools.AbstractSpec
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.customizer.GraphQLBuilderCustomizer
import jakarta.inject.Singleton

class SchemaExportSelectionSpec extends AbstractSpec {

    static final String SPEC_NAME = "SchemaExportSelectionSpec"

    static final String SCHEMA = '''
schema { query: Query }
type Query { hello: String }
'''

    void "the exported schema is the one of the GraphQL engine after the builder customizers"() {
        given:
        startContext(SCHEMA, SPEC_NAME)

        when:
        GraphQLSchema exported = GraphQLSchemaExportMain.engineSchema(applicationContext)

        then:
        exported.queryType.getFieldDefinition('replaced') != null
        exported.queryType.getFieldDefinition('hello') == null
    }

    @Requires(property = 'spec.name', value = SPEC_NAME)
    @Factory
    static class CustomizerFactory {

        @Singleton
        GraphQLBuilderCustomizer replaceSchema() {
            return { GraphQL.Builder builder -> builder.schema(new SchemaGenerator().makeExecutableSchema(
                    new SchemaParser().parse('type Query { replaced: String }'), RuntimeWiring.newRuntimeWiring().build())) } as GraphQLBuilderCustomizer
        }
    }

    @Requires(property = 'spec.name', value = SPEC_NAME)
    @Singleton
    @GraphQLRootResolver
    static class Query {
        String hello() {
            return 'world'
        }
    }
}

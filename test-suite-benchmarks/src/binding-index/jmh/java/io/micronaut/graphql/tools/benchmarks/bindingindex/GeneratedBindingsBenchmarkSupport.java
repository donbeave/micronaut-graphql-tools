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
package io.micronaut.graphql.tools.benchmarks.bindingindex;

import graphql.ExecutionResult;
import graphql.GraphQL;
import graphql.schema.DataFetcher;
import graphql.schema.FieldCoordinates;
import graphql.schema.GraphQLFieldDefinition;
import graphql.schema.GraphQLSchema;
import graphql.schema.idl.SchemaParser;
import graphql.schema.idl.TypeDefinitionRegistry;
import io.micronaut.context.ApplicationContext;
import io.micronaut.graphql.tools.internal.resolver.GeneratedResolverDataFetcher;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** Shared, untimed setup and validity checks for the generated-binding benchmark fixtures. */
final class GeneratedBindingsBenchmarkSupport {

    static final String QUERY = "{ ping }";
    private static final String SCHEMA_RESOURCE = "/generated-binding-index/schema.graphqls";
    private static final String EXPECTED_MODE_PROPERTY = "benchmarks.generated-bindings.expected";

    private GeneratedBindingsBenchmarkSupport() {
    }

    static TypeDefinitionRegistry registry() {
        try (InputStream stream = GeneratedBindingsBenchmarkSupport.class.getResourceAsStream(SCHEMA_RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException("Missing benchmark schema " + SCHEMA_RESOURCE);
            }
            return new SchemaParser().parse(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read benchmark schema " + SCHEMA_RESOURCE, e);
        }
    }

    static ApplicationContext start(TypeDefinitionRegistry registry) {
        return ApplicationContext.builder()
                .properties(Map.ofEntries(
                        Map.entry("graphql.graphql-ws.enabled", false),
                        Map.entry("graphql.graphiql.enabled", false),
                        Map.entry("benchmarks.large", true),
                        Map.entry("benchmarks.binding-index.enabled", true),
                        Map.entry("micronaut.graphql.tools.eager-init", false),
                        Map.entry("micronaut.graphql.tools.protection.document-cache-size", 1000),
                        Map.entry("micronaut.graphql.tools.scalars.enabled", false),
                        Map.entry("micronaut.graphql.tools.security.enabled", false),
                        Map.entry("micronaut.graphql.tools.execution.executor", "none"),
                        Map.entry("micronaut.metrics.enabled", false),
                        Map.entry("micronaut.otel.enabled", false)))
                .singletons(registry)
                .start();
    }

    static boolean expectedIndexed() {
        String expected = System.getProperty(EXPECTED_MODE_PROPERTY);
        if ("indexed".equals(expected)) {
            return true;
        }
        if ("unindexed".equals(expected)) {
            return false;
        }
        throw new IllegalStateException("Set -D" + EXPECTED_MODE_PROPERTY + "=indexed or unindexed for this generated jar");
    }

    static void verifyFetcher(GraphQLSchema schema, boolean expectedIndexed) {
        GraphQLFieldDefinition field = schema.getQueryType().getFieldDefinition("ping");
        DataFetcher<?> fetcher = schema.getCodeRegistry().getDataFetcher(
                FieldCoordinates.coordinates("Query", "ping"), field);
        if ((fetcher instanceof GeneratedResolverDataFetcher) != expectedIndexed) {
            throw new IllegalStateException("Query.ping used " + fetcher.getClass().getName()
                    + "; expected generated index " + expectedIndexed);
        }
    }

    static void verifyResponse(GraphQL graphQL) {
        ExecutionResult result = graphQL.execute(QUERY);
        if (!result.getErrors().isEmpty() || !Map.of("ping", "pong").equals(result.getData())) {
            throw new IllegalStateException("The benchmark query returned " + result.getData()
                    + " with errors " + result.getErrors());
        }
    }
}

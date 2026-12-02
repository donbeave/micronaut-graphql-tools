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
package io.micronaut.graphql.tools.internal;

import graphql.schema.GraphQLSchema;
import io.micronaut.context.ApplicationContext;
import io.micronaut.core.annotation.Internal;
import io.micronaut.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Path;

/** Starts the application's normal Micronaut context and exports its bound schema. */
@Internal
public final class GraphQLSchemaExportMain {

    private GraphQLSchemaExportMain() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            throw new IllegalArgumentException("Expected one schema export output directory.");
        }
        Path outputDirectory = Path.of(args[0]).toAbsolutePath();
        SchemaExport.clearOutputFiles(outputDirectory);
        try (ApplicationContext context = ApplicationContext.run()) {
            GraphQLSchema schema = context.getBean(GraphQLSchema.class);
            JsonMapper jsonMapper = context.getBean(JsonMapper.class);
            SchemaExport.write(schema, jsonMapper, outputDirectory);
        } catch (IOException | RuntimeException | Error failure) {
            try {
                SchemaExport.clearOutputFiles(outputDirectory);
            } catch (IOException cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
            throw failure;
        }
    }
}

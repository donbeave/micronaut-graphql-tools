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

import graphql.ExecutionResult;
import graphql.GraphQL;
import graphql.introspection.IntrospectionQuery;
import graphql.schema.GraphQLSchema;
import graphql.schema.idl.SchemaPrinter;
import graphql.schema.visibility.DefaultGraphqlFieldVisibility;
import graphql.schema.visibility.NoIntrospectionGraphqlFieldVisibility;
import io.micronaut.core.annotation.Internal;
import io.micronaut.json.JsonMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Stream;

/** Writes the executable schema as deterministic SDL and introspection JSON. */
@Internal
final class SchemaExport {

    static final String SDL_FILE = "schema.graphqls";
    static final String INTROSPECTION_JSON_FILE = "introspection.json";
    private static final List<String> OUTPUT_FILES = List.of(SDL_FILE, INTROSPECTION_JSON_FILE);

    private SchemaExport() {
    }

    /**
     * Writes both forms of the schema into the output directory as a complete set.
     *
     * @param schema the executable schema built for the application
     * @param jsonMapper the application's JSON mapper
     * @param outputDirectory the directory that receives both files
     * @throws IOException when a file cannot be written or the mapper cannot serialize the introspection result
     */
    static void write(GraphQLSchema schema, JsonMapper jsonMapper, Path outputDirectory) throws IOException {
        Objects.requireNonNull(schema, "schema");
        Objects.requireNonNull(jsonMapper, "jsonMapper");
        Objects.requireNonNull(outputDirectory, "outputDirectory");

        Path destination = outputDirectory.toAbsolutePath();
        clearOutputFiles(destination);
        SchemaExportDocuments documents = render(schema, jsonMapper);
        Path parent = destination.getParent();
        if (parent == null) {
            throw new IOException("The GraphQL schema export directory must have a parent directory.");
        }
        Files.createDirectories(parent);
        Path stagingDirectory = Files.createTempDirectory(parent, ".graphql-schema-export-");
        Throwable failure = null;
        boolean publicationStarted = false;
        try {
            Files.writeString(stagingDirectory.resolve(SDL_FILE), documents.sdl(), StandardCharsets.UTF_8);
            Files.writeString(stagingDirectory.resolve(INTROSPECTION_JSON_FILE), documents.introspectionJson(), StandardCharsets.UTF_8);
            Files.createDirectories(destination);
            for (String name : OUTPUT_FILES) {
                publicationStarted = true;
                Files.move(stagingDirectory.resolve(name), destination.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | RuntimeException | Error e) {
            failure = e;
            if (publicationStarted) {
                try {
                    clearOutputFiles(destination);
                } catch (IOException cleanupFailure) {
                    e.addSuppressed(cleanupFailure);
                }
            }
            throw e;
        } finally {
            try {
                deleteTree(stagingDirectory);
            } catch (IOException cleanupFailure) {
                if (failure != null) {
                    failure.addSuppressed(cleanupFailure);
                } else {
                    throw cleanupFailure;
                }
            }
        }
    }

    /**
     * Removes only files owned by the exporter, leaving other output-directory content alone.
     *
     * @param outputDirectory the directory to clear
     * @throws IOException if a file cannot be removed
     */
    static void clearOutputFiles(Path outputDirectory) throws IOException {
        IOException failure = null;
        for (String name : OUTPUT_FILES) {
            Path file = outputDirectory.resolve(name);
            try {
                Files.deleteIfExists(file);
            } catch (IOException e) {
                IOException fileFailure = new IOException("Could not remove previous GraphQL schema export file " + file + ".", e);
                if (failure == null) {
                    failure = fileFailure;
                } else {
                    failure.addSuppressed(fileFailure);
                }
            }
        }
        if (failure != null) {
            throw failure;
        }
    }

    static SchemaExportDocuments render(GraphQLSchema schema, JsonMapper jsonMapper) throws IOException {
        SchemaPrinter.Options printerOptions = SchemaPrinter.Options.defaultOptions()
                .includeSchemaDefinition(true)
                .includeDirectiveDefinitions(true)
                .includeDirectives(true);
        String sdl = withFinalNewline(new SchemaPrinter(printerOptions).print(schema));

        ExecutionResult result = GraphQL.newGraphQL(withIntrospection(schema)).build().execute(IntrospectionQuery.INTROSPECTION_QUERY);
        if (!result.getErrors().isEmpty()) {
            throw new IllegalStateException("Could not export schema introspection: " + result.getErrors());
        }
        String introspectionJson = withFinalNewline(jsonMapper.writeValueAsString(sort(result.toSpecification())));
        return new SchemaExportDocuments(sdl, introspectionJson);
    }

    /** Build-time export is not a client request, so request-time introspection protection must not apply. */
    private static GraphQLSchema withIntrospection(GraphQLSchema schema) {
        if (schema.getCodeRegistry().getFieldVisibility() != NoIntrospectionGraphqlFieldVisibility.NO_INTROSPECTION_FIELD_VISIBILITY) {
            return schema;
        }
        return schema.transform(builder -> builder.codeRegistry(schema.getCodeRegistry().transform(
                registry -> registry.fieldVisibility(DefaultGraphqlFieldVisibility.DEFAULT_FIELD_VISIBILITY))));
    }

    private static Object sort(Object value) {
        if (value instanceof Map<?, ?> map) {
            Map<String, Object> sorted = new TreeMap<>();
            map.forEach((key, item) -> sorted.put((String) key, sort(item)));
            return sorted;
        }
        if (value instanceof List<?> list) {
            List<Object> sorted = new ArrayList<>(list.size());
            list.forEach(item -> sorted.add(sort(item)));
            if (sorted.stream().allMatch(SchemaExport::isNamedObject)) {
                sorted.sort(Comparator.comparing(item -> (String) ((Map<?, ?>) item).get("name")));
            } else if (sorted.stream().allMatch(String.class::isInstance)) {
                sorted.sort(Comparator.comparing(String.class::cast));
            }
            return sorted;
        }
        return value;
    }

    private static boolean isNamedObject(Object value) {
        return value instanceof Map<?, ?> map && map.get("name") instanceof String;
    }

    private static String withFinalNewline(String value) {
        return value.endsWith("\n") ? value : value + "\n";
    }

    private static void deleteTree(Path directory) throws IOException {
        if (!Files.exists(directory)) {
            return;
        }
        try {
            try (Stream<Path> entries = Files.walk(directory)) {
                for (Path entry : entries.sorted(Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(entry);
                }
            }
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }
    }
}

record SchemaExportDocuments(String sdl, String introspectionJson) {
}

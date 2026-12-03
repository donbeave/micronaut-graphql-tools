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

import graphql.GraphQL;
import graphql.schema.GraphQLSchema;
import io.micronaut.context.ApplicationContext;
import io.micronaut.core.annotation.Internal;
import io.micronaut.graphql.tools.config.GraphQLToolsConfiguration;
import io.micronaut.graphql.tools.exceptions.SchemaBindingException;
import io.micronaut.graphql.tools.manifest.BindingManifest;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Starts the compiled application to verify the schema with the same binder that runs at application startup.
 * Build plugins invoke {@link #main(String[])} in a child JVM whose class path is the application's runtime class path.
 */
@Internal
public final class PostCompileVerifier {

    private static final String MANIFEST_PATH = GraphQLToolsConfiguration.PREFIX + ".manifest.path";
    private static final PrintStream UTF8_STDOUT = new PrintStream(System.out, true, StandardCharsets.UTF_8);
    private static final PrintStream UTF8_STDERR = new PrintStream(System.err, true, StandardCharsets.UTF_8);

    private PostCompileVerifier() {
    }

    /**
     * Starts the application in its default environment and writes the binding manifest to {@code manifestPath}.
     *
     * @param manifestPath the report to write
     * @return the manifest and diagnostics, a skipped result for a custom schema, or the startup binding failure
     */
    public static VerificationResult verify(Path manifestPath) {
        return verify(manifestPath, Map.of(), new String[0]);
    }

    /**
     * Starts the application with the supplied properties and environments, suppresses its startup manifest writer, and
     * writes the recorded manifest to {@code manifestPath} after a successful bind.
     *
     * @param manifestPath the report to write
     * @param properties additional application properties
     * @param environments active application environments
     * @return the manifest and diagnostics, a skipped result for a custom schema, or the startup binding failure
     */
    public static VerificationResult verify(Path manifestPath, Map<String, ?> properties, String... environments) {
        Objects.requireNonNull(manifestPath, "manifestPath");
        Objects.requireNonNull(properties, "properties");
        Objects.requireNonNull(environments, "environments");

        Path output = manifestPath.toAbsolutePath().normalize();
        try {
            Files.deleteIfExists(output);
        } catch (IOException e) {
            return new Failed("Cannot remove the previous GraphQL binding manifest at " + output + ": " + e.getMessage());
        }

        Map<String, Object> configuration = new LinkedHashMap<>();
        properties.forEach(configuration::put);
        configuration.put(GraphQLToolsConfiguration.MANIFEST_ENABLED, true);
        // Record the manifest in memory, but suppress the startup writer so that a custom schema can be selected
        // without asking the library for a manifest it does not own.
        configuration.put(MANIFEST_PATH, "");

        try (ApplicationContext context = context(configuration, environments)) {
            context.start();
            context.getBean(GraphQL.class);
            LibraryBeanSelection.Provided replacement = LibraryBeanSelection.competitor(context, GraphQLSchema.class);
            if (replacement != null) {
                return new Skipped("the application provides " + LibraryBeanSelection.describe(replacement)
                        + ", which the library does not bind");
            }
            BindingManifest manifest = context.getBean(BindingManifest.class);
            manifest.write(output);
            return new Verified(Files.readString(output), manifest.getDiagnostics());
        } catch (RuntimeException | IOException e) {
            deleteOutput(output);
            return new Failed(bindingMessage(e));
        }
    }

    private static ApplicationContext context(Map<String, Object> configuration, String[] environments) {
        return environments.length == 0
                ? ApplicationContext.builder(configuration).build()
                : ApplicationContext.builder(configuration, environments).build();
    }

    /**
     * Entry point for the Gradle and Maven adapters. It writes diagnostics to standard output and returns a non-zero
     * process status when startup binding fails.
     *
     * @param arguments one manifest path
     */
    public static void main(String[] arguments) {
        if (arguments.length != 1) {
            UTF8_STDERR.println("Usage: " + PostCompileVerifier.class.getName() + " <manifest-path>");
            System.exit(2);
            return;
        }
        Path output = Path.of(arguments[0]).toAbsolutePath().normalize();
        VerificationResult result = verify(output);
        if (result instanceof Verified success) {
            success.diagnostics().forEach(UTF8_STDOUT::println);
        } else if (result instanceof Skipped skipped) {
            UTF8_STDOUT.println("GraphQL post-compile verification skipped: " + skipped.message());
        } else {
            UTF8_STDERR.println(((Failed) result).message());
            System.exit(1);
        }
    }

    private static String bindingMessage(Throwable failure) {
        Throwable root = failure;
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof SchemaBindingException) {
                return cause.getMessage();
            }
            root = cause;
        }
        String message = root.getMessage();
        return message == null || message.isBlank() ? root.toString() : message;
    }

    private static void deleteOutput(Path output) {
        try {
            Files.deleteIfExists(output);
        } catch (IOException ignored) {
            // The original verification failure is more useful than a cleanup failure.
        }
    }

    /** A post-compile verification result. */
    public sealed interface VerificationResult permits Verified, Skipped, Failed {
    }

    /**
     * A successful binding and its complete manifest.
     *
     * @param manifest the complete manifest
     * @param diagnostics the binding diagnostics
     */
    public record Verified(String manifest, List<String> diagnostics) implements VerificationResult {
        public Verified {
            Objects.requireNonNull(manifest, "manifest");
            diagnostics = List.copyOf(diagnostics);
        }
    }

    /**
     * The application binds a custom schema, so the library has no schema to verify or manifest to write.
     *
     * @param message why verification was skipped
     */
    public record Skipped(String message) implements VerificationResult {
        public Skipped {
            Objects.requireNonNull(message, "message");
        }
    }

    /**
     * A startup failure with the original binding message.
     *
     * @param message the original binding message
     */
    public record Failed(String message) implements VerificationResult {
        public Failed {
            Objects.requireNonNull(message, "message");
        }
    }
}

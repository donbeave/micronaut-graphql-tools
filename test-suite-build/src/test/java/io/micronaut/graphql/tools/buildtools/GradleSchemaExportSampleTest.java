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
package io.micronaut.graphql.tools.buildtools;

import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.TaskOutcome;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GradleSchemaExportSampleTest {

    @Test
    void theTaskExportsTheCustomizedRuntimeSchemaAsBothFormats() {
        GradleSample sample = GradleSample.copyOf("schema-export-gradle", "export");

        BuildResult built = sample.withArguments("--configuration-cache", "-Dmicronaut.environments=schema-export-test")
                .build(":application:exportGraphQLSchema");

        assertEquals(TaskOutcome.SUCCESS, GradleSample.outcome(built, ":application:exportGraphQLSchema"), built.getOutput());
        String sdl = Files.read(sample.file("application/build/graphql-schema/schema.graphqls"));
        String introspection = Files.read(sample.file("application/build/graphql-schema/introspection.json"));
        assertTrue(sdl.contains("type Query"), sdl);
        assertTrue(sdl.contains("greeting: String!"), sdl);
        assertTrue(sdl.contains("Customized at build time"), sdl);
        assertTrue(sdl.contains("Environment customizer active"), sdl);
        assertTrue(introspection.contains("\"__schema\""), introspection);
        assertTrue(introspection.contains("\"greeting\""), introspection);
        assertTrue(introspection.contains("Customized at build time"), introspection);
        assertTrue(introspection.contains("Environment customizer active"), introspection);

        BuildResult exportedAgain = sample.withArguments("--configuration-cache", "-Dmicronaut.environments=schema-export-test")
                .build(":application:exportGraphQLSchema");
        assertEquals(TaskOutcome.SUCCESS, GradleSample.outcome(exportedAgain, ":application:exportGraphQLSchema"), exportedAgain.getOutput());
        assertTrue(exportedAgain.getOutput().contains("Reusing configuration cache."), exportedAgain.getOutput());
        assertTrue(Files.read(sample.file("application/build/graphql-schema/schema.graphqls")).contains("Customized at build time"));
        assertTrue(Files.read(sample.file("application/build/graphql-schema/introspection.json")).contains("Customized at build time"));
        assertTrue(Files.read(sample.file("application/build/graphql-schema/schema.graphqls")).contains("Environment customizer active"));
        assertTrue(Files.read(sample.file("application/build/graphql-schema/introspection.json")).contains("Environment customizer active"));
    }

    @Test
    void theIntrospectionFileGeneratesAndCompilesAnApolloOperation() throws IOException {
        GradleSample sample = GradleSample.copyOf("schema-export-gradle", "apollo");

        BuildResult built = sample.build(":client:compileKotlin");

        assertEquals(TaskOutcome.SUCCESS, GradleSample.outcome(built, ":application:exportGraphQLSchema"), built.getOutput());
        assertTrue(succeededOrFromCache(GradleSample.outcome(built, ":client:generateServiceApolloSources")), built.getOutput());
        assertTrue(succeededOrFromCache(GradleSample.outcome(built, ":client:compileKotlin")), built.getOutput());

        Path generatedQuery = generatedQuery(sample.file("client/build"));
        String generated = Files.read(generatedQuery);
        assertTrue(generated.contains("GreetingQuery"), generated);
        assertTrue(generated.contains("greeting"), generated);
        assertTrue(java.nio.file.Files.isRegularFile(
                sample.file("client/build/classes/kotlin/main/example/SchemaConsumerKt.class")), built.getOutput());
    }

    @Test
    void theTaskRemovesOldArtifactsWhenItsJavaLauncherCannotStart() {
        GradleSample sample = GradleSample.copyOf("schema-export-gradle", "launcher-failure");
        Path output = sample.file("application/build/graphql-schema");
        Files.write(output.resolve("schema.graphqls"), "previous schema");
        Files.write(output.resolve("introspection.json"), "previous introspection");
        String missingLauncher = "\n\ntasks.named<org.gradle.api.tasks.JavaExec>(\"exportGraphQLSchema\") {\n"
                + "    javaLauncher.set(javaToolchains.launcherFor {\n"
                + "        languageVersion.set(org.gradle.jvm.toolchain.JavaLanguageVersion.of(99))\n"
                + "    })\n"
                + "}\n";
        Files.write(sample.file("application/build.gradle.kts"),
                Files.read(sample.file("application/build.gradle.kts")) + missingLauncher);

        BuildResult failed = sample.buildAndFail(":application:exportGraphQLSchema");

        assertEquals(TaskOutcome.FAILED, GradleSample.outcome(failed, ":application:exportGraphQLSchema"), failed.getOutput());
        assertFalse(java.nio.file.Files.exists(output.resolve("schema.graphqls")));
        assertFalse(java.nio.file.Files.exists(output.resolve("introspection.json")));
    }

    @Test
    void theTaskRemovesOldArtifactsWhenTheApplicationFailsToStart() {
        GradleSample sample = GradleSample.copyOf("schema-export-gradle", "failure");
        Path output = sample.file("application/build/graphql-schema");
        Files.write(output.resolve("schema.graphqls"), "previous schema");
        Files.write(output.resolve("introspection.json"), "previous introspection");
        Files.replace(sample.file("application/src/main/java/example/SchemaCustomizerFactory.java"),
                "return schema -> schema.transform(builder -> builder.query(schema.getQueryType()\n"
                        + "                .transform(query -> query.description(\"Customized at build time\"))));",
                "return schema -> { throw new IllegalStateException(\"Schema export failure fixture\"); };");

        BuildResult failed = sample.buildAndFail(":application:exportGraphQLSchema");

        assertEquals(TaskOutcome.FAILED, GradleSample.outcome(failed, ":application:exportGraphQLSchema"), failed.getOutput());
        assertFalse(java.nio.file.Files.exists(output.resolve("schema.graphqls")));
        assertFalse(java.nio.file.Files.exists(output.resolve("introspection.json")));
    }

    @Test
    void theTaskReportsBlockedOutputAndRemovesOtherStaleFiles() throws IOException {
        GradleSample sample = GradleSample.copyOf("schema-export-gradle", "blocked-cleanup");
        Path output = sample.file("application/build/graphql-schema");
        Path blocked = output.resolve("schema.graphqls");
        java.nio.file.Files.createDirectories(blocked);
        java.nio.file.Files.writeString(blocked.resolve("keep.txt"), "blocking content");
        Files.write(output.resolve("introspection.json"), "stale introspection");
        Files.write(output.resolve("unrelated.txt"), "unrelated content");

        BuildResult failed = sample.buildAndFail(":application:exportGraphQLSchema");

        assertTrue(failed.getOutput().contains("Could not clear previous GraphQL schema export files."), failed.getOutput());
        assertTrue(failed.getOutput().contains(blocked.toString()), failed.getOutput());
        assertTrue(java.nio.file.Files.isDirectory(blocked), failed.getOutput());
        assertEquals("blocking content", Files.read(blocked.resolve("keep.txt")));
        assertFalse(java.nio.file.Files.exists(output.resolve("introspection.json")), failed.getOutput());
        assertEquals("unrelated content", Files.read(output.resolve("unrelated.txt")));
    }

    private static Path generatedQuery(Path generatedSourceDirectory) throws IOException {
        try (Stream<Path> paths = java.nio.file.Files.walk(generatedSourceDirectory)) {
            return paths.filter(path -> path.getFileName().toString().equals("GreetingQuery.kt"))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("Apollo did not generate the GreetingQuery operation below "
                            + generatedSourceDirectory));
        }
    }

    private static boolean succeededOrFromCache(TaskOutcome outcome) {
        return outcome == TaskOutcome.SUCCESS || outcome == TaskOutcome.FROM_CACHE;
    }
}

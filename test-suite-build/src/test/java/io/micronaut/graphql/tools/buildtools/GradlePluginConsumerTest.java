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
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;
import java.util.TreeSet;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A consumer that has nothing from this build but the repository it publishes to: it applies the plugin by its marker, and Gradle
 * resolves the generator, the processor, the client library and the BOM from that repository. Every GraphQL tools artifact must
 * resolve to one version, and one that does not fails the build with a message that names both versions.
 */
class GradlePluginConsumerTest {

    private static final String SAMPLE = "gradle-plugin-client";
    private static final String GROUP_PATH = "io/micronaut/graphql/tools";
    private static final String OTHER_VERSION = "9.9.9";
    private static final Pattern TOOLS = Pattern.compile("^TOOLS (\\S+) (\\S+) (\\S+)$", Pattern.MULTILINE);

    @Test
    void aCleanConsumerResolvesOneVersionAndCompilesTheGeneratedClient() {
        GradleSample sample = GradleSample.copyOf(SAMPLE, "resolve");

        BuildResult built = sample.build(":compileJava", ":toolsVersions");

        assertTrue(ranOrRestored(GradleSample.outcome(built, ":generateGraphQL")), "generateGraphQL ran or came from the build cache");
        assertTrue(ranOrRestored(GradleSample.outcome(built, ":compileJava")), "compileJava ran or came from the build cache");
        assertTrue(java.nio.file.Files.exists(sample.file("build/generated/sources/graphqlTools/main/example/catalog/model/Books.java")),
                "the generator wrote the client model");
        assertTrue(java.nio.file.Files.exists(sample.file("build/classes/java/main/example/catalog/model/Books.class")),
                "the project compiled the generated client model");

        assertTrue(java.nio.file.Files.exists(sample.file("build/classes/java/main/example/legacy/model/BooksQuery$Data.class")),
                "the second spec generated the legacy style into its own package, and the project compiled it");
        assertTrue(java.nio.file.Files.exists(sample.file("build/generated/sources/graphqlTools/legacy/example/legacy/model/BooksQuery.java")),
                "the legacy spec has its own output directory");

        TreeSet<String> resolved = new TreeSet<>();
        Matcher matcher = TOOLS.matcher(built.getOutput());
        while (matcher.find()) {
            assertEquals(Environment.GRAPHQL_TOOLS_VERSION, matcher.group(3),
                    matcher.group(2) + " on " + matcher.group(1) + " resolves to the version of the plugin");
            resolved.add(matcher.group(1) + " " + matcher.group(2));
        }
        List<String> expected = List.of("graphqlToolsCodegenClasspath micronaut-graphql-tools-codegen",
                "compileClasspath micronaut-graphql-tools-client", "compileClasspath micronaut-graphql-tools",
                "annotationProcessor micronaut-graphql-tools-processor");
        assertTrue(resolved.containsAll(expected), "the build resolved the generator, the client library, the runtime and the processor: " + resolved);
        Report.record("gradle-plugin-consumer resolves " + String.join(", ", resolved) + " at " + Environment.GRAPHQL_TOOLS_VERSION);
    }

    @Test
    void duplicateTypesMergeLetsIdenticalDefinitionsOfOneTypeAcrossFilesPass() {
        GradleSample sample = GradleSample.copyOf(SAMPLE, "merge");
        String schema = Files.read(sample.file("src/main/graphql/catalog/schema.graphqls"));
        Files.write(sample.file("src/main/graphql/catalog/copy.graphqls"), schema.substring(schema.indexOf("type Book")));

        BuildResult failed = sample.buildAndFail(":generateGraphQL");

        assertTrue(failed.getOutput().contains("[duplicate-definition]"), failed.getOutput());

        Files.replace(sample.file("build.gradle.kts"), "        mode = \"CLIENT\"", "        mode = \"CLIENT\"\n        duplicateTypes = \"MERGE\"");
        BuildResult built = sample.build(":generateGraphQL");

        assertTrue(ranOrRestored(GradleSample.outcome(built, ":generateGraphQL")), built.getOutput());
        assertTrue(java.nio.file.Files.exists(sample.file("build/generated/sources/graphqlTools/main/example/catalog/model/Books.java")), built.getOutput());
    }

    @Test
    void theProcessorReadsTheSchemaDirectoriesOfTheSpecMain() {
        GradleSample sample = GradleSample.copyOf(SAMPLE, "main-schema-dirs");
        Files.write(sample.file("src/main/graphql/broken/broken.graphqls"), "type Query {\n  broken: \n");
        Files.replace(sample.file("build.gradle.kts"), "        packageName = \"example.catalog\"\n        schemaDirs.from(\"src/main/graphql/catalog\")",
                "        enabled = false\n        packageName = \"example.catalog\"\n        schemaDirs.from(\"src/main/graphql/broken\")");

        BuildResult failed = sample.buildAndFail(":compileJava");

        assertTrue(failed.getOutput().contains("broken.graphqls"), "the diagnostic names the schema of the spec main: " + failed.getOutput());
        assertTrue(!failed.getOutput().contains("src/main/resources/graphql"), "the default directory is not read: " + failed.getOutput());
    }

    private static boolean ranOrRestored(TaskOutcome outcome) {
        return outcome == TaskOutcome.SUCCESS || outcome == TaskOutcome.FROM_CACHE;
    }

    @Test
    void anArtifactOfAnotherVersionFailsWithBothVersions() {
        Path repository = Environment.WORK.resolve("gradle").resolve(SAMPLE).resolve("other-version-repository");
        Files.deleteTree(repository);
        publishEmptyArtifact(repository, "micronaut-graphql-tools-client", OTHER_VERSION);
        GradleSample sample = GradleSample.copyOf(SAMPLE, "mismatch").withArguments("-PextraRepository=" + repository.toUri());
        Files.replace(sample.file("build.gradle.kts"), "    implementation(\"io.micronaut.serde:micronaut-serde-jackson\")",
                "    implementation(\"io.micronaut.serde:micronaut-serde-jackson\")\n"
                        + "    implementation(\"io.micronaut.graphql.tools:micronaut-graphql-tools-client:" + OTHER_VERSION + "\")");

        BuildResult failed = sample.buildAndFail(":compileJava");

        assertEquals(TaskOutcome.FAILED, GradleSample.outcome(failed, ":generateGraphQL"));
        String output = failed.getOutput();
        assertTrue(output.contains("do not have one version"), output);
        assertTrue(output.contains("is " + Environment.GRAPHQL_TOOLS_VERSION), "the message names the version of the plugin: " + output);
        assertTrue(output.contains("micronaut-graphql-tools-client " + OTHER_VERSION), "the message names the other artifact and version: " + output);
    }

    private static void publishEmptyArtifact(Path repository, String artifact, String version) {
        Path directory = repository.resolve(GROUP_PATH).resolve(artifact).resolve(version);
        try {
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Files.writeString(directory.resolve(artifact + "-" + version + ".pom"), """
                    <?xml version="1.0" encoding="UTF-8"?>
                    <project xmlns="http://maven.apache.org/POM/4.0.0">
                      <modelVersion>4.0.0</modelVersion>
                      <groupId>io.micronaut.graphql.tools</groupId>
                      <artifactId>%s</artifactId>
                      <version>%s</version>
                    </project>
                    """.formatted(artifact, version));
            try (OutputStream out = java.nio.file.Files.newOutputStream(directory.resolve(artifact + "-" + version + ".jar"));
                 JarOutputStream jar = new JarOutputStream(out)) {
                jar.putNextEntry(new JarEntry("META-INF/empty"));
                jar.closeEntry();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

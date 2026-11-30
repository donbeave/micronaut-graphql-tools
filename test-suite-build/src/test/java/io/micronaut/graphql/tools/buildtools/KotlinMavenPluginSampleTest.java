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

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The Kotlin sample compiles the enum, the data classes, the sealed interfaces and the name objects that the generator writes for its schema. */
class KotlinMavenPluginSampleTest extends MavenPluginSampleContract {

    private static final String MODEL = "target/generated-sources/graphql-tools/kotlin/example/api/model/";
    private static final String NAMES = "target/generated-sources/graphql-tools/kotlin/example/api/names/";

    @Override
    String sample() {
        return "maven-plugin-kotlin";
    }

    @Override
    void assertGeneratedSourcesCompiled(MavenSample sample, MavenSample.Result built) {
        assertTrue(java.nio.file.Files.isRegularFile(sample.file(MODEL + "Color.kt")), built.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file(NAMES + "QueryNames.kt")), built.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file("target/classes/example/api/model/Color.class")),
                "the generated enum was compiled with the project:\n" + built.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file("target/classes/example/api/names/QueryNames.class")), built.output());
    }

    /**
     * The snippet lists the generated directory in the {@code sourceDirs} of the Kotlin plugin. This records what the Kotlin plugin of
     * the build does without it: its {@code compile} goal also reads the compile source roots of the project, which the goal of this
     * plugin adds, so the build passes either way; the listing stays in the snippet for the goals and versions that read only
     * {@code sourceDirs}.
     */
    @Test
    void recordsWhetherTheKotlinPluginNeedsTheGeneratedDirectoryInItsSourceDirs() {
        MavenSample sample = MavenSample.copyOf(sample(), "source-dirs");
        Files.replace(sample.file("pom.xml"),
                "<sourceDir>${project.build.directory}/generated-sources/graphql-tools/kotlin</sourceDir>", "");

        MavenSample.Result without = sample.run("clean", "compile");

        Report.record("maven-plugin-kotlin: compile without the generated directory in sourceDirs "
                + (without.exitCode() == 0 ? "passes (the compile source root is read)" : "fails"));
        assertEquals(0, without.exitCode(), without.output());
    }

    /** The classes of the project and of the generated directory are Kotlin classes that the Kotlin plugin compiled, with the generated directory as one of its source roots. */
    @Test
    void theKotlinPluginCompilesTheGeneratedDirectoryAndTheProject() throws java.io.IOException {
        MavenSample sample = MavenSample.copyOf(sample(), "kotlin-compile");

        MavenSample.Result built = sample.run("compile");

        assertEquals(0, built.exitCode(), built.output());
        assertTrue(built.output().contains("--- kotlin:"), built.output());
        for (String type : new String[] {"example/Main", "example/api/model/Product", "example/api/model/Folder", "example/api/model/Node",
                "example/api/model/SearchResult", "example/api/model/Color", "example/api/names/ProductNames"}) {
            byte[] bytes = java.nio.file.Files.readAllBytes(sample.file("target/classes/" + type + ".class"));
            assertTrue(new String(bytes, java.nio.charset.StandardCharsets.ISO_8859_1).contains("kotlin/Metadata"), type + " is a Kotlin class");
        }
    }

    /** The data classes, the sealed interfaces and the name objects are the Kotlin forms of the model, and the project uses them (an exhaustive {@code when} over a sealed interface). */
    @Test
    void dataClassesAndSealedInterfacesAreGeneratedAndCompiledWithTheProject() {
        MavenSample sample = MavenSample.copyOf(sample(), "data-classes");

        MavenSample.Result built = sample.run("compile");

        assertEquals(0, built.exitCode(), built.output());
        assertTrue(Files.read(sample.file(MODEL + "Product.kt")).contains("public data class Product("), built.output());
        assertTrue(Files.read(sample.file(MODEL + "Product.kt")).contains("override val id: String,"), built.output());
        assertTrue(Files.read(sample.file(MODEL + "Node.kt")).contains("public sealed interface Node {"), built.output());
        assertTrue(Files.read(sample.file(MODEL + "SearchResult.kt")).contains("public sealed interface SearchResult"), built.output());
        assertTrue(Files.read(sample.file(NAMES + "ProductNames.kt")).contains("public const val NAME: String = \"name\""), built.output());
        assertFalse(java.nio.file.Files.exists(sample.file("target/generated-sources/graphql-tools/java")), "no Java source is generated");
    }

    /** A schema edit runs the goal again, a type that is removed leaves no stale source, and the compile still passes. */
    @Test
    void aSchemaEditRunsTheGoalAgainAndATypeThatIsRemovedLeavesNoStaleSource() {
        MavenSample sample = MavenSample.copyOf(sample(), "kotlin-edit");
        Files.write(sample.file("src/main/resources/graphql/extra.graphqls"), "type Extra {\n  id: ID!\n}\n");
        MavenSample.Result added = sample.run("compile");
        assertEquals(0, added.exitCode(), added.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file(MODEL + "Extra.kt")), added.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file("target/classes/example/api/model/Extra.class")), added.output());

        Files.deleteTree(sample.file("src/main/resources/graphql/extra.graphqls"));
        MavenSample.Result removed = sample.run("compile");

        assertEquals(0, removed.exitCode(), removed.output());
        assertTrue(removed.output().contains("Generated GraphQL sources in"), removed.output());
        assertFalse(removed.output().contains("up to date, skipped"), removed.output());
        assertFalse(java.nio.file.Files.exists(sample.file(MODEL + "Extra.kt")), removed.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file(MODEL + "Product.kt")), removed.output());
    }
}

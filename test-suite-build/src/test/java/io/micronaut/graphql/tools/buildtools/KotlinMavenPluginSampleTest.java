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

class KotlinMavenPluginSampleTest extends MavenPluginSampleContract {

    @Override
    String sample() {
        return "maven-plugin-kotlin";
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

    /** The classes of the project are Kotlin classes that the Kotlin plugin compiled, with the generated directory as one of its source roots. */
    @Test
    void theKotlinPluginCompilesTheGeneratedDirectoryAndTheProject() throws java.io.IOException {
        MavenSample sample = MavenSample.copyOf(sample(), "kotlin-compile");

        MavenSample.Result built = sample.run("compile");

        assertEquals(0, built.exitCode(), built.output());
        assertTrue(built.output().contains("--- kotlin:"), built.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file("target/generated-sources/graphql-tools/kotlin/placed/Placed.kt")), built.output());
        for (String type : new String[] {"example/Main", "placed/Placed"}) {
            byte[] bytes = java.nio.file.Files.readAllBytes(sample.file("target/classes/" + type + ".class"));
            assertTrue(new String(bytes, java.nio.charset.StandardCharsets.ISO_8859_1).contains("kotlin/Metadata"), type + " is a Kotlin class");
        }
    }

    /** A schema edit runs the goal again, the file of the Kotlin directory that it does not own stays, and the compile still passes. */
    @Test
    void aSchemaEditRunsTheGoalAgainAndKeepsTheKotlinSourceThatItDoesNotOwn() {
        MavenSample sample = MavenSample.copyOf(sample(), "kotlin-edit");
        assertEquals(0, sample.run("compile").exitCode());

        Files.replace(sample.file("src/main/resources/graphql/schema.graphqls"), "hello: String", "hello: String\n  other: Int");
        MavenSample.Result changed = sample.run("compile");

        assertEquals(0, changed.exitCode(), changed.output());
        assertTrue(changed.output().contains("Generated GraphQL sources in"), changed.output());
        assertFalse(changed.output().contains("up to date, skipped"), changed.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file("target/classes/placed/Placed.class")), changed.output());
    }
}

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

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What the Gradle plugin proves for the Kotlin output, with the processor of the compile-time checks that the sample declares: the
 * task {@code generateGraphQL} writes Kotlin sources, the Kotlin compiler compiles them with the hand-written resolvers that implement
 * the generated contracts, the processor runs over both, and a schema change that the resolver does not follow fails the compilation.
 */
abstract class KotlinGeneratedGradleSampleContract {

    private static final String SCHEMA = "src/main/resources/graphql/schema.graphqls";
    private static final String GENERATED = "build/generated/sources/graphqlTools/main/example/api/";

    /** The directory name of the sample under {@code samples}. */
    abstract String sample();

    /** The path of the task of the processor: {@code :kspKotlin} or {@code :kaptKotlin}. */
    abstract String processorTask();

    @Test
    void theGeneratedKotlinIsCompiledAndProcessedWithTheResolvers() {
        GradleSample sample = GradleSample.copyOf(sample(), "generate");

        BuildResult built = sample.build(":classes");

        assertEquals(TaskOutcome.SUCCESS, GradleSample.outcome(built, ":generateGraphQL"));
        assertEquals(TaskOutcome.SUCCESS, GradleSample.outcome(built, processorTask()));
        assertEquals(TaskOutcome.SUCCESS, GradleSample.outcome(built, ":compileKotlin"));
        assertTrue(java.nio.file.Files.isRegularFile(sample.file(GENERATED + "model/Book.kt")), "the generator wrote Kotlin: " + built.getOutput());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file(GENERATED + "resolver/BookQueryResolver.kt")), built.getOutput());
        assertTrue(Files.read(sample.file(GENERATED + "model/Book.kt")).contains("public data class Book("), "a data class");
        assertTrue(java.nio.file.Files.isRegularFile(sample.file("build/classes/kotlin/main/example/api/model/Book.class")),
                "the project compiled the generated model");
        assertTrue(java.nio.file.Files.isRegularFile(sample.file("build/classes/kotlin/main/example/BookQuery.class")),
                "the project compiled the resolver of the generated contract");
    }

    @Test
    void aSchemaEditRegeneratesAndAResolverThatDoesNotFollowItFailsTheCompilation() {
        GradleSample sample = GradleSample.copyOf(sample(), "drift");
        Path schema = sample.file(SCHEMA);
        assertEquals(TaskOutcome.SUCCESS, GradleSample.outcome(sample.build(":classes"), ":generateGraphQL"));

        BuildResult unchanged = sample.build(":classes");
        assertEquals(TaskOutcome.UP_TO_DATE, GradleSample.outcome(unchanged, ":generateGraphQL"), "nothing changed");

        Files.replace(schema, "pages: Int", "pages: Int\n  isbn: String");
        BuildResult edited = sample.build(":generateGraphQL");
        assertEquals(TaskOutcome.SUCCESS, GradleSample.outcome(edited, ":generateGraphQL"), "a schema edit regenerates");
        assertTrue(Files.read(sample.file(GENERATED + "model/Book.kt")).contains("val isbn: String?"), "the new field is in the data class");
        assertEquals(TaskOutcome.FAILED, GradleSample.outcome(sample.buildAndFail(":classes"), ":compileKotlin"),
                "the resolver still builds a Book without the new component");
    }
}

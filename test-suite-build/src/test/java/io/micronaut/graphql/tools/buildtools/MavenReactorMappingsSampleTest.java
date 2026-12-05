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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A clean reactor build sees generated type mappings before the producer is compiled, and does not reuse a removed mapping. */
class MavenReactorMappingsSampleTest {

    private static final String SAMPLE = "maven-reactor-mappings";
    private static final String MAPPINGS = "META-INF/micronaut-graphql-tools/type-mappings.properties";

    @Test
    void mappingsAreAvailableAtGenerateSourcesAndRemovedMappingsDoNotLeakFromClasses() throws Exception {
        MavenSample sample = MavenSample.copyOf(SAMPLE, "reactor-mappings");

        MavenSample.Result generated = sample.run("generate-sources");

        assertEquals(0, generated.exitCode(), generated.output());
        assertFalse(Files.exists(sample.file("common/target/classes")), "the ordinary reactor dependency has not reached compile");
        assertFalse(Files.exists(sample.file("producer/target/classes")), "the producer has not reached compile");
        assertFalse(Files.exists(sample.file("manual-producer/target/classes")), "the manual-mapping producer has not reached compile");
        assertFalse(Files.exists(sample.file("consumer/target/classes")), "the consumer has not reached compile");
        String generatedSources = javaSources(sample.file("consumer/target/generated-sources/graphql-tools/java"));
        assertTrue(generatedSources.contains("example.producer.model.Pet"), generated.output());
        assertTrue(Files.readString(sample.file("producer/target/generated-mappings/resources/" + MAPPINGS))
                .contains("Pet=example.producer.model.Pet"), generated.output());
        assertFalse(Files.exists(sample.file("manual-producer/target/generated-sources/graphql-tools/resources/" + MAPPINGS)), generated.output());
        assertTrue(Files.isRegularFile(sample.file("manual-producer/src/main/resources/" + MAPPINGS)), generated.output());

        Files.writeString(sample.file("consumer/src/main/resources/graphql/schema.graphqls"),
                "type Query { pet: Pet money: Money }\nscalar Money\n");
        MavenSample.Result compiled = sample.run("compile");

        assertEquals(0, compiled.exitCode(), compiled.output());
        assertTrue(Files.isRegularFile(sample.file("common/target/classes/example/common/CommonType.class")), compiled.output());
        assertTrue(Files.isRegularFile(sample.file("producer/target/classes/example/producer/model/Pet.class")), compiled.output());
        assertTrue(Files.isRegularFile(sample.file("manual-producer/target/classes/" + MAPPINGS)), compiled.output());
        assertTrue(hasClassUnder(sample.file("consumer/target/classes/example/consumer/resolver")), compiled.output());
        assertTrue(Files.isRegularFile(sample.file("producer/target/classes/" + MAPPINGS)), compiled.output());
        String compiledSources = javaSources(sample.file("consumer/target/generated-sources/graphql-tools/java"));
        assertTrue(compiledSources.contains("example.producer.model.Pet"), compiled.output());
        assertTrue(compiledSources.contains("BigDecimal"), compiled.output());

        Files.writeString(sample.file("producer/src/main/resources/graphql/schema.graphqls"), "type Query { hello: String! }\n");
        MavenSample.Result removed = sample.run("clean", "compile");

        assertNotEquals(0, removed.exitCode(), removed.output());
        assertTrue(removed.output().contains("[unknown-type]"), removed.output());
        assertFalse(Files.exists(sample.file("producer/target/generated-mappings/resources/" + MAPPINGS)), removed.output());
        assertFalse(Files.exists(sample.file("producer/target/classes/" + MAPPINGS)), removed.output());
    }

    private static String javaSources(Path root) throws IOException {
        try (Stream<Path> files = Files.walk(root)) {
            return files.filter(path -> Files.isRegularFile(path) && path.toString().endsWith(".java"))
                    .map(path -> {
                        try {
                            return Files.readString(path);
                        } catch (IOException e) {
                            throw new java.io.UncheckedIOException(e);
                        }
                    })
                    .collect(Collectors.joining("\n"));
        }
    }

    private static boolean hasClassUnder(Path root) throws IOException {
        try (Stream<Path> files = Files.walk(root)) {
            return files.anyMatch(path -> Files.isRegularFile(path) && path.toString().endsWith(".class"));
        }
    }
}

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
import java.util.List;
import java.util.jar.JarFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The sample application of the guide with the Maven plugin: the plugin and the library come from the repository of this build. */
class CodegenApplicationMavenSampleTest {

    @Test
    void theApplicationGeneratesCompilesAndAnswersAQuery() {
        MavenSample sample = MavenSample.copyOf("codegen-application-maven", "run");

        MavenSample.Result built = sample.run("compile", "exec:java");

        assertEquals(0, built.exitCode(), built.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file("target/generated-sources/graphql-tools/java/example/generated/resolver/BookQueryResolver.java")),
                "the goal wrote the contract of Query.book:\n" + built.output());
        assertTrue(built.output().contains("errors: []"), built.output());
        assertTrue(built.output().contains("data: {book={id=7, title=Title 7, genre=FICTION}, books=[{id=1}]}"),
                "a query reaches the resolvers that implement the generated contracts:\n" + built.output());
        Report.record("codegen-application-maven generates with the Maven plugin from the repository and answers a query");
    }

    @Test
    void packageIncludesOnlyTheExpectedBindingIndexWhenMappingsAreDisabled() throws IOException {
        MavenSample sample = MavenSample.copyOf("codegen-application-maven", "binding-index-package");
        Files.writeString(sample.file("src/main/resources/ordinary.txt"), "ordinary project resource\n");

        MavenSample.Result built = sample.run(
                "-Dmicronaut.graphql.tools.codegen.generate.binding.index=true",
                "-Dmicronaut.graphql.tools.codegen.publish.type.mappings=false",
                "package");

        assertEquals(0, built.exitCode(), built.output());
        String artifact = "target/codegen-application-maven-0.1.jar";
        try (JarFile jar = new JarFile(sample.file(artifact).toFile())) {
            List<String> entries = jar.stream().map(entry -> entry.getName()).toList();
            assertTrue(entries.contains("META-INF/micronaut-graphql-tools/binding-index/example/generated/resolver/binding-index.expected"),
                    "the package contains the generated expected binding index: " + entries);
            assertEquals(1, entries.stream().filter("ordinary.txt"::equals).count(),
                    "index filtering preserves each ordinary project resource once: " + entries);
            assertFalse(entries.contains("META-INF/micronaut-graphql-tools/type-mappings.properties"),
                    "disabled type mappings are not packaged: " + entries);
            assertFalse(entries.contains("META-INF/micronaut-graphql-tools/codegen-version.properties"),
                    "the type-mapping version stamp is not packaged: " + entries);
        }
        Report.record("the Maven plugin packages the generated binding index without mappings or their version stamp");
    }
}

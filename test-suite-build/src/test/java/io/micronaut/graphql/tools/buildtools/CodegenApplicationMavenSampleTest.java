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
}

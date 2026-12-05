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

class MavenSchemaExportSampleTest {

    @Test
    void theGoalExportsTheCustomizedRuntimeSchemaAsBothFormats() {
        MavenSample sample = MavenSample.copyOf("schema-export-maven", "export");

        MavenSample.Result built = sample.run("-Dmicronaut.environments=schema-export-test", "process-classes");

        assertEquals(0, built.exitCode(), built.output());
        String sdl = Files.read(sample.file("target/graphql-schema/schema.graphqls"));
        String introspection = Files.read(sample.file("target/graphql-schema/introspection.json"));
        assertTrue(sdl.contains("type Query"), sdl);
        assertTrue(sdl.contains("greeting: String!"), sdl);
        assertTrue(sdl.contains("Customized at build time"), sdl);
        assertTrue(sdl.contains("Environment customizer active"), sdl);
        assertTrue(introspection.contains("\"__schema\""), introspection);
        assertTrue(introspection.contains("\"greeting\""), introspection);
        assertTrue(introspection.contains("Customized at build time"), introspection);
        assertTrue(introspection.contains("Environment customizer active"), introspection);
    }

    @Test
    void theGoalRemovesOldArtifactsWhenTheApplicationFailsToStart() {
        MavenSample sample = MavenSample.copyOf("schema-export-maven", "failure");
        Files.write(sample.file("target/graphql-schema/schema.graphqls"), "previous schema");
        Files.write(sample.file("target/graphql-schema/introspection.json"), "previous introspection");
        Files.replace(sample.file("src/main/java/example/SchemaCustomizerFactory.java"),
                "return schema -> schema.transform(builder -> builder.query(schema.getQueryType()\n"
                        + "                .transform(query -> query.description(\"Customized at build time\"))));",
                "return schema -> { throw new IllegalStateException(\"Schema export failure fixture\"); };");

        MavenSample.Result failed = sample.run("process-classes");

        assertTrue(failed.exitCode() != 0, failed.output());
        assertFalse(java.nio.file.Files.exists(sample.file("target/graphql-schema/schema.graphqls")));
        assertFalse(java.nio.file.Files.exists(sample.file("target/graphql-schema/introspection.json")));
    }
}

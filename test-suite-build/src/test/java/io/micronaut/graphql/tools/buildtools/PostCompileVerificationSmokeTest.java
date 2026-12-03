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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Records an integration smoke measurement for the verifier child process on a successfully bound large schema. */
class PostCompileVerificationSmokeTest {

    private static final int TYPES = 1_000;
    private static final int FIELDS_PER_TYPE = 20;
    private static final int WARMUPS = 2;
    private static final int ITERATIONS = 5;
    private static final Pattern DURATION = Pattern.compile("GraphQL post-compile verification completed in (\\d+) ms using Java (\\d+)");

    @Test
    void verifiesALargeSchemaAndRecordsAnIntegrationSmokeMeasurement() throws IOException {
        GradleSample sample = GradleSample.copyOfForPostCompileVerification("java-gradle", "postcompile-large-schema");
        writeLargeSchema(sample);

        for (int i = 0; i < WARMUPS; i++) {
            verify(sample);
        }
        List<Measurement> measurements = new ArrayList<>();
        for (int i = 0; i < ITERATIONS; i++) {
            measurements.add(verify(sample));
        }
        measurements.sort(Comparator.comparingLong(Measurement::elapsedMillis));

        Measurement minimum = measurements.getFirst();
        Measurement median = measurements.get(measurements.size() / 2);
        Measurement maximum = measurements.getLast();
        Report.record("post-compile verification integration smoke (not a benchmark): " + TYPES + " object types, "
                + (TYPES * FIELDS_PER_TYPE) + " object fields; child-JVM median " + median.elapsedMillis() + " ms, range "
                + minimum.elapsedMillis() + "–" + maximum.elapsedMillis() + " ms (" + ITERATIONS + " runs after "
                + WARMUPS + " warmups; child Java " + median.javaVersion() + "; test JVM "
                + System.getProperty("java.version") + " / " + System.getProperty("java.vm.name")
                + "; host " + System.getProperty("os.name") + " " + System.getProperty("os.arch") + ", "
                + Runtime.getRuntime().availableProcessors() + " processors; Gradle " + gradleVersion() + ")");
    }

    private static Measurement verify(GradleSample sample) throws IOException {
        BuildResult built = sample.build("verifyGraphQL");
        assertEquals(TaskOutcome.SUCCESS, GradleSample.outcome(built, ":verifyGraphQL"), built.getOutput());
        Path manifest = sample.file("build/reports/graphql-tools/binding.manifest");
        assertTrue(Files.isRegularFile(manifest), built.getOutput());
        String contents = Files.readString(manifest);
        assertTrue(contents.contains("Type0999.field0019:"), "the last generated model field was bound");
        Matcher duration = DURATION.matcher(built.getOutput());
        assertTrue(duration.find(), "the task reports the time spent verifying:\n" + built.getOutput());
        return new Measurement(Long.parseLong(duration.group(1)), duration.group(2));
    }

    private static void writeLargeSchema(GradleSample sample) throws IOException {
        Path schema = sample.file(Expect.SCHEMA);
        StringBuilder sdl = new StringBuilder(Files.readString(schema));
        int queryClose = sdl.indexOf("}");
        StringBuilder fields = new StringBuilder();
        StringBuilder types = new StringBuilder();
        StringBuilder methods = new StringBuilder();
        methods.append("package example;\n\n")
                .append("import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;\n")
                .append("import jakarta.inject.Singleton;\n\n")
                .append("@Singleton\n@GraphQLRootResolver\npublic final class LargeQuery {\n");

        for (int type = 0; type < TYPES; type++) {
            String typeName = "Type" + String.format(Locale.ROOT, "%04d", type);
            String fieldName = "large" + String.format(Locale.ROOT, "%04d", type);
            fields.append("  ").append(fieldName).append(": ").append(typeName).append('\n');
            methods.append("    public ").append(typeName).append(' ').append(fieldName).append("() { return null; }\n");

            types.append("\ntype ").append(typeName).append(" {\n");
            StringBuilder source = new StringBuilder("package example;\n\n")
                    .append("import io.micronaut.graphql.tools.annotation.GraphQLType;\n\n")
                    .append("@GraphQLType\npublic record ").append(typeName).append('(');
            for (int field = 0; field < FIELDS_PER_TYPE; field++) {
                String property = "field" + String.format(Locale.ROOT, "%04d", field);
                if (field != 0) {
                    source.append(", ");
                }
                source.append("String ").append(property);
                types.append("  ").append(property).append(": String\n");
            }
            source.append(") { }\n");
            types.append("}\n");
            Files.writeString(sample.file("src/main/java/example/" + typeName + ".java"), source);
        }
        methods.append("}\n");
        sdl.insert(queryClose, fields);
        sdl.append(types);
        Files.writeString(schema, sdl);
        Files.writeString(sample.file("src/main/java/example/LargeQuery.java"), methods);
    }

    private static String gradleVersion() {
        return System.getProperty("sample.gradle.version", "TestKit");
    }

    private record Measurement(long elapsedMillis, String javaVersion) {
    }
}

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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KotlinKspJavaEnumTest {

    private static final String SCHEMA = """
            enum Choice {
              EXACT
            }

            input SearchInput {
              choice: Choice!
            }

            type Query {
              search(input: SearchInput!): String!
            }
            """;

    @Test
    void acceptsTheJavaEnumConstantsDeclaredByTheSchema() {
        GradleSample sample = sample("java-enum-exact", "EXACT");

        BuildResult result = sample.build(":kspKotlin", "--info");

        assertEquals(TaskOutcome.SUCCESS, GradleSample.outcome(result, ":kspKotlin"), result.getOutput());
        Expect.clientChecked(result.getOutput());
    }

    @Test
    void rejectsAnExtraJavaEnumConstant() {
        GradleSample sample = sample("java-enum-extra", "EXACT, EXTRA");

        BuildResult result = sample.buildAndFail(":kspKotlin", "--info");

        assertEquals(TaskOutcome.FAILED, GradleSample.outcome(result, ":kspKotlin"), result.getOutput());
        assertTrue(result.getOutput().lines().anyMatch(line -> line.contains("[client-variable-type]")
                && line.contains("whose constants [EXTRA] are not values")), result.getOutput());
    }

    private static GradleSample sample(String scenario, String constants) {
        GradleSample sample = GradleSample.copyOf("kotlin-ksp-client", scenario);
        Files.write(sample.file(Expect.CLIENT_SCHEMA), SCHEMA);
        Files.write(sample.file(Expect.CLIENT_OPERATION), """
                query Search($input: SearchInput!) {
                  search(input: $input)
                }
                """);
        Files.write(sample.file("src/main/kotlin/example/CatalogClient.kt"), """
                package example

                import io.micronaut.graphql.tools.client.annotation.GraphQLClient
                import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

                @GraphQLClient(schema = "catalog")
                interface CatalogClient {
                    @GraphQLOperation("Search")
                    fun search(input: SearchInput): String
                }
                """);
        Files.write(sample.file("src/main/java/example/SearchInput.java"), """
                package example;

                public record SearchInput(Choice choice) {
                }
                """);
        Files.write(sample.file("src/main/java/example/Choice.java"), """
                package example;

                public enum Choice {
                    %s;

                    public static final Choice ALIAS = EXACT;

                    public static final class Fallback {
                        private Fallback() {
                        }
                    }
                }
                """.formatted(constants));
        return sample;
    }
}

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
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The check of the generation profile (#130): the outcome of each scenario and the budgets, on measurements that this spec writes. */
class GenerationPerfReportTest {

    private static final List<String> SCENARIOS = List.of("generate-cold", "generate-warm", "generate-cached", "noop", "sdl-edit", "java-edit",
            "sdl-edit-processor", "java-edit-processor");

    @Test
    void measurementsThatMeetTheOutcomesAndTheBudgetsPass() throws IOException {
        GenerationPerf.Outcome outcome = GenerationPerf.check(csv(), log("EXECUTED", "UP_TO_DATE", "FROM_CACHE", 700), budget(), 3, "environment");

        assertEquals(List.of(), outcome.violations());
        assertTrue(outcome.report().contains("| generate-cold | 1000 | EXECUTED (700) | 700 |"), outcome.report());
        assertTrue(outcome.report().contains("| generate-cached | 1000 | FROM_CACHE (700) | - |"), outcome.report());
        assertTrue(outcome.report().contains("environment"), outcome.report());
    }

    @Test
    void anUnchangedBuildThatRunsTheGeneratorFails() throws IOException {
        GenerationPerf.Outcome outcome = GenerationPerf.check(csv(), log("EXECUTED", "EXECUTED", "FROM_CACHE", 700), budget(), 3, "environment");

        assertTrue(outcome.violations().stream().anyMatch(v -> v.startsWith("noop: generateGraphQL was not UP_TO_DATE")), outcome.violations().toString());
        assertTrue(outcome.violations().stream().anyMatch(v -> v.startsWith("java-edit: generateGraphQL was not UP_TO_DATE")), outcome.violations().toString());
    }

    @Test
    void aGeneratorActionOverItsBudgetFails() throws IOException {
        GenerationPerf.Outcome outcome = GenerationPerf.check(csv(), log("EXECUTED", "UP_TO_DATE", "FROM_CACHE", 5000), budget(), 3, "environment");

        assertTrue(outcome.violations().stream().anyMatch(v -> v.contains("generate-cold generator action: 5000 ms exceeds the budget of 3000 ms")),
                outcome.violations().toString());
    }

    @Test
    void aScenarioThatWasNotMeasuredFails() throws IOException {
        GenerationPerf.Outcome outcome = GenerationPerf.check(csv(), List.of(), budget(), 3, "environment");

        assertEquals(SCENARIOS.size(), outcome.violations().stream().filter(v -> v.contains("generateGraphQL was not")).count(), outcome.violations().toString());
    }

    private static Properties budget() throws IOException {
        return GenerationPerf.parse("generate-cold.generate=3000\nnoop.build=2000\n");
    }

    private static List<String> csv() {
        List<String> lines = new ArrayList<>();
        lines.add("scenario," + String.join(",", SCENARIOS));
        lines.add("warm-up build #1," + "99999,".repeat(SCENARIOS.size() - 1) + "99999");
        for (int i = 1; i <= 3; i++) {
            lines.add("measured build #" + i + "," + "1000.0,".repeat(SCENARIOS.size() - 1) + "1000.0");
        }
        return lines;
    }

    /** Four warm-up lines that the check ignores, then three measured lines per scenario. */
    private static List<String> log(String generate, String unchanged, String cached, long action) {
        List<String> lines = new ArrayList<>();
        for (String scenario : SCENARIOS) {
            String outcome = switch (scenario) {
                case "noop", "java-edit", "java-edit-processor" -> unchanged;
                case "generate-cached" -> cached;
                default -> generate;
            };
            lines.add(scenario + " generateGraphQL EXECUTED 9999 9999");
            for (int i = 0; i < 3; i++) {
                lines.add(scenario + " generateGraphQL " + outcome + " " + action + " " + (outcome.equals("EXECUTED") ? action : 0));
            }
        }
        return lines;
    }
}

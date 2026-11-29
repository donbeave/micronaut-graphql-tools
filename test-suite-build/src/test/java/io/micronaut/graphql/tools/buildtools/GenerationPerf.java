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

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * The generation times (#130). It reads what the gradle-profiler scenarios of {@code generation.scenarios} measured, writes a table
 * (cold, warm, restored from the cache, unchanged, a one-field schema edit, an unrelated edit, the last two again with the Micronaut annotation processor) with the JVM, the Gradle version and the machine, and fails
 * when an outcome is not the one the scenario stands for or a median exceeds its budget. The class has a {@code main} that the
 * Gradle task {@code generationPerf} runs.
 *
 * <p>Layout of the results under the output directory: {@code benchmark.csv} (gradle-profiler) and {@code generation-tasks.txt} (one
 * line per observed task of every build: {@code <scenario> <task> <outcome> <task ms> <action ms>}). A budget key is
 * {@code <scenario>.<generate|build>}: the median action time of the generator, or the median build time, in milliseconds.
 */
public final class GenerationPerf {

    private static final String MEASURED = "measured build #";
    private static final String GENERATE = "generateGraphQL";
    private static final List<String> SCENARIOS = List.of("generate-cold", "generate-warm", "generate-cached", "noop", "sdl-edit", "java-edit",
            "sdl-edit-processor", "java-edit-processor");

    /** The outcome of {@code generateGraphQL} that each scenario stands for. */
    private static final Map<String, String> EXPECTED = Map.of("generate-cold", "EXECUTED", "generate-warm", "EXECUTED",
            "generate-cached", "FROM_CACHE", "noop", "UP_TO_DATE", "sdl-edit", "EXECUTED", "java-edit", "UP_TO_DATE",
            "sdl-edit-processor", "EXECUTED", "java-edit-processor", "UP_TO_DATE");

    private GenerationPerf() {
    }

    /** What a check found: the report and the outcomes or budgets that were not met. */
    record Outcome(String report, List<String> violations) {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 5) {
            throw new IllegalArgumentException("usage: <output-dir> <budget-file> <report-file> <iterations> <gradle-version>");
        }
        Properties budget = new Properties();
        budget.load(Files.newBufferedReader(Path.of(args[1])));
        Path output = Path.of(args[0]);
        int iterations = Integer.parseInt(args[3]);
        Outcome outcome = check(Files.readAllLines(output.resolve("benchmark.csv")), Files.readAllLines(output.resolve("generation-tasks.txt")),
                budget, iterations, environment(args[4]));
        Path report = Path.of(args[2]);
        Files.createDirectories(report.getParent());
        Files.writeString(report, outcome.report());
        System.out.println(outcome.report());
        if (!outcome.violations().isEmpty()) {
            System.err.println("Generation performance check failed:");
            outcome.violations().forEach(v -> System.err.println("  " + v));
            System.exit(1);
        }
    }

    static Outcome check(List<String> csv, List<String> taskLog, Properties budget, int iterations, String environment) {
        Map<String, Long> builds = medians(csv);
        Map<String, List<String[]>> runs = lastRuns(taskLog, iterations);
        List<String> violations = new ArrayList<>();
        StringBuilder report = new StringBuilder();
        report.append("### Generation of 1,000 types and 20,000 fields (median of ").append(iterations).append(" measured builds, milliseconds)\n\n")
                .append(environment).append("\n\n")
                .append("| scenario | build | generateGraphQL | generator action | compileJava | build budget | action budget |\n")
                .append("| --- | ---: | --- | ---: | --- | ---: | ---: |\n");
        for (String scenario : SCENARIOS) {
            List<String[]> generate = runs.getOrDefault(scenario + " " + GENERATE, List.of());
            List<String[]> compile = runs.getOrDefault(scenario + " compileJava", List.of());
            Long build = builds.get(scenario);
            Long action = generate.isEmpty() ? null : median(generate.stream().map(r -> Long.parseLong(r[4])).toList());
            String buildBudget = budget.getProperty(scenario + ".build");
            String actionBudget = budget.getProperty(scenario + ".generate");
            report.append("| ").append(scenario).append(" | ").append(cell(build)).append(" | ").append(describe(generate, 3))
                    .append(" | ").append(action == null || action == 0 ? "-" : String.valueOf(action)).append(" | ")
                    .append(describe(compile, 4)).append(" | ").append(buildBudget == null ? "-" : buildBudget).append(" | ")
                    .append(actionBudget == null ? "-" : actionBudget).append(" |\n");
            if (generate.size() < iterations || generate.stream().anyMatch(r -> !r[2].equals(EXPECTED.get(scenario)))) {
                violations.add(scenario + ": " + GENERATE + " was not " + EXPECTED.get(scenario) + " in all " + iterations + " measured builds: "
                        + generate.stream().map(r -> r[2]).toList());
            }
            limit(violations, scenario + " build", build, buildBudget);
            limit(violations, scenario + " generator action", action, actionBudget);
        }
        return new Outcome(report.toString(), violations);
    }

    private static void limit(List<String> violations, String what, Long measured, String budget) {
        if (budget == null) {
            return;
        }
        if (measured == null) {
            violations.add(what + ": not measured");
        } else if (measured > Long.parseLong(budget.trim())) {
            violations.add(what + ": " + measured + " ms exceeds the budget of " + budget + " ms");
        }
    }

    /** The outcome of the runs of a task and the median of the column: {@code EXECUTED (1200)} or {@code UP_TO_DATE (150)}. */
    private static String describe(List<String[]> runs, int column) {
        if (runs.isEmpty()) {
            return "-";
        }
        List<String> outcomes = runs.stream().map(r -> r[2]).distinct().toList();
        return String.join("/", outcomes) + " (" + median(runs.stream().map(r -> Long.parseLong(r[column])).toList()) + ")";
    }

    private static String cell(Long value) {
        return value == null ? "-" : String.valueOf(value);
    }

    /** Key {@code <scenario> <task>}: the last {@code iterations} lines of the task in the scenario, the measured builds. */
    static Map<String, List<String[]>> lastRuns(List<String> lines, int iterations) {
        Map<String, List<String[]>> all = new LinkedHashMap<>();
        for (String line : lines) {
            String[] parts = line.trim().split("\\s+");
            if (parts.length == 5) {
                all.computeIfAbsent(parts[0] + " " + parts[1], k -> new ArrayList<>()).add(parts);
            }
        }
        Map<String, List<String[]>> last = new LinkedHashMap<>();
        all.forEach((key, list) -> last.put(key, list.subList(Math.max(0, list.size() - iterations), list.size())));
        return last;
    }

    /** The median of the measured builds of each scenario column of a gradle-profiler benchmark.csv. */
    static Map<String, Long> medians(List<String> csv) {
        String[] header = csv.get(0).split(",");
        Map<String, List<Long>> values = new LinkedHashMap<>();
        for (int i = 1; i < header.length; i++) {
            values.put(header[i], new ArrayList<>());
        }
        for (String line : csv) {
            if (line.startsWith(MEASURED)) {
                String[] cells = line.split(",");
                for (int i = 1; i < header.length; i++) {
                    values.get(header[i]).add(Math.round(Double.parseDouble(cells[i])));
                }
            }
        }
        Map<String, Long> result = new LinkedHashMap<>();
        values.forEach((name, list) -> {
            if (!list.isEmpty()) {
                result.put(name, median(list));
            }
        });
        return result;
    }

    private static long median(List<Long> values) {
        List<Long> sorted = new ArrayList<>(values);
        Collections.sort(sorted);
        int n = sorted.size();
        return n % 2 == 1 ? sorted.get(n / 2) : Math.round((sorted.get(n / 2 - 1) + sorted.get(n / 2)) / 2.0);
    }

    static Properties parse(String text) throws IOException {
        Properties properties = new Properties();
        properties.load(new java.io.StringReader(text));
        return properties;
    }

    private static String environment(String gradleVersion) {
        return "JVM " + System.getProperty("java.vm.vendor") + " " + Runtime.version() + ", Gradle " + gradleVersion + ", "
                + System.getProperty("os.name") + " " + System.getProperty("os.arch") + ", " + Runtime.getRuntime().availableProcessors()
                + " processors, load average " + ManagementFactory.getOperatingSystemMXBean().getSystemLoadAverage();
    }
}

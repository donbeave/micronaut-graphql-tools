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
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What the generation of a large schema costs the rest of the build (#130). The sample has the synthetic schema of 1,000 types and
 * 20,000 fields ({@link SyntheticSchema}). A one-field edit of the schema changes the generated files of that type only (the task
 * recreates its output directory, so the files are compared by content), and the compiler rewrites the classes of that type and of the types that refer to it. An edit of an unrelated class leaves the generation
 * up to date and rewrites the one class file that a build without the plugin rewrites. The times are measured by the gradle-profiler
 * scenarios ({@code generation.scenarios}), not here.
 */
class GenerationPerfTest {

    private static final String SAMPLE = "generation-perf";
    private static final String SCHEMA = "src/main/resources/graphql/schema.graphqls";
    private static final String EDITED_TYPE = "T" + SyntheticSchema.EDITED;
    private static final String GENERATED = "build/generated/sources/graphqlTools/main";
    private static final String UNRELATED = "src/main/java/example/Unrelated.java";

    @Test
    void aOneFieldSchemaEditChangesTheFilesOfOneTypeAndTheCompileTouchesItsDependents() {
        GradleSample sample = prepared("schema-edit");
        sample.build("classes");
        Map<String, String> sourcesBefore = contents(sample.file(GENERATED), sample.dir());
        Map<String, String> classesBefore = snapshot(sample.file("build/classes"), sample.dir());
        assertTrue(sourcesBefore.size() > SyntheticSchema.typeCount(), "the generator wrote the files of the schema: " + sourcesBefore.size());

        Files.replace(sample.file(SCHEMA), "type " + EDITED_TYPE + " {\n", "type " + EDITED_TYPE + " {\n  added: String\n");
        BuildResult edited = sample.build("classes");

        assertEquals(TaskOutcome.SUCCESS, GradleSample.outcome(edited, ":generateGraphQL"));
        Set<String> sources = rewritten(sourcesBefore, contents(sample.file(GENERATED), sample.dir()));
        Set<String> classes = rewritten(classesBefore, snapshot(sample.file("build/classes"), sample.dir()));
        Set<String> referrers = referrers(Files.read(sample.file(SCHEMA)));
        Report.record(SAMPLE + ": a one-field edit of " + EDITED_TYPE + " changed " + sources.size() + " of " + sourcesBefore.size()
                + " generated files " + sources + " and " + classes.size() + " of " + classesBefore.size() + " class files " + classes
                + " (types that refer to it: " + referrers + ")");

        assertTrue(sources.stream().allMatch(file -> file.contains(EDITED_TYPE)), "only files of " + EDITED_TYPE + " change: " + sources);
        assertTrue(sources.stream().anyMatch(file -> file.endsWith("/model/" + EDITED_TYPE + ".java")), "the type itself changes: " + sources);
        Set<String> expected = new TreeSet<>(Set.of("build/classes/java/main/example/model/" + EDITED_TYPE + ".class",
                "build/classes/java/main/example/names/" + EDITED_TYPE + "Names.class"));
        referrers.forEach(type -> expected.add("build/classes/java/main/example/model/" + type + ".class"));
        assertEquals(expected, classes, "the compile touches the edited type, its name constants and the types that refer to it");
        assertTrue(classes.size() < classesBefore.size() / 100, "a small part of the classes is rewritten: " + classes.size());
    }

    @Test
    void anUnrelatedJavaEditRewritesAsManyClassFilesAsABuildWithoutThePlugin() {
        GradleSample with = prepared("java-edit");
        GradleSample control = control("java-edit-control");
        with.build("classes");
        control.build("classes");
        Map<String, String> before = snapshot(with.file("build/classes"), with.dir());
        Map<String, String> controlBefore = snapshot(control.file("build/classes"), control.dir());

        Files.replace(with.file(UNRELATED), "return 42;", "return 43;");
        Files.replace(control.file(UNRELATED), "return 42;", "return 43;");
        BuildResult built = with.build("classes");
        control.build("classes");

        assertEquals(TaskOutcome.UP_TO_DATE, GradleSample.outcome(built, ":generateGraphQL"), "the generator does not run");
        Set<String> rewritten = rewritten(before, snapshot(with.file("build/classes"), with.dir()));
        Set<String> controlRewritten = rewritten(controlBefore, snapshot(control.file("build/classes"), control.dir()));
        Report.record(SAMPLE + ": an edit of an unrelated class rewrote " + rewritten.size() + " class file with the plugin and "
                + controlRewritten.size() + " without it");
        assertEquals(1, controlRewritten.size(), "the control rewrites the class: " + controlRewritten);
        assertEquals(controlRewritten.size(), rewritten.size(), "the plugin adds no class file to rewrite: " + rewritten);
    }

    @Test
    void anUnrelatedJavaEditWithTheMicronautProcessorRewritesOneClassFileToo() {
        GradleSample sample = prepared("java-edit-processor").withArguments("-PmicronautProcessor=true");
        sample.build("classes");
        Map<String, String> before = snapshot(sample.file("build/classes"), sample.dir());

        Files.replace(sample.file(UNRELATED), "return 42;", "return 43;");
        BuildResult built = sample.build("classes");

        assertEquals(TaskOutcome.UP_TO_DATE, GradleSample.outcome(built, ":generateGraphQL"), "the generator does not run");
        Set<String> rewritten = rewritten(before, snapshot(sample.file("build/classes"), sample.dir()));
        Report.record(SAMPLE + ": an edit of an unrelated class rewrote " + rewritten.size() + " of " + before.size()
                + " class files with the Micronaut annotation processor (incremental) on the processor path");
        assertEquals(1, rewritten.size(), "only the edited class is compiled: " + rewritten);
        assertTrue(rewritten.iterator().next().endsWith("/Unrelated.class"), "the edited class is compiled: " + rewritten);
    }

    @Test
    void anUnchangedBuildRunsNeitherTheGeneratorNorTheCompiler() {
        GradleSample sample = prepared("unchanged");
        sample.build("classes");

        BuildResult again = sample.build("classes");

        assertEquals(TaskOutcome.UP_TO_DATE, GradleSample.outcome(again, ":generateGraphQL"));
        assertEquals(TaskOutcome.UP_TO_DATE, GradleSample.outcome(again, ":compileJava"));
    }

    private static GradleSample prepared(String scenario) {
        GradleSample sample = GradleSample.copyOf(SAMPLE, scenario).withArguments("--no-build-cache");
        Files.write(sample.file(SCHEMA), SyntheticSchema.schema());
        return sample;
    }

    /** The sample as a build without the plugin: no schema, no generation, only its own classes. */
    private static GradleSample control(String scenario) {
        GradleSample sample = GradleSample.copyOf(SAMPLE, scenario).withArguments("--no-build-cache");
        Files.replace(sample.file("build.gradle.kts"), "    id(\"io.micronaut.graphql.tools\")\n", "");
        Files.removeTagged(sample.file("build.gradle.kts"), "imports");
        Files.removeTagged(sample.file("build.gradle.kts"), "generation");
        return sample;
    }

    /** The object types and input types whose declaration names the edited type. */
    private static Set<String> referrers(String schema) {
        Set<String> types = new TreeSet<>();
        Matcher blocks = Pattern.compile("(?m)^(?:type|input) (\\w+) \\{\n((?:  .*\n)*)\\}").matcher(schema);
        Pattern reference = Pattern.compile("\\b" + EDITED_TYPE + "\\b");
        while (blocks.find()) {
            if (!blocks.group(1).equals(EDITED_TYPE) && reference.matcher(blocks.group(2)).find()) {
                types.add(blocks.group(1));
            }
        }
        return types;
    }

    /** Each file with its modification time and size: a task that rewrites a file changes one of the two. */
    private static Map<String, String> snapshot(Path root, Path base) {
        Map<String, String> files = new TreeMap<>();
        try (Stream<Path> walk = java.nio.file.Files.walk(root)) {
            for (Path file : (Iterable<Path>) walk.filter(java.nio.file.Files::isRegularFile)::iterator) {
                files.put(base.relativize(file).toString().replace('\\', '/'),
                        java.nio.file.Files.getLastModifiedTime(file).toMillis() + "/" + java.nio.file.Files.size(file));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return files;
    }

    /** Each file with the digest of its content: the task recreates its output directory, so only the content tells a changed file. */
    private static Map<String, String> contents(Path root, Path base) {
        Map<String, String> files = new TreeMap<>();
        try (Stream<Path> walk = java.nio.file.Files.walk(root)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (Path file : (Iterable<Path>) walk.filter(java.nio.file.Files::isRegularFile)::iterator) {
                files.put(base.relativize(file).toString().replace('\\', '/'), HexFormat.of().formatHex(digest.digest(java.nio.file.Files.readAllBytes(file))));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
        return files;
    }

    private static Set<String> rewritten(Map<String, String> before, Map<String, String> after) {
        Set<String> changed = new TreeSet<>();
        after.forEach((file, state) -> {
            if (!state.equals(before.get(file))) {
                changed.add(file);
            }
        });
        before.keySet().stream().filter(file -> !after.containsKey(file)).forEach(file -> changed.add(file + " (deleted)"));
        return changed;
    }
}

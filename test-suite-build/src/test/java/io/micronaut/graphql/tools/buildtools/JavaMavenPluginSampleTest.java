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

import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The Java sample compiles the enum, the records, the sealed interfaces and the name constants that the generator writes for its schema. */
class JavaMavenPluginSampleTest extends MavenPluginSampleContract {

    private static final String MODEL = "target/generated-sources/graphql-tools/java/example/api/model/";
    private static final String NAMES = "target/generated-sources/graphql-tools/java/example/api/names/";

    @Override
    String sample() {
        return "maven-plugin-java";
    }

    @Override
    void assertGeneratedSourcesCompiled(MavenSample sample, MavenSample.Result built) {
        assertTrue(java.nio.file.Files.isRegularFile(sample.file(MODEL + "Color.java")), built.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file(NAMES + "QueryNames.java")), built.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file("target/classes/example/api/model/Color.class")),
                "the generated enum was compiled with the project:\n" + built.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file("target/classes/example/api/names/QueryNames.class")), built.output());
    }

    @Test
    void recordsAndSealedInterfacesAreGeneratedAndCompiledWithTheProject() {
        MavenSample sample = MavenSample.copyOf(sample(), "records-interfaces");

        MavenSample.Result built = sample.run("compile");

        assertEquals(0, built.exitCode(), built.output());
        for (String type : new String[] {"Product", "Folder"}) {
            assertTrue(Files.read(sample.file(MODEL + type + ".java")).contains("public record " + type + "("), type + " is a record:\n" + built.output());
        }
        assertTrue(Files.read(sample.file(MODEL + "Product.java")).contains(") implements Node, SearchResult {"), built.output());
        assertTrue(Files.read(sample.file(MODEL + "Node.java")).contains("public sealed interface Node permits Product, Folder {"), built.output());
        assertTrue(Files.read(sample.file(MODEL + "SearchResult.java")).contains("public sealed interface SearchResult permits Product, Folder {"),
                built.output());
        for (String type : new String[] {"Product", "Folder", "Node", "SearchResult"}) {
            assertTrue(java.nio.file.Files.isRegularFile(sample.file("target/classes/example/api/model/" + type + ".class")),
                    type + " was compiled with the project:\n" + built.output());
        }
        assertTrue(java.nio.file.Files.isRegularFile(sample.file("target/classes/example/api/names/ProductNames.class")), built.output());
        // Main switches over the sealed interface without a default branch, so the compiler checked that the permitted types are exhaustive
        assertTrue(java.nio.file.Files.isRegularFile(sample.file("target/classes/example/Main.class")), built.output());
    }

    @Test
    void aTypeThatIsRemovedFromTheSchemaLeavesNoStaleRecord() {
        MavenSample sample = MavenSample.copyOf(sample(), "stale-record");
        Files.write(sample.file("src/main/resources/graphql/extra.graphqls"), "type Extra {\n  id: ID!\n}\n");

        MavenSample.Result added = sample.run("compile");
        assertEquals(0, added.exitCode(), added.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file(MODEL + "Extra.java")), added.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file(NAMES + "ExtraNames.java")), added.output());

        Files.deleteTree(sample.file("src/main/resources/graphql/extra.graphqls"));
        MavenSample.Result removed = sample.run("compile");
        assertEquals(0, removed.exitCode(), removed.output());
        assertFalse(java.nio.file.Files.exists(sample.file(MODEL + "Extra.java")), removed.output());
        assertFalse(java.nio.file.Files.exists(sample.file(NAMES + "ExtraNames.java")), removed.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file(MODEL + "Product.java")), removed.output());
    }

    @Test
    void aSchemaFileThatIsRemovedLeavesNoStaleSource() {
        MavenSample sample = MavenSample.copyOf(sample(), "stale-source");
        Path extra = sample.file("src/main/resources/graphql/extra.graphqls");
        Files.write(extra, "enum Extra {\n  ONE\n}\n");

        MavenSample.Result added = sample.run("compile");
        assertEquals(0, added.exitCode(), added.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file(MODEL + "Extra.java")), added.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file("target/classes/example/api/model/Extra.class")), added.output());

        Files.deleteTree(extra);
        MavenSample.Result removed = sample.run("compile");
        assertEquals(0, removed.exitCode(), removed.output());
        assertFalse(java.nio.file.Files.exists(sample.file(MODEL + "Extra.java")), "the stale source is deleted:\n" + removed.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file(MODEL + "Color.java")), removed.output());
    }

    @Test
    void aSecondCompileWithNoChangeSkipsTheGenerationAndTouchesNoFile() throws java.io.IOException {
        MavenSample sample = MavenSample.copyOf(sample(), "second-compile");
        MavenSample.Result first = sample.run("compile");
        assertEquals(0, first.exitCode(), first.output());
        Path output = sample.file("target/generated-sources/graphql-tools");
        Map<Path, FileTime> generated = fileTimes(output);
        assertTrue(generated.containsKey(Path.of("java/example/api/model/Product.java")));
        Path compiled = sample.file("target/classes/example/api/model/Product.class");
        java.nio.file.attribute.FileTime compiledAt = java.nio.file.Files.getLastModifiedTime(compiled);

        MavenSample.Result second = sample.run("compile");

        assertEquals(0, second.exitCode(), second.output());
        assertTrue(second.output().contains("up to date, skipped"), second.output());
        assertEquals(generated, fileTimes(output), "the generated files were not changed");
        assertEquals(compiledAt, java.nio.file.Files.getLastModifiedTime(compiled), "the compiler had nothing to recompile");
    }

    private static Map<Path, FileTime> fileTimes(Path root) throws java.io.IOException {
        Map<Path, FileTime> times = new TreeMap<>();
        try (var paths = java.nio.file.Files.walk(root)) {
            for (Path path : paths.filter(java.nio.file.Files::isRegularFile).toList()) {
                times.put(root.relativize(path), java.nio.file.Files.getLastModifiedTime(path));
            }
        }
        return times;
    }

    @Test
    void aSchemaEditRewritesOnlyTheAffectedFilesAndTheProjectStillCompiles() throws java.io.IOException {
        MavenSample sample = MavenSample.copyOf(sample(), "partial-rewrite");
        assertEquals(0, sample.run("compile").exitCode());
        Path color = sample.file(MODEL + "Color.java");
        Path product = sample.file(MODEL + "Product.java");
        Path folder = sample.file(MODEL + "Folder.java");
        java.nio.file.attribute.FileTime productAt = java.nio.file.Files.getLastModifiedTime(product);
        java.nio.file.attribute.FileTime folderAt = java.nio.file.Files.getLastModifiedTime(folder);
        assertFalse(Files.read(color).contains("BLUE"));

        Files.replace(sample.file("src/main/resources/graphql/schema.graphqls"), "  GREEN\n", "  GREEN\n  BLUE\n");
        MavenSample.Result changed = sample.run("compile");

        assertEquals(0, changed.exitCode(), changed.output());
        java.util.regex.Matcher counts = java.util.regex.Pattern.compile(": (\\d+) written, (\\d+) unchanged, (\\d+) deleted\\.")
                .matcher(changed.output());
        assertTrue(counts.find(), changed.output());
        assertEquals(1, Integer.parseInt(counts.group(1)), "only the enum was written:\n" + changed.output());
        assertTrue(Integer.parseInt(counts.group(2)) > 0, changed.output());
        assertEquals("0", counts.group(3), changed.output());
        assertTrue(Files.read(color).contains("BLUE"), "the enum has the new constant");
        assertEquals(productAt, java.nio.file.Files.getLastModifiedTime(product), "an unaffected record was not rewritten");
        assertEquals(folderAt, java.nio.file.Files.getLastModifiedTime(folder), "an unaffected record was not rewritten");
        assertTrue(new String(java.nio.file.Files.readAllBytes(sample.file("target/classes/example/api/model/Color.class")),
                java.nio.charset.StandardCharsets.ISO_8859_1).contains("BLUE"), "the compiled enum has the new constant");
    }
}

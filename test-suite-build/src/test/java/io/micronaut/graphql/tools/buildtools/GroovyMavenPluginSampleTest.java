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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The Groovy sample compiles the enum, the classes with properties, the sealed interfaces and the name constants that the generator writes as Groovy. */
class GroovyMavenPluginSampleTest extends MavenPluginSampleContract {

    private static final String GENERATED = "target/generated-sources/graphql-tools/groovy/example/api/";
    private static final String MODEL = GENERATED + "model/";
    private static final String NAMES = GENERATED + "names/";

    @Override
    String sample() {
        return "maven-plugin-groovy";
    }

    @Override
    void assertGeneratedSourcesCompiled(MavenSample sample, MavenSample.Result built) {
        assertTrue(java.nio.file.Files.isRegularFile(sample.file(MODEL + "Color.groovy")), built.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file(NAMES + "QueryNames.groovy")), built.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file("target/classes/example/api/model/Color.class")),
                "the generated enum was compiled with the project:\n" + built.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file("target/classes/example/api/names/QueryNames.class")), built.output());
    }

    /**
     * GMavenPlus compiles the {@code sources} it is configured with and does not read the compile source roots, so the generated
     * directory has to be a source of its configuration: the root that the goal adds is not enough. The documented snippet has it.
     */
    @Test
    void theGeneratedDirectoryMustBeASourceOfTheGMavenPlusConfiguration() {
        MavenSample sample = MavenSample.copyOf(sample(), "sources");
        Files.removeTagged(sample.file("pom.xml"), "groovy-sources");

        MavenSample.Result without = sample.run("compile");

        assertNotEquals(0, without.exitCode(), without.output());
        assertTrue(without.output().contains("package example.api.model does not exist")
                        || without.output().contains("unable to resolve class example.api.model."),
                without.output());
    }

    /** The classes of the project and the generated sources are Groovy classes that GMavenPlus compiled. */
    @Test
    void gMavenPlusCompilesTheGeneratedSourcesAndTheProject() throws java.io.IOException {
        MavenSample sample = MavenSample.copyOf(sample(), "groovy-compile");

        MavenSample.Result built = sample.run("compile");

        assertEquals(0, built.exitCode(), built.output());
        for (String type : new String[] {"example/Main", "example/api/model/Product", "example/api/model/Folder", "example/api/names/ProductNames"}) {
            byte[] bytes = java.nio.file.Files.readAllBytes(sample.file("target/classes/" + type + ".class"));
            assertTrue(new String(bytes, java.nio.charset.StandardCharsets.ISO_8859_1).contains("groovy/lang/GroovyObject"),
                    type + " is a Groovy class");
        }
        for (String type : new String[] {"Node", "SearchResult"}) {
            assertTrue(java.nio.file.Files.isRegularFile(sample.file("target/classes/example/api/model/" + type + ".class")),
                    type + " was compiled with the project:\n" + built.output());
        }
    }

    @Test
    void modelsAreClassesWithPropertiesAndInterfacesAreSealedAndCompileStatic() {
        MavenSample sample = MavenSample.copyOf(sample(), "classes-interfaces");

        MavenSample.Result built = sample.run("compile");

        assertEquals(0, built.exitCode(), built.output());
        String product = Files.read(sample.file(MODEL + "Product.groovy"));
        assertTrue(product.contains("@CompileStatic"), product);
        assertTrue(product.contains("@Canonical"), product);
        assertTrue(product.contains("public final class Product implements Node, SearchResult {"), product);
        assertTrue(product.contains("final String name;"), product);
        assertTrue(product.contains("final @Nullable String nickname;"), product);
        assertTrue(Files.read(sample.file(MODEL + "Node.groovy")).contains("public sealed interface Node permits Product, Folder {"), built.output());
        assertTrue(Files.read(sample.file(MODEL + "Node.groovy")).contains("String getId();"), built.output());
        assertTrue(Files.read(sample.file(MODEL + "SearchResult.groovy")).contains("public sealed interface SearchResult permits Product, Folder {"),
                built.output());
        assertFalse(java.nio.file.Files.exists(sample.file("target/generated-sources/graphql-tools/java")), "no Java source is generated");
    }

    @Test
    void aTypeThatIsRemovedFromTheSchemaLeavesNoStaleSourceOrClass() {
        MavenSample sample = MavenSample.copyOf(sample(), "stale-type");
        Files.write(sample.file("src/main/resources/graphql/extra.graphqls"), "type Extra {\n  id: ID!\n}\n");

        MavenSample.Result added = sample.run("compile");
        assertEquals(0, added.exitCode(), added.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file(MODEL + "Extra.groovy")), added.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file("target/classes/example/api/model/Extra.class")), added.output());

        Files.deleteTree(sample.file("src/main/resources/graphql/extra.graphqls"));
        MavenSample.Result removed = sample.run("compile");
        assertEquals(0, removed.exitCode(), removed.output());
        assertFalse(java.nio.file.Files.exists(sample.file(MODEL + "Extra.groovy")), removed.output());
        assertFalse(java.nio.file.Files.exists(sample.file(NAMES + "ExtraNames.groovy")), removed.output());
        assertTrue(java.nio.file.Files.isRegularFile(sample.file(MODEL + "Product.groovy")), removed.output());
    }
}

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
package example.library;

import io.micronaut.context.ApplicationContext;
import io.micronaut.graphql.tools.manifest.BindingManifest;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// The startup binding manifest of the generated contracts and models is the
// golden file. -Pmanifest.update rewrites it.
class GeneratedManifestTest {

    private static final String GOLDEN = "manifest/binding-manifest.txt";

    @Test
    void theStartupManifestOfTheGeneratedBindingMatchesTheGoldenFile() throws IOException {
        List<String> lines;
        try (ApplicationContext context = ApplicationContext.run()) {
            lines = context.getBean(BindingManifest.class).getLines();
        }
        assertFalse(lines.stream().anyMatch(line -> line.startsWith("!")), "a finding in the manifest: " + lines);
        String actual = String.join("\n", lines) + "\n";
        String update = System.getProperty("manifest.update");
        if (update != null) {
            Files.writeString(Path.of(update).resolve("binding-manifest.txt"), actual);
            return;
        }
        try (InputStream in = GeneratedManifestTest.class.getClassLoader().getResourceAsStream(GOLDEN)) {
            assertTrue(in != null, "missing " + GOLDEN);
            assertEquals(new String(in.readAllBytes(), StandardCharsets.UTF_8), actual);
        }
    }
}

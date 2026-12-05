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
package example.client;

import io.micronaut.context.ApplicationContext;
import io.micronaut.graphql.tools.client.internal.GeneratorVersionGuard;
import io.micronaut.graphql.tools.client.internal.GeneratorVersionGuard.Compatibility;
import io.micronaut.graphql.tools.client.internal.GeneratorVersionGuard.Finding;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@MicronautTest
class GeneratorVersionTest {

    private static final String KEY = "micronaut.graphql.tools.client.version-check";

    @Inject
    GeneratorVersionGuard guard;

    @Test
    void theStampOfAnotherMinorVersionIsFoundAtStartup() {
        List<Finding> findings = guard.getFindings();

        assertEquals(1, findings.size());
        assertEquals("0.1.0", findings.get(0).generator());
        assertNotNull(findings.get(0).runtime());
        assertEquals(Compatibility.LINE_DIFFERENT, findings.get(0).compatibility());
    }

    // tag::fail[]
    @Test
    void theFailModeStopsTheStartupAndNamesBothVersions() {
        Exception failure = assertThrows(Exception.class, () -> ApplicationContext.run(Map.of(KEY, "FAIL")));

        assertTrue(failure.getMessage().contains("0.1.0"), failure.getMessage());
        assertTrue(failure.getMessage().contains(KEY), failure.getMessage());
    }
    // end::fail[]

    @Test
    void theApplicationContextClassLoaderSuppliesGeneratorStamps(@TempDir Path tempDir) throws IOException {
        Path stamp = tempDir.resolve(GeneratorVersionGuard.STAMP);
        Path runtime = tempDir.resolve(GeneratorVersionGuard.RUNTIME);
        Files.createDirectories(stamp.getParent());
        Files.writeString(stamp, "version=context-only\n");
        Files.writeString(runtime, "version=context-only\n");
        URL stampUrl = stamp.toUri().toURL();
        URL runtimeUrl = runtime.toUri().toURL();
        ClassLoader child = new ClassLoader(GeneratorVersionGuard.class.getClassLoader()) {
            @Override
            public URL getResource(String name) {
                return GeneratorVersionGuard.RUNTIME.equals(name) ? runtimeUrl : super.getResource(name);
            }

            @Override
            public Enumeration<URL> getResources(String name) throws IOException {
                return GeneratorVersionGuard.STAMP.equals(name)
                        ? Collections.enumeration(List.of(stampUrl))
                        : super.getResources(name);
            }
        };

        try (ApplicationContext context = ApplicationContext.builder()
                .classLoader(child)
                .properties(Map.of(KEY, "WARN"))
                .start()) {
            Finding finding = context.getBean(GeneratorVersionGuard.class).getFindings().stream()
                    .filter(candidate -> candidate.generator().equals("context-only"))
                    .findFirst().orElseThrow();
            assertNotEquals("context-only", finding.runtime());
            assertEquals(Compatibility.LINE_DIFFERENT, finding.compatibility());
        }
    }

    @Test
    void theOffModeDoesNotReadTheStamp() {
        try (ApplicationContext context = ApplicationContext.run(Map.of(KEY, "OFF"))) {
            assertTrue(context.getBean(GeneratorVersionGuard.class).getFindings().isEmpty());
        }
    }
}

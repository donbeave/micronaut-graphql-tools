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
package example.client

import io.micronaut.context.ApplicationContext
import io.micronaut.graphql.tools.client.internal.GeneratorVersionGuard
import io.micronaut.graphql.tools.client.internal.GeneratorVersionGuard.Compatibility
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.net.URL
import java.nio.file.Files
import java.nio.file.Path
import java.util.Collections
import java.util.Enumeration

@MicronautTest
class GeneratorVersionTest {

    @Inject
    lateinit var guard: GeneratorVersionGuard

    @Test
    fun theStampOfAnotherMinorVersionIsFoundAtStartup() {
        val findings = guard.findings

        assertEquals(1, findings.size)
        assertEquals("0.1.0", findings[0].generator())
        assertNotNull(findings[0].runtime())
        assertEquals(Compatibility.LINE_DIFFERENT, findings[0].compatibility())
    }

    // tag::fail[]
    @Test
    fun theFailModeStopsTheStartupAndNamesBothVersions() {
        val failure = assertThrows(Exception::class.java) { ApplicationContext.run(mapOf(KEY to "FAIL")) }

        assertTrue(failure.message!!.contains("0.1.0"), failure.message)
        assertTrue(failure.message!!.contains(KEY), failure.message)
    }
    // end::fail[]

    @Test
    fun theApplicationContextClassLoaderSuppliesGeneratorStamps(@TempDir tempDir: Path) {
        val stamp = tempDir.resolve(GeneratorVersionGuard.STAMP)
        val runtime = tempDir.resolve(GeneratorVersionGuard.RUNTIME)
        Files.createDirectories(stamp.parent)
        Files.writeString(stamp, "version=context-only\n")
        Files.writeString(runtime, "version=context-only\n")
        val stampUrl = stamp.toUri().toURL()
        val runtimeUrl = runtime.toUri().toURL()
        val child = object : ClassLoader(GeneratorVersionGuard::class.java.classLoader) {
            override fun getResource(name: String): URL? =
                if (name == GeneratorVersionGuard.RUNTIME) runtimeUrl else super.getResource(name)

            override fun getResources(name: String): Enumeration<URL> =
                if (name == GeneratorVersionGuard.STAMP) Collections.enumeration(listOf(stampUrl)) else super.getResources(name)
        }

        ApplicationContext.builder().classLoader(child).properties(mapOf(KEY to "WARN")).start().use { context ->
            val finding = context.getBean(GeneratorVersionGuard::class.java).findings.first { it.generator() == "context-only" }
            assertNotEquals("context-only", finding.runtime())
            assertEquals(Compatibility.LINE_DIFFERENT, finding.compatibility())
        }
    }

    @Test
    fun theOffModeDoesNotReadTheStamp() {
        ApplicationContext.run(mapOf(KEY to "OFF")).use { context ->
            assertTrue(context.getBean(GeneratorVersionGuard::class.java).findings.isEmpty())
        }
    }

    companion object {
        private const val KEY = "micronaut.graphql.tools.client.version-check"
    }
}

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
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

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
    fun theOffModeDoesNotReadTheStamp() {
        ApplicationContext.run(mapOf(KEY to "OFF")).use { context ->
            assertTrue(context.getBean(GeneratorVersionGuard::class.java).findings.isEmpty())
        }
    }

    companion object {
        private const val KEY = "micronaut.graphql.tools.client.version-check"
    }
}

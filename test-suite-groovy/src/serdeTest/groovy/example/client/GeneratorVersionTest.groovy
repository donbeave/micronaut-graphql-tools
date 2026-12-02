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
import io.micronaut.test.extensions.spock.annotation.MicronautTest
import jakarta.inject.Inject
import spock.lang.Specification
import spock.lang.TempDir

import java.net.URL
import java.nio.file.Files
import java.nio.file.Path
import java.util.Collections
import java.util.Enumeration

@MicronautTest
class GeneratorVersionTest extends Specification {

    static final String KEY = 'micronaut.graphql.tools.client.version-check'

    @TempDir
    Path tempDir

    @Inject
    GeneratorVersionGuard guard

    def 'the stamp of another minor version is found at startup'() {
        expect:
        guard.findings.size() == 1
        guard.findings[0].generator() == '0.1.0'
        guard.findings[0].runtime() != null
        guard.findings[0].compatibility() == Compatibility.LINE_DIFFERENT
    }

    // tag::fail[]
    def 'the fail mode stops the startup and names both versions'() {
        when:
        ApplicationContext.run([(KEY): 'FAIL'] as Map<String, Object>)

        then:
        def failure = thrown(Exception)
        failure.message.contains('0.1.0')
        failure.message.contains(KEY)
    }
    // end::fail[]

    def 'the application context class loader supplies generator stamps'() {
        given:
        Path stamp = tempDir.resolve(GeneratorVersionGuard.STAMP)
        Path runtime = tempDir.resolve(GeneratorVersionGuard.RUNTIME)
        Files.createDirectories(stamp.parent)
        Files.writeString(stamp, 'version=context-only\n')
        Files.writeString(runtime, 'version=context-only\n')
        URL stampUrl = stamp.toUri().toURL()
        URL runtimeUrl = runtime.toUri().toURL()
        def child = new ClassLoader(GeneratorVersionGuard.class.classLoader) {
            @Override
            URL getResource(String name) {
                name == GeneratorVersionGuard.RUNTIME ? runtimeUrl : super.getResource(name)
            }

            @Override
            Enumeration<URL> getResources(String name) {
                name == GeneratorVersionGuard.STAMP ? Collections.enumeration([stampUrl]) : super.getResources(name)
            }
        }

        expect:
        ApplicationContext.builder().classLoader(child).properties([(KEY): 'WARN'] as Map<String, Object>).start().withCloseable { context ->
            def finding = context.getBean(GeneratorVersionGuard).findings.find { it.generator() == 'context-only' }
            finding.runtime() != 'context-only' && finding.compatibility() == Compatibility.LINE_DIFFERENT
        }
    }

    def 'the off mode does not read the stamp'() {
        expect:
        ApplicationContext.run([(KEY): 'OFF'] as Map<String, Object>).withCloseable {
            it.getBean(GeneratorVersionGuard).findings.empty
        }
    }
}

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
package example.library

import io.micronaut.context.ApplicationContext
import io.micronaut.graphql.tools.manifest.BindingManifest
import spock.lang.Specification

import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path

// The startup binding manifest of the generated contracts and models is the golden file. -Pmanifest.update rewrites it.
class GeneratedManifestSpec extends Specification {

    private static final String GOLDEN = 'manifest/binding-manifest.txt'

    def 'the startup manifest of the generated binding matches the golden file'() {
        given:
        List<String> lines
        ApplicationContext.run().withCloseable { context ->
            lines = context.getBean(BindingManifest).lines
        }

        expect:
        lines.findAll { it.startsWith('!') }.isEmpty()

        when:
        String actual = lines.join('\n') + '\n'
        String update = System.getProperty('manifest.update')
        if (update != null) {
            Files.writeString(Path.of(update).resolve('binding-manifest.txt'), actual)
        }

        then:
        update != null || new String(GeneratedManifestSpec.classLoader.getResourceAsStream(GOLDEN).readAllBytes(), StandardCharsets.UTF_8) == actual
    }
}

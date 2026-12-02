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
package io.micronaut.graphql.tools.corpus

import spock.lang.Specification
import spock.lang.TempDir

import java.nio.file.Files
import java.nio.file.Path

class CorpusExecutionFormatSpec extends Specification {

    @TempDir
    Path dir

    void "an execution query and startup message assertion are valid optional case inputs"() {
        given:
        write('corpus-divergences.txt', 'max-entries: 0\n')
        write('corpus-soundness-exceptions.txt', 'max-entries: 0\n')
        write('corpus-language-differences.txt', 'max-entries: 0\n')
        write('rename/case.properties', 'description=rename\nmessage-contains=Expected failure detail\n')
        write('rename/schema.graphqls', 'type Query { value: String }\n')
        write('rename/java/example/Resolver.java', 'package example; class Resolver { }\n')
        write('rename/execution.graphql', '{ value }\n')
        write('rename/expected/runtime.txt', 'ok\n')
        write('rename/expected/execution.json', '{"data":{"value":"ready"}}\n')

        expect:
        new Corpus(dir).problems == []
    }

    private void write(String relative, String text) {
        Path file = dir.resolve(relative)
        Files.createDirectories(file.parent)
        Files.writeString(file, text)
    }
}

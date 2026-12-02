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

    void "layout validation accepts execution and startup message inputs on separate cases"() {
        given:
        write('corpus-divergences.txt', 'max-entries: 0\n')
        write('corpus-soundness-exceptions.txt', 'max-entries: 0\n')
        write('corpus-language-differences.txt', 'max-entries: 0\n')
        write('execution/case.properties', 'description=execution query\n')
        write('execution/schema.graphqls', 'type Query { value: String }\n')
        write('execution/java/example/Resolver.java', 'package example; class Resolver { }\n')
        write('execution/execution.graphql', '{ value }\n')
        write('execution/expected/runtime.txt', 'ok\n')
        write('execution/expected/execution.json', '{"data":{"value":"ready"}}\n')
        write('message/case.properties', 'description=startup message\nmessage-contains=GraphQL coordinate: Query.value (schema.graphqls, line 2, column 3)\n')
        write('message/schema.graphqls', 'type Query {\n  value: String\n}\n')
        write('message/java/example/Resolver.java', 'package example; class Resolver { }\n')
        write('message/expected/runtime.txt', 'field-not-bound Query.value schema.graphqls:2:3\n')

        when:
        Corpus corpus = new Corpus(dir)

        then:
        corpus.problems == []
        corpus.byName('execution').messageContains == null
        corpus.byName('message').executionQuery == null
    }

    private void write(String relative, String text) {
        Path file = dir.resolve(relative)
        Files.createDirectories(file.parent)
        Files.writeString(file, text)
    }
}

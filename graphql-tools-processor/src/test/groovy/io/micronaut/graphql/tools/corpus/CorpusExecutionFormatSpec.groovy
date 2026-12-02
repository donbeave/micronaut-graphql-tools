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
import java.nio.file.attribute.PosixFilePermission
import java.nio.file.attribute.PosixFilePermissions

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

    void "message fragments preserve configured leading and trailing spaces"() {
        given:
        write('corpus-divergences.txt', 'max-entries: 0\n')
        write('corpus-soundness-exceptions.txt', 'max-entries: 0\n')
        write('corpus-language-differences.txt', 'max-entries: 0\n')
        write('message/case.properties', 'description=startup message\nmessage-contains=\\ Query.value\\ \\n\\u2003\n')
        write('message/schema.graphqls', 'type Query {\n  value: String\n}\n')
        write('message/java/example/Resolver.java', 'package example; class Resolver { }\n')
        write('message/expected/runtime.txt', 'field-not-bound Query.value schema.graphqls:2:3\n')
        Corpus corpus = new Corpus(dir)
        CorpusCase corpusCase = corpus.byName('message')
        Verdict recorded = corpusCase.expectedVerdict(Language.JAVA, 'runtime.txt')
        CorpusRunner runner = new CorpusRunner(corpus, [new JavaCaseCompiler()])
        Verdict withoutSpaces = Verdict.failed(recorded.findings, 'GraphQL coordinate:Query.value(schema.graphqls, line 2, column 3)')
        Verdict withSpaces = Verdict.failed(recorded.findings, 'GraphQL coordinate: Query.value (schema.graphqls, line 2, column 3)')

        when:
        List<String> missing = runner.compare(corpusCase, Language.JAVA, withoutSpaces, Verdict.unavailable())
        List<String> matched = runner.compare(corpusCase, Language.JAVA, withSpaces, Verdict.unavailable())

        then:
        corpus.problems == []
        corpusCase.messageContains == [' Query.value ']
        missing.any { it.contains('startup message does not contain required text') }
        matched == []
    }

    void "invalid UTF-8 execution query is recorded without aborting discovery of a selected valid case"() {
        given:
        String originalOnly = System.getProperty('corpus.only')
        write('corpus-divergences.txt', 'max-entries: 0\n')
        write('corpus-soundness-exceptions.txt', 'max-entries: 0\n')
        write('corpus-language-differences.txt', 'max-entries: 0\n')
        write('execution/case.properties', 'description=execution query\n')
        write('execution/schema.graphqls', 'type Query { value: String }\n')
        write('execution/java/example/Resolver.java', 'package example; class Resolver { }\n')
        write('execution/execution.graphql', '{ value }\n')
        write('execution/expected/runtime.txt', 'ok\n')
        write('execution/expected/execution.json', '{"data":{"value":"ready"}}\n')
        write('invalid/case.properties', 'description=invalid execution query\n')
        write('invalid/schema.graphqls', 'type Query { value: String }\n')
        write('invalid/java/example/Resolver.java', 'package example; class Resolver { }\n')
        write('invalid/expected/runtime.txt', 'ok\n')
        write('invalid/expected/execution.json', '{"data":{"value":"ready"}}\n')
        writeBytes('invalid/execution.graphql', [(byte) 0xC3, (byte) 0x28] as byte[])

        Corpus corpus = new Corpus(dir)
        System.setProperty('corpus.only', 'execution')
        CorpusRunner runner = new CorpusRunner(corpus, [new JavaCaseCompiler()])
        List<List<Object>> validUnits
        List<List<Object>> invalidUnits
        AssertionError invalidFailure = null

        when:
        validUnits = runner.units()
        System.setProperty('corpus.only', 'invalid')
        invalidUnits = runner.units()
        try {
            runner.run(corpus.byName('invalid'), Language.JAVA)
        } catch (AssertionError e) {
            invalidFailure = e
        }

        then:
        corpus.problems == []
        corpus.cases*.name == ['execution', 'invalid']
        corpus.byName('invalid').executionQueryPresent
        corpus.byName('invalid').executionQuery == null
        corpus.byName('invalid').executionQueryProblem == 'execution.graphql: is not valid UTF-8'
        corpus.byName('execution').executionQueryPresent
        corpus.byName('execution').executionQueryProblem == null
        validUnits.collect { ((CorpusCase) it[0]).name } == ['execution']
        invalidUnits.collect { ((CorpusCase) it[0]).name } == ['invalid']
        invalidFailure != null
        invalidFailure.message.contains('invalid')
        invalidFailure.message.contains('execution.graphql: is not valid UTF-8')

        cleanup:
        if (originalOnly == null) {
            System.clearProperty('corpus.only')
        } else {
            System.setProperty('corpus.only', originalOnly)
        }
    }

    void "unreadable execution query is recorded without aborting discovery"() {
        given:
        write('corpus-divergences.txt', 'max-entries: 0\n')
        write('corpus-soundness-exceptions.txt', 'max-entries: 0\n')
        write('corpus-language-differences.txt', 'max-entries: 0\n')
        write('case/case.properties', 'description=unreadable execution query\n')
        write('case/schema.graphqls', 'type Query { value: String }\n')
        write('case/java/example/Resolver.java', 'package example; class Resolver { }\n')
        write('case/execution.graphql', '{ value }\n')
        write('case/expected/runtime.txt', 'ok\n')
        write('case/expected/execution.json', '{"data":{"value":"ready"}}\n')
        Path queryFile = dir.resolve('case/execution.graphql')
        boolean canDenyRead = Files.getFileStore(queryFile).supportsFileAttributeView('posix')
        boolean permissionsChanged = false
        Set<PosixFilePermission> originalPermissions = null
        if (canDenyRead) {
            originalPermissions = Files.getPosixFilePermissions(queryFile)
            Files.setPosixFilePermissions(queryFile, PosixFilePermissions.fromString('---------'))
            permissionsChanged = true
            canDenyRead = !Files.isReadable(queryFile)
            if (!canDenyRead) {
                Files.setPosixFilePermissions(queryFile, originalPermissions)
                permissionsChanged = false
            }
        }

        when:
        Corpus corpus = new Corpus(dir)

        then:
        corpus.problems == []
        corpus.byName('case').executionQueryPresent
        if (canDenyRead) {
            assert corpus.byName('case').executionQuery == null
            assert corpus.byName('case').executionQueryProblem == 'execution.graphql: could not be read'
        } else {
            assert corpus.byName('case').executionQuery == '{ value }\n'
            assert corpus.byName('case').executionQueryProblem == null
        }

        cleanup:
        if (permissionsChanged) {
            Files.setPosixFilePermissions(queryFile, originalPermissions)
        }
    }

    private void write(String relative, String text) {
        Path file = dir.resolve(relative)
        Files.createDirectories(file.parent)
        Files.writeString(file, text)
    }

    private void writeBytes(String relative, byte[] bytes) {
        Path file = dir.resolve(relative)
        Files.createDirectories(file.parent)
        Files.write(file, bytes)
    }
}

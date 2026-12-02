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
package io.micronaut.graphql.tools.codegen

import spock.lang.Specification
import spock.lang.TempDir

import java.nio.file.Files
import java.nio.file.Path

class ClientFragmentMappedFieldsSpec extends Specification {

    static final String SCHEMA = '''
        interface Node { id: ID! }
        type Book implements Node { id: ID! }
        type Query { book: Book! }
    '''

    static final String OPERATION = '''
        query GetBook { book { id ...NodeFields } }
        fragment NodeFields on Node { id }
    '''

    @TempDir Path dir

    def "a fragment mapping that differs from the concrete field keeps the concrete field and skips the interface"() {
        when:
        def result = generate(['Node.id': 'java.util.UUID', 'Book.id': 'java.lang.String'])
        def book = result.files().find { it.path() == 'com/example/model/GetBookBook.java' }.content()
        def compiled = ClientCompilation.plain(dir.resolve('mismatch-compiled'), result.files())

        then:
        result.diagnostics()*.code() == [Diagnostic.FRAGMENT_INTERFACE_SKIPPED]
        !book.contains('implements NodeFields')
        book.contains('String id')
        compiled.success
        compiled.errors.empty
    }

    def "a concrete field mapping survives when it differs from the fragment mapping"() {
        when:
        def result = generate(['Node.id': 'java.lang.String', 'Book.id': 'java.util.UUID'])
        def book = result.files().find { it.path() == 'com/example/model/GetBookBook.java' }.content()
        def compiled = ClientCompilation.plain(dir.resolve('reverse-mismatch-compiled'), result.files())

        then:
        result.diagnostics()*.code() == [Diagnostic.FRAGMENT_INTERFACE_SKIPPED]
        !book.contains('implements NodeFields')
        book.contains('UUID id')
        compiled.success
        compiled.errors.empty
    }

    def "a fragment mapping that matches the concrete field is implemented"() {
        when:
        def result = generate(['Node.id': 'java.util.UUID', 'Book.id': 'java.util.UUID'])
        def book = result.files().find { it.path() == 'com/example/model/GetBookBook.java' }.content()
        def compiled = ClientCompilation.plain(dir.resolve('matching-compiled'), result.files())

        then:
        result.diagnostics().empty
        book.contains('implements NodeFields')
        book.contains('UUID id')
        compiled.success
        compiled.errors.empty
    }

    def "an abstract result keeps the sealed interface mapping when a concrete field mapping differs"() {
        when:
        def result = generate('''
            interface Node { id: ID! }
            type Book implements Node { id: ID!, title: String! }
            type Query { node: Node! }
        ''', 'query GetNode { node { ...NodeFields ... on Book { title } } }\nfragment NodeFields on Node { id }',
                ['Node.id': 'java.util.UUID', 'Book.id': 'java.lang.String'])
        def book = result.files().find { it.path() == 'com/example/model/GetNodeNodeBook.java' }.content()
        def compiled = ClientCompilation.plain(dir.resolve('abstract-compiled'), result.files())

        then:
        result.diagnostics().empty
        book.contains('implements GetNodeNode, NodeFields')
        book.contains('UUID id')
        compiled.success
        compiled.errors.empty
    }

    private GenerationResult generate(Map<String, String> mappings) {
        generate(SCHEMA, OPERATION, mappings)
    }

    private GenerationResult generate(String schemaText, String operationText, Map<String, String> mappings) {
        Path schema = Files.writeString(dir.resolve('schema.graphqls'), schemaText)
        Path operation = Files.writeString(dir.resolve('book.graphql'), operationText)
        GraphQLCodeGenerator.builder().withSchemaFiles(schema).withOperationFiles(operation)
                .withOutputDirectory(dir.resolve('out'))
                .withOptions(Options.builder().mode(Mode.CLIENT).packageName('com.example').typeMappings(mappings).build())
                .build().generate()
    }
}

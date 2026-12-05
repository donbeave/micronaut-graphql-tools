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

import io.micronaut.graphql.tools.codegen.golden.GoldenFiles
import spock.lang.Specification
import spock.lang.TempDir

import java.nio.file.Path
import java.nio.file.Paths

class DefaultFragmentNamesSpec extends Specification {

    static final Path FIXTURE = Paths.get(DefaultFragmentNamesSpec.getResource('/schema/default-fragment-names').toURI())

    @TempDir Path directory

    def "a DEFAULT client compiles when a fragment selection shares a name with a fragment: #variant"() {
        when:
        def result = generate(documents(variant))

        then:
        result.diagnostics().empty
        new GoldenFiles().assertMatches("client-default-fragment-names-$variant", result.files())
        def compilation = ClientCompilation.plain(directory, result.files())
        compilation.success
        compilation.errors.empty

        where:
        variant << ['reproducer', 'response-key']
    }

    def "the DEFAULT fragment model names stay the same in reverse document file order"() {
        given:
        def documents = documents('reproducer')
        assert documents.size() == 2

        when:
        def forward = generate(documents)
        def reverse = generate(documents.reverse())

        then:
        forward.diagnostics().empty
        reverse.diagnostics().empty
        forward.files() == reverse.files()
        forward.files()*.path().containsAll([
                'com/example/model/BookDetails.java',
                'com/example/model/BookDetails1.java',
                'com/example/model/BookDetails2.java'
        ])
    }

    def "a generated client interface reserves the next fragment model suffix"() {
        given:
        def packageName = 'com.example'
        def options = Options.builder().mode(Mode.CLIENT).packageName(packageName).modelPackage(packageName)
                .generateInterface(true).clientInterface('BookBookDetails1').build()

        when:
        def result = generate(documents('response-key'), options)
        def interfaceFile = result.files().find { it.path() == 'com/example/BookBookDetails1.java' }
        def modelFile = result.files().find { it.path() == 'com/example/BookBookDetails2.java' }
        def rootModelFile = result.files().find { it.path() == 'com/example/GetBookBook.java' }

        then:
        result.diagnostics().empty
        result.files().count { it.path() == 'com/example/BookBookDetails1.java' } == 1
        result.files().count { it.path() == 'com/example/BookBookDetails2.java' } == 1
        interfaceFile.content().contains('public interface BookBookDetails1')
        modelFile.content().contains('public record BookBookDetails2')
        rootModelFile.content().contains('BookBookDetails2 bookDetails')
        def compilation = ClientCompilation.plain(directory, result.files())
        compilation.success
        compilation.errors.empty
    }

    def "a fragment that shares the name of a generated schema type still reports both elements"() {
        when:
        def result = generate(documents('schema-type'))

        then:
        result.diagnostics()*.code() == [Diagnostic.NAME_COLLISION]
        result.diagnostics().first().message().contains("interface of the fragment 'Genre'")
        result.diagnostics().first().message().contains("enum type 'Genre'")
    }

    def "ambiguous selection paths within one fragment still report a name collision"() {
        when:
        def result = generate(documents('ambiguous-path'))

        then:
        result.diagnostics()*.code() == [Diagnostic.NAME_COLLISION]
        result.diagnostics().first().message().contains('com.example.model.BookDetailsAuthor')
    }

    private static List<Path> documents(String variant) {
        FIXTURE.resolve(variant).toFile().listFiles()*.toPath().sort()
    }

    private static GenerationResult generate(List<Path> documents) {
        def options = Options.builder().mode(Mode.CLIENT).packageName('com.example').build()
        generate(documents, options)
    }

    private static GenerationResult generate(List<Path> documents, Options options) {
        GraphQLCodeGenerator.builder().withOutputDirectory(Paths.get('build/unused')).withOptions(options)
                .withSchemaFiles(FIXTURE.resolve('schema.graphqls')).withOperationFiles(documents)
                .build().generate()
    }
}

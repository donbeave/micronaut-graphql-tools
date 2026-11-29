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
import io.micronaut.graphql.tools.codegen.golden.JavaInMemoryCompiler
import spock.lang.Specification
import spock.lang.TempDir
import spock.lang.Unroll

import java.nio.file.Files
import java.nio.file.Path

class DirectiveAnnotationsSpec extends Specification {

    @TempDir Path dir

    static final String SCHEMA = '''directive @auth(role: String!, level: Int) on FIELD_DEFINITION | OBJECT | INPUT_FIELD_DEFINITION
directive @audited on FIELD_DEFINITION | ENUM

enum Color @audited { RED }

input BookInput {
  title: String! @auth(role: "A")
}

type Book @auth(role: "say \\"hi\\"") {
  id: ID!
  title: String! @auth(role: "READER", level: 3)
}

type Query {
  book(id: ID!): Book @auth(role: "ADMIN", level: 2)
  color: Color
}
'''

    static final String SECURED = 'com.example.Secured("{{role}}")'

    @Unroll
    def "#name matches the golden snapshot and compiles with the annotations on the classpath"() {
        given:
        def files = generate(options)

        expect:
        new GoldenFiles().assertMatches('annotation-options-' + name, files.findAll { it.path().contains('/model/') || it.path().contains('/resolver/') })
        new JavaInMemoryCompiler().assertCompiles(files + stubs())

        where:
        name       | options
        'directive' | base().directiveAnnotations([auth: SECURED, audited: 'com.example.Audited']).build()
        'contract' | base().contractAnnotations(['com.example.Audited', '@com.example.Limit(max = 10, names = {"a", "b"})']).build()
        'model'    | base().modelAnnotations(['com.example.Audited']).build()
    }

    def "an unknown placeholder fails with a diagnostic that names the option and the schema location"() {
        when:
        def result = run(base().directiveAnnotations([auth: 'com.example.Secured("{{missing}}")']).build())

        then:
        result.files().empty
        def error = result.diagnostics().find { it.code() == Diagnostic.UNKNOWN_ANNOTATION_PLACEHOLDER }
        error.optionName() == 'directiveAnnotations.auth'
        error.message().contains('{{missing}}')
        error.origin().path() == 'schema.graphqls'
    }

    def "a placeholder of an argument that one use omits fails at that use"() {
        when:
        def result = run(base().directiveAnnotations([auth: 'com.example.Secured({{level}})']).build())

        then:
        result.diagnostics().findAll { it.code() == Diagnostic.UNKNOWN_ANNOTATION_PLACEHOLDER }.size() == 2
    }

    def "a directive that no element applies is a warning"() {
        when:
        def result = run(base().directiveAnnotations([unused: 'com.example.Audited']).build())

        then:
        result.diagnostics().find { it.code() == Diagnostic.UNUSED_DIRECTIVE_ANNOTATION }.optionName() == 'directiveAnnotations.unused'
        !result.files().empty
    }

    @Unroll
    def "the annotation '#text' is rejected syntactically"() {
        when:
        def diagnostics = base().modelAnnotations([text]).build().validate()

        then:
        diagnostics.size() == 1
        diagnostics[0].code() == Diagnostic.INVALID_OPTION_VALUE
        diagnostics[0].optionName() == 'modelAnnotations.0'

        where:
        text << ['Audited', '1.Bad', 'com.example.A(', 'com.example.A(x = )', 'com.example.A("x)', 'com.example.A(x, )',
                 'com.example.A({{}})', 'com.example.A({{role}})', 'com.example.A(]', '']
    }

    def "the annotation options need mode SERVER"() {
        expect:
        Options.builder().packageName('com.example').mode(Mode.CLIENT).modelAnnotations(['com.example.A']).build().validate()*.code() ==
                [Diagnostic.INVALID_OPTION_COMBINATION]
    }

    def "a value is escaped inside a string literal and written as it is elsewhere"() {
        expect:
        AnnotationTemplate.parse('a.B("x-{{v}}", n = {{n}})').resolve([v: 'q"\\\n', n: '3']).members()*.value() == ['"x-q\\"\\\\\\n"', '3']
    }

    private static List<GeneratedFile> stubs() {
        ['Secured': 'String value();', 'Audited': '', 'Documented': 'String since();', 'Limit': 'int max(); String[] names();'].collect { name, body ->
            new GeneratedFile("com/example/${name}.java", "package com.example;\npublic @interface ${name} { ${body} }\n")
        }
    }

    private GenerationResult run(Options options) {
        GraphQLCodeGenerator.builder().withSchemaFiles(write('schema.graphqls', SCHEMA)).withOutputDirectory(dir.resolve('out'))
                .withOptions(options).build().generate()
    }

    private List<GeneratedFile> generate(Options options) {
        def result = run(options)
        assert result.diagnostics().findAll { it.severity() == Diagnostic.Severity.ERROR }.empty: result.diagnostics().toString()
        result.files()
    }

    private static Options.Builder base() {
        Options.builder().packageName('com.example')
    }

    private Path write(String name, String text) {
        Files.writeString(dir.resolve(name), text)
    }
}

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

import io.micronaut.graphql.tools.codegen.golden.JavaInMemoryCompiler
import spock.lang.Specification
import spock.lang.TempDir

import java.nio.file.Files
import java.nio.file.Path

class JavaLowercaseTypeNameSpec extends Specification {

    @TempDir Path dir

    def "a lowercase generated type name is valid in Java server output"() {
        when:
        def uppercase = generate('Book', 'Book.title')

        then:
        uppercase.find { it.path() == 'com/example/model/Book.java' } != null
        uppercase.find { it.path() == 'com/example/resolver/BookResolver.java' }.content()
                .contains('public interface BookResolver extends TypeResolver<Book>')
        new JavaInMemoryCompiler().assertCompiles(uppercase)

        when:
        def lowercase = generate('book', 'book.title')

        then:
        lowercase.find { it.path() == 'com/example/model/book.java' } != null
        lowercase.find { it.path() == 'com/example/resolver/bookResolver.java' }.content()
                .contains('public interface bookResolver extends TypeResolver<book>')
        new JavaInMemoryCompiler().assertCompiles(lowercase)
    }

    def "a nullable annotation with a lowercase simple name is emitted and compiles"() {
        given:
        def files = generateSchema('type Pet { nickname: String }\n', Options.builder().packageName('com.example')
                .nullableAnnotation('com.example.nullable').build())
        files += new GeneratedFile('com/example/nullable.java', 'package com.example; public @interface nullable {}\n')

        expect:
        files.find { it.path() == 'com/example/model/Pet.java' }.content().contains('@nullable String nickname')
        new JavaInMemoryCompiler().assertCompiles(files)
    }

    def "a mapped class with a lowercase simple name is emitted and compiles"() {
        given:
        def files = generateSchema('scalar Date\ntype Pet { born: Date }\n', Options.builder().packageName('com.example')
                .nullableAnnotation('').typeMappings([Date: 'com.example.nullable']).build())
        files += new GeneratedFile('com/example/nullable.java', 'package com.example; public final class nullable {}\n')

        expect:
        files.find { it.path() == 'com/example/model/Pet.java' }.content().contains('nullable born')
        new JavaInMemoryCompiler().assertCompiles(files)
    }

    private List<GeneratedFile> generate(String type, String resolverField) {
        String schema = "type Query { book: ${type}! }\ntype ${type} { title: String! }\n"
        def options = Options.builder().packageName('com.example').resolverFields([resolverField]).build()
        generateSchema(schema, options)
    }

    private List<GeneratedFile> generateSchema(String schema, Options options) {
        String name = Integer.toHexString(schema.hashCode())
        Path schemaFile = Files.writeString(dir.resolve('schema-' + name + '.graphqls'), schema)
        def result = GraphQLCodeGenerator.builder().withSchemaFiles(schemaFile).withOutputDirectory(dir.resolve('out-' + name))
                .withOptions(options).build().generate()
        assert result.diagnostics().findAll { it.severity() == Diagnostic.Severity.ERROR }.empty: result.diagnostics().toString()
        result.files()
    }
}

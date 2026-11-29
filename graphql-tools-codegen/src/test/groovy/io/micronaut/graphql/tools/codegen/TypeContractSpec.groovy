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

import io.micronaut.graphql.tools.codegen.golden.Determinism
import io.micronaut.graphql.tools.codegen.golden.GoldenFiles
import io.micronaut.graphql.tools.codegen.golden.JavaInMemoryCompiler
import spock.lang.Specification
import spock.lang.TempDir

import java.nio.file.Files
import java.nio.file.Path

class TypeContractSpec extends Specification {

    @TempDir Path dir

    static final String SCHEMA = '''directive @priced on FIELD_DEFINITION

"A book."
type Book {
  id: ID!
  title: String!
  author: Author
  reviews(first: Int = 10, after: String, minStars: Int! = 1): [Review!]!
  pages(source: Int!): Int!
  "The price tag."
  price: Float @priced
}

type Author {
  id: ID!
  name: String!
  books(first: Int): [Book!]!
}

type Review {
  stars: Int!
}

type Query {
  book(id: ID!): Book
}
'''

    static final String NODES = '''interface Node {
  id: ID!
  label(language: String): String
  rank: Int!
}

type Page implements Node {
  id: ID!
  label(language: String): String
  rank: Int!
  body: String
}

type Query {
  node(id: ID!): Node
}
'''

    def "the per-type contracts match the golden snapshot, compile, and keep the fields out of the record"() {
        given:
        def files = generate(SCHEMA, options())

        expect:
        new GoldenFiles().assertMatches('type-contracts-per-type-java', files)
        new JavaInMemoryCompiler().assertCompiles(files)
    }

    def "the per-field contracts match the golden snapshot and compile"() {
        given:
        def files = generate(SCHEMA, options().toBuilder().typeContracts(TypeContracts.PER_FIELD).build())

        expect:
        new GoldenFiles().assertMatches('type-contracts-per-field-java', files)
        new JavaInMemoryCompiler().assertCompiles(files)
    }

    def "one schema produces a contract method and no record component for the same field"() {
        given:
        def files = generate(SCHEMA, options().toBuilder().resolverFields(['Book.author', 'Author']).build())
        def book = files.find { it.path() == 'com/example/model/Book.java' }.content()
        def author = files.find { it.path() == 'com/example/model/Author.java' }.content()
        def bookContract = files.find { it.path() == 'com/example/resolver/BookResolver.java' }.content()
        def authorContract = files.find { it.path() == 'com/example/resolver/AuthorResolver.java' }.content()

        expect:
        !book.contains('author')
        !book.contains('reviews')
        book.contains('String title')
        bookContract.contains('author(Book source)')
        bookContract.contains('reviews(Book source')
        bookContract.contains('public interface BookResolver extends TypeResolver<Book>')
        !author.contains('name')
        !author.contains('books')
        authorContract.contains('name(Author source)')
        authorContract.contains('books(Author source')
    }

    def "NONE generates no type contract and the fields with arguments stay out of the record"() {
        given:
        def files = generate(SCHEMA, options().toBuilder().typeContracts(TypeContracts.NONE).build())

        expect:
        files.every { !it.path().endsWith('/BookResolver.java') && !it.path().endsWith('/AuthorResolver.java') }
        !files.find { it.path() == 'com/example/model/Book.java' }.content().contains('reviews')
        new JavaInMemoryCompiler().assertCompiles(files)
    }

    def "parameterizedFieldResolvers false leaves the fields with arguments to the application"() {
        given:
        def files = generate(SCHEMA, options().toBuilder().parameterizedFieldResolvers(false).build())

        expect:
        files.every { !it.path().endsWith('/BookResolver.java') && !it.path().endsWith('/AuthorResolver.java') }
    }

    def "an argument with a default value is nullable, a source parameter that clashes with an argument is renamed"() {
        given:
        def work = Files.createDirectories(dir.resolve('work'))
        def schemaDir = Files.createDirectories(dir.resolve('schema'))
        Files.writeString(schemaDir.resolve('schema.graphqls'), SCHEMA)
        def result = ClientCompilation.server(work, generate(SCHEMA, options()), [:], schemaDir)

        expect:
        result.success
        def loader = result.loader()
        def reviews = loader.loadClass('com.example.resolver.BookResolver').declaredMethods.find { it.name == 'reviews' }
        reviews.parameterTypes == [loader.loadClass('com.example.model.Book'), Integer, String, Integer] as Class[]
        reviews.parameters*.name == ['source', 'first', 'after', 'minStars']
        def pages = loader.loadClass('com.example.resolver.BookResolver').declaredMethods.find { it.name == 'pages' }
        pages.parameters*.name == ['_source', 'source']
        pages.parameterTypes[1] == int
    }

    def "a bean that implements a type contract binds with strict precedence, because the field is absent from the model"() {
        given:
        def work = Files.createDirectories(dir.resolve('work'))
        def schemaDir = Files.createDirectories(dir.resolve('schema'))
        Files.writeString(schemaDir.resolve('schema.graphqls'), SCHEMA)
        def bean = '''package com.example.service;

import com.example.model.*;
import com.example.resolver.*;
import jakarta.inject.Singleton;
import java.util.List;

@Singleton
public class Shelf implements BookResolver {

    @Override public List<Review> reviews(Book source, Integer first, String after, Integer minStars) { return List.of(); }
    @Override public int pages(Book _source, int source) { return 0; }
    public String describe() { return "helper"; }
}
'''
        def result = ClientCompilation.server(work, generate(SCHEMA, options()), ['com/example/service/Shelf.java': bean], schemaDir)

        expect:
        result.errors.empty
        result.success
    }

    def "an interface contract resolves a field once for every implementation"() {
        given:
        def files = generate(NODES, options().toBuilder().interfaceContracts(true).build())

        expect:
        new GoldenFiles().assertMatches('type-contracts-interface-java', files)
        new JavaInMemoryCompiler().assertCompiles(files)
        files.find { it.path() == 'com/example/resolver/NodeResolver.java' }.content().contains('TypeResolver<Node>')
        !files.any { it.path() == 'com/example/resolver/PageResolver.java' }
        !files.find { it.path() == 'com/example/model/Page.java' }.content().contains('label')
    }

    def "without interface contracts each implementation has its own contract"() {
        given:
        def files = generate(NODES, options())

        expect:
        files.any { it.path() == 'com/example/resolver/PageResolver.java' }
        !files.any { it.path() == 'com/example/resolver/NodeResolver.java' }
        new JavaInMemoryCompiler().assertCompiles(files)
    }

    def "a resolverFields entry that matches nothing is a warning, and a malformed entry is an error"() {
        given:
        def schema = write('schema.graphqls', SCHEMA)
        def result = GraphQLCodeGenerator.builder().withSchemaFiles(schema).withOutputDirectory(dir.resolve('out'))
                .withOptions(options().toBuilder().resolverFields(['Book.nothing', '@priced', 'Missing']).build()).build().generate()

        expect:
        result.diagnostics().findAll { it.code() == Diagnostic.UNUSED_RESOLVER_FIELD }*.optionName() == ['resolverFields.0', 'resolverFields.2']
        !result.files().find { it.path() == 'com/example/model/Book.java' }.content().contains('price')

        when:
        def bad = options().toBuilder().resolverFields(['Book.a.b']).build().validate()

        then:
        bad*.code() == [Diagnostic.INVALID_OPTION_VALUE]

        when:
        def combined = options().toBuilder().typeContracts(TypeContracts.NONE).resolverFields(['Book']).build().validate()

        then:
        combined*.code() == [Diagnostic.INVALID_OPTION_COMBINATION]
    }

    def "the output is identical for every order of the schema files"() {
        given:
        def files = [write('a.graphqls', SCHEMA), write('b.graphqls', 'extend type Book { more(id: ID!): String }\n')]

        expect:
        Determinism.assertDeterministic(files) { order -> GraphQLCodeGenerator.builder().withSchemaFiles(*order)
                .withOutputDirectory(dir.resolve('out')).withOptions(options()).build().generate().files() }
    }

    private static Options options() {
        Options.builder().packageName('com.example').build()
    }

    private List<GeneratedFile> generate(String schema, Options options) {
        def result = GraphQLCodeGenerator.builder().withSchemaFiles(write('schema.graphqls', schema))
                .withOutputDirectory(dir.resolve('out')).withOptions(options).build().generate()
        assert result.diagnostics().findAll { it.severity() == Diagnostic.Severity.ERROR }.empty: result.diagnostics().toString()
        result.files()
    }

    private Path write(String name, String text) {
        Files.writeString(dir.resolve(name), text)
    }
}

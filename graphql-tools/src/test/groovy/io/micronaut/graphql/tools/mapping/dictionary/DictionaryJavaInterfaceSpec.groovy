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
package io.micronaut.graphql.tools.mapping.dictionary

import io.micronaut.context.annotation.Bean
import io.micronaut.context.annotation.Factory
import io.micronaut.context.annotation.Requires
import io.micronaut.context.exceptions.BeanInstantiationException
import io.micronaut.graphql.tools.AbstractSpec
import io.micronaut.graphql.tools.customizer.GraphQLSchemaMappingDictionaryCustomizer
import io.micronaut.graphql.tools.annotation.GraphQLArgument
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType
import jakarta.inject.Singleton
import org.intellij.lang.annotations.Language
import io.micronaut.graphql.tools.exceptions.SchemaBindingException
import io.micronaut.graphql.tools.binding.BindingCode

class DictionaryJavaInterfaceSpec extends AbstractSpec {

    static final String ANNOTATED_IMPLEMENTATION = "DictionaryJavaInterfaceSpec.annotatedImplementation"
    static final String IMPLEMENTING_CLASS = "DictionaryJavaInterfaceSpec.implementingClass"
    static final String FIELD_IMPLEMENTATION = "DictionaryJavaInterfaceSpec.fieldImplementation"
    static final String SUBCLASS = "DictionaryJavaInterfaceSpec.subclass"

    @Language("GraphQL")
    static final String BOOK_OR_NOVEL_SCHEMA = """
schema {
  query: Query
}

type Query {
  search(book: Boolean!): SearchResult
}

union SearchResult = Book | Novel

type Book {
  title: String!
}

type Novel {
  title: String!
}
"""

    @Language("GraphQL")
    static final String BOOK_SCHEMA = """
schema {
  query: Query
}

type Query {
  book: Book
}

type Book {
  title: String!
}
"""

    @Language("GraphQL")
    static final String ESSAY_SCHEMA = """
schema {
  query: Query
}

type Query {
  essay(long: Boolean!): EssayResult
}

union EssayResult = Essay | LongEssay

type Essay {
  title: String!
}

type LongEssay {
  title: String!
}
"""

    void "a field declares the implementation and the dictionary maps the GraphQL type to its interface"() {
        given:
        startContext(BOOK_SCHEMA, FIELD_IMPLEMENTATION)

        when:
        def result = executeQuery("{ book { title } }")

        then:
        result.errors.isEmpty()
        result.data.book == [title: 'Dune']
    }

    void "an interface and the class annotated with @GraphQLType(interface) mapped to two GraphQL types is an error"() {
        given:
        startContext(BOOK_OR_NOVEL_SCHEMA, ANNOTATED_IMPLEMENTATION)

        when:
        getGraphQLBean()

        then:
        def e = thrown(BeanInstantiationException)
        e.cause instanceof SchemaBindingException
        e.cause.getCode() == BindingCode.AMBIGUOUS_TYPE_MAPPING
        e.cause.message == """[ambiguous-type-mapping] The SchemaMappingDictionary maps GraphQL object types ambiguously:
  `Book` is mapped to the interface ${BookGraph.name} and `Novel` to ${BookModel.name}, which implements it
An object of the implementing class would match both GraphQL types. Map each GraphQL object type to its own class, or map only one of them to the interface."""
        e.cause.graphQlTypes == ['Book', 'Novel']
    }

    void "an interface and a class implementing it mapped to two GraphQL types is an error"() {
        given:
        startContext(BOOK_OR_NOVEL_SCHEMA, IMPLEMENTING_CLASS)

        when:
        getGraphQLBean()

        then:
        def e = thrown(BeanInstantiationException)
        e.cause instanceof SchemaBindingException
        e.cause.getCode() == BindingCode.AMBIGUOUS_TYPE_MAPPING
        e.cause.message == """[ambiguous-type-mapping] The SchemaMappingDictionary maps GraphQL object types ambiguously:
  `Book` is mapped to the interface ${BookGraph.name} and `Novel` to ${NovelModel.name}, which implements it
An object of the implementing class would match both GraphQL types. Map each GraphQL object type to its own class, or map only one of them to the interface."""
        e.cause.graphQlTypes == ['Book', 'Novel']
    }

    void "a class and its subclass mapped to two GraphQL types keep resolving by the exact class"() {
        given:
        startContext(ESSAY_SCHEMA, SUBCLASS)

        when:
        def result = executeQuery("""
{
    shortEssay: essay(long: false) { __typename ... on Essay { title } ... on LongEssay { title } }
    longEssay: essay(long: true) { __typename ... on Essay { title } ... on LongEssay { title } }
}
""")

        then:
        result.errors.isEmpty()
        result.data.shortEssay == [__typename: 'Essay', title: 'On Style']
        result.data.longEssay == [__typename: 'LongEssay', title: 'On Method']
    }

    static interface SearchResult {
    }

    static interface BookGraph extends SearchResult {
        String getTitle()
    }

    @GraphQLType(BookGraph)
    static class BookModel implements BookGraph {
        String title
    }

    @GraphQLType
    static class NovelModel implements BookGraph {
        String title
    }

    static interface EssayResult {
    }

    @GraphQLType
    static class EssayModel implements EssayResult {
        String title
    }

    @GraphQLType
    static class LongEssayModel extends EssayModel {
    }

    @Requires(property = 'spec.name', value = FIELD_IMPLEMENTATION)
    @Singleton
    @GraphQLRootResolver
    static class FieldImplementationQuery {
        BookModel book() {
            return new BookModel(title: 'Dune')
        }
    }

    @Requires(property = 'spec.name', value = FIELD_IMPLEMENTATION)
    @Factory
    static class FieldImplementationDictionary {
        @Bean
        @Singleton
        GraphQLSchemaMappingDictionaryCustomizer schemaMappingDictionaryCustomizer() {
            return (dictionary) -> dictionary.registerType("Book", BookGraph)
        }
    }

    @Requires(property = 'spec.name', pattern = 'DictionaryJavaInterfaceSpec\\.(annotatedImplementation|implementingClass)')
    @Singleton
    @GraphQLRootResolver
    static class BookOrNovelQuery {
        SearchResult search(boolean book) {
            return new BookModel(title: 'Dune')
        }
    }

    @Requires(property = 'spec.name', value = ANNOTATED_IMPLEMENTATION)
    @Factory
    static class AnnotatedImplementationDictionary {
        @Bean
        @Singleton
        GraphQLSchemaMappingDictionaryCustomizer schemaMappingDictionaryCustomizer() {
            return (dictionary) -> dictionary
                    .registerType("Book", BookGraph)
                    .registerType("Novel", BookModel)
        }
    }

    @Requires(property = 'spec.name', value = IMPLEMENTING_CLASS)
    @Factory
    static class ImplementingClassDictionary {
        @Bean
        @Singleton
        GraphQLSchemaMappingDictionaryCustomizer schemaMappingDictionaryCustomizer() {
            return (dictionary) -> dictionary
                    .registerType("Book", BookGraph)
                    .registerType("Novel", NovelModel)
        }
    }

    @Requires(property = 'spec.name', value = SUBCLASS)
    @Singleton
    @GraphQLRootResolver
    static class SubclassQuery {
        EssayResult essay(@GraphQLArgument('long') boolean isLong) {
            return isLong ? new LongEssayModel(title: 'On Method') : new EssayModel(title: 'On Style')
        }
    }

    @Requires(property = 'spec.name', value = SUBCLASS)
    @Factory
    static class SubclassDictionary {
        @Bean
        @Singleton
        GraphQLSchemaMappingDictionaryCustomizer schemaMappingDictionaryCustomizer() {
            return (dictionary) -> dictionary
                    .registerType("Essay", EssayModel)
                    .registerType("LongEssay", LongEssayModel)
        }
    }

}

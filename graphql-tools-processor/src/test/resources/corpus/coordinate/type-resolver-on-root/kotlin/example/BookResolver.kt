package example

import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLTypeResolver(Book::class)
class BookResolver {
    @GraphQLSchemaCoordinate("Query.book")
    fun book(book: Book): Book = book
}

package example

import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLTypeResolver(Book::class)
class BookResolver {
    @GraphQLSchemaCoordinate("Book.synopsis")
    fun synopsis(book: Book): String = "Synopsis of ${book.title}"

    @GraphQLSchemaCoordinate("Genre.summary")
    fun summaryText(book: Book): String = "Summary of ${book.title}"
}

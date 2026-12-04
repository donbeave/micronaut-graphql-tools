package example

import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLTypeResolver(Book::class)
class PlainBookResolver {
    fun summary(book: Book): String = "Summary of ${book.title}"
}

package example

import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLTypeResolver(Book::class)
class BookResolver {
    fun sections(book: Book): List<Section> = emptyList()
}

package example

import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLTypeResolver(Book::class)
class UntitledSectionsResolver {
    fun sections(book: Book): List<IdentifiedSection> = emptyList()
}

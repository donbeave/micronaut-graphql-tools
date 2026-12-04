package example

import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLTypeResolver(Author::class)
class AuthorResolver {
    @GraphQLSchemaCoordinate("Book.summary")
    fun summary(author: Author): String = "Summary of ${author.name}"
}

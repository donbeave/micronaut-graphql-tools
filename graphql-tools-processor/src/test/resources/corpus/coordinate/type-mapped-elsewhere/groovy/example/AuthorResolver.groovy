package example

import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLTypeResolver(Author)
class AuthorResolver {
    @GraphQLSchemaCoordinate('Book.summary')
    String summary(Author author) {
        "Summary of $author.name"
    }
}

package example

import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLTypeResolver(Book)
class BookResolver {
    @GraphQLSchemaCoordinate('Genre.summary')
    String summary(Book book) {
        "Summary of ${book.title}"
    }
}

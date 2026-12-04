package example

import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLTypeResolver(Book)
class BookResolver {
    @GraphQLSchemaCoordinate('Book.synopsis')
    String synopsis(Book book) {
        "Synopsis of ${book.title}"
    }

    @GraphQLSchemaCoordinate('Genre.summary')
    String summaryText(Book book) {
        "Summary of ${book.title}"
    }
}

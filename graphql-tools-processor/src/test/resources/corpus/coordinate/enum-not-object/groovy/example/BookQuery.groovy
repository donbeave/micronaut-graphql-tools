package example

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate
import jakarta.inject.Singleton

@Singleton
@GraphQLRootResolver
class BookQuery {
    @GraphQLSchemaCoordinate('Query.book')
    Book book(String id) {
        new Book(id: id, title: "Title ${id}")
    }
}

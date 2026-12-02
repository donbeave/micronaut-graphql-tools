package example

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate
import jakarta.inject.Singleton

@Singleton
@GraphQLRootResolver
class BookQuery {
    @GraphQLSchemaCoordinate("Query.book")
    fun book(id: String): Book = Book(id, "Title $id")
}

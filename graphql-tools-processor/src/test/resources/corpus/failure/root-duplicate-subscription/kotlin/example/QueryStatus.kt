package example

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate
import jakarta.inject.Singleton

@Singleton
@GraphQLRootResolver
class QueryStatus {

    @GraphQLSchemaCoordinate("Query.status")
    fun status(): String = "query"
}

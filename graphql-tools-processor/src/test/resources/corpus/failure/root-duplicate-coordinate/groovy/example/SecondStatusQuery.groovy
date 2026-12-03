package example

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate
import jakarta.inject.Singleton

@Singleton
@GraphQLRootResolver
class SecondStatusQuery {

    @GraphQLSchemaCoordinate('Query.status')
    String status(String id) { 'second ' + id }
}

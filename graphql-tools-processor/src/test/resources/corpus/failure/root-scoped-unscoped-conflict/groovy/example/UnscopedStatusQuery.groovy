package example

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLRootResolver
class UnscopedStatusQuery {

    String status(String id) { 'unscoped ' + id }
}

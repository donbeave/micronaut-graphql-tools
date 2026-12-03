package example

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLRootResolver
class UnscopedStatusQuery {

    fun status(id: String): String = "unscoped $id"
}

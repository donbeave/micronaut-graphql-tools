package example

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import jakarta.inject.Singleton
import java.util.OptionalLong

@Singleton
@GraphQLRootResolver
class Query {
    fun count(): OptionalLong = OptionalLong.of(1L)
}

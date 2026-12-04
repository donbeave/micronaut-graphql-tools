package example

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import jakarta.inject.Singleton
import java.util.OptionalInt

@Singleton
@GraphQLRootResolver
class Query {
    fun counts(): List<OptionalInt> = listOf(OptionalInt.of(1))
}

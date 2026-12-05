package example

import graphql.execution.DataFetcherResult
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import jakarta.inject.Singleton
import java.util.Optional

@Singleton
@GraphQLRootResolver
class Query {
    fun name(): Optional<DataFetcherResult<String>> = Optional.empty()
}

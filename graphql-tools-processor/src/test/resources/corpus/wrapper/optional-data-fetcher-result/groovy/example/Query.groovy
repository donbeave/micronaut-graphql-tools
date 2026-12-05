package example

import graphql.execution.DataFetcherResult
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLRootResolver
class Query {
    Optional<DataFetcherResult<String>> name() {
        Optional.empty()
    }
}

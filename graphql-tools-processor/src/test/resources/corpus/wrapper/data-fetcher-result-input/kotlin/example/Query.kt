package example

import jakarta.inject.Singleton
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver

import graphql.execution.DataFetcherResult

@Singleton
@GraphQLRootResolver
class Query {

    fun search(filter: DataFetcherResult<FilterInput>?): String? = null

}

package example

import jakarta.inject.Singleton
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver

import org.reactivestreams.Publisher
import graphql.execution.DataFetcherResult

@Singleton
@GraphQLRootResolver
class Query {

    fun hello(): String? = "hello"

    fun ticks(): DataFetcherResult<Publisher<Int>>? = null

}

package example

import jakarta.inject.Singleton
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver

import org.reactivestreams.Publisher
import graphql.execution.DataFetcherResult

@Singleton
@GraphQLRootResolver
class Query {

    String hello() {
        return "hello"
    }

    DataFetcherResult<Publisher<Integer>> ticks() {
        return null
    }

}

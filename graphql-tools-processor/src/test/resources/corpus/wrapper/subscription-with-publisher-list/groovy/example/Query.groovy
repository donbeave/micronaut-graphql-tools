package example

import jakarta.inject.Singleton
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver

import org.reactivestreams.Publisher
import java.util.List

@Singleton
@GraphQLRootResolver
class Query {

    String hello() {
        return "hello"
    }

    List<Publisher<Integer>> ticks() {
        return null
    }

}

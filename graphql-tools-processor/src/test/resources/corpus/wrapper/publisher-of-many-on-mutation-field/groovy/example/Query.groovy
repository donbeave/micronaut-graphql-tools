package example

import jakarta.inject.Singleton
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver

import org.reactivestreams.Publisher

@Singleton
@GraphQLRootResolver
class Query {

    String hello() {
        return "hello"
    }

    Publisher<Integer> events() {
        return null
    }

}

package example

import jakarta.inject.Singleton
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver

import org.reactivestreams.Publisher
import java.util.List

@Singleton
@GraphQLRootResolver
class Query {

    List<Publisher<Integer>> numbers() {
        return null
    }

}

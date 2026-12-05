package example

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLRootResolver
class Query {

    String hello(HelloInput input) {
        return input.firstName
    }

    String helloAgain(HelloInput input) {
        return input.firstName
    }

}

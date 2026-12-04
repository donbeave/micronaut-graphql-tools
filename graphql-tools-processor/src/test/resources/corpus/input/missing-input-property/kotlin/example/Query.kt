package example

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLRootResolver
class Query {

    fun hello(input: HelloInput?): String? = input?.firstName

    fun helloAgain(input: HelloInput?): String? = input?.firstName

}

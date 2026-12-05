package example

import jakarta.inject.Singleton
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver

import org.reactivestreams.Publisher

@Singleton
@GraphQLRootResolver
class Query {

    fun hello(): String? = "hello"

    fun ticks(): List<Publisher<Int>>? = null

}

package example

import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

data class Box<T>(val value: T, val nested: Array<T>)

@GraphQLClient(schema = "books")
interface BookClient {

    @GraphQLOperation("query { box { value nested } }")
    fun box(): Box<Array<String>>

}

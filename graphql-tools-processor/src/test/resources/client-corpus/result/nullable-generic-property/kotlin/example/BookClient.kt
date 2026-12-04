package example

import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

data class Box<T>(val value: T?)

@GraphQLClient(schema = "books")
interface BookClient {

    @GraphQLOperation("query { box { value } }")
    fun box(): Box<List<Int>>

}

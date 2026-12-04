package example

import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

data class Box<T>(val value: T)

@GraphQLClient(schema = "books")
interface BookClient {

    @GraphQLOperation("query { stringBox { value } }")
    fun stringBox(): Box<String>

    @GraphQLOperation("query { integerBox { value } }")
    fun integerBox(): Box<Int>

}

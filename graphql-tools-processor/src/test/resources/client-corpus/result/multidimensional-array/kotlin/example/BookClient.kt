package example

import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

@GraphQLClient(schema = "books")
interface BookClient {

    @GraphQLOperation("query { deep }")
    fun deep(): Array<Array<String>>

    @GraphQLOperation("query { shallow }")
    fun shallow(): Array<Array<String>>

}

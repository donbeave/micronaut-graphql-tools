package example

import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

data class ShipResult(val count: Int, val target: Person)

data class Person(val name: String)

@GraphQLClient(schema = "books")
interface BookClient {

    @GraphQLOperation("query { ship { ... on Vessel { count target { ... on Person { name } } } } }")
    fun ship(): ShipResult

}

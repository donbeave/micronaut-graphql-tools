package example

import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

class ShipResult {
    int count
    Person target
}

class Person {
    String name
}

@GraphQLClient(schema = 'books')
interface BookClient {

    @GraphQLOperation('query { ship { ... on Vessel { count target { ... on Person { name } } } } }')
    ShipResult ship()

}

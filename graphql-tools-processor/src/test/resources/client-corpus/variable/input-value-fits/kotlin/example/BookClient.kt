package example

import io.micronaut.graphql.tools.client.InputValue
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

@GraphQLClient(schema = "books")
interface BookClient {

    @GraphQLOperation("query Book(\$id: ID!) { book(id: \$id) { title } }")
    fun book(id: String): Any?

    @GraphQLOperation("query Books(\$genre: Genre, \$limit: Int, \$ids: [ID!], \$first: Int! = 10) { books(genre: \$genre, limit: \$limit, ids: \$ids, first: \$first) { title } }")
    fun books(genre: InputValue<Genre>, limit: InputValue<Int>, ids: InputValue<List<String>>, first: InputValue<Int>): Any?

    @GraphQLOperation("query Search(\$filter: BookFilter!) { search(filter: \$filter) { title } }")
    fun search(filter: BookFilter): Any?

}

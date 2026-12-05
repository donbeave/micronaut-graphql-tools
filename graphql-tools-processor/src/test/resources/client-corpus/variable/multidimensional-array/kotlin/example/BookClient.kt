package example

import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

@GraphQLClient(schema = "books")
interface BookClient {

    @GraphQLOperation("query Matrix(\$values: [[String!]!]!) { matrix(values: \$values) }")
    fun matrix(values: Array<Array<String>>): Boolean

    @GraphQLOperation("query WrongMatrix(\$values: [[String!]!]!) { matrix(values: \$values) }")
    fun wrongMatrix(values: Array<Array<Int>>): Boolean

}

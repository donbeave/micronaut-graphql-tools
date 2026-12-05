package example

import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation
import io.micronaut.retry.annotation.Retryable

@Retryable
@GraphQLClient(schema = "books")
interface BookClient {

    @GraphQLOperation(value = "mutation (\$t: String!) { save(title: \$t) { id __typename: title } }", method = GraphQLOperation.Method.GET)
    fun alias(): Any?

    @GraphQLOperation(value = "mutation (\$t: String!) { save(title: \$t) { id } } fragment Data on Book { id } fragment Data on Book { title }", method = GraphQLOperation.Method.GET)
    fun duplicate(): Any?

}

package example

import io.micronaut.core.annotation.Nullable
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

class Box<T> {
    @Nullable T value
}

@GraphQLClient(schema = 'books')
interface BookClient {

    @GraphQLOperation('query { box { value } }')
    Box<List<Integer>> box()

}

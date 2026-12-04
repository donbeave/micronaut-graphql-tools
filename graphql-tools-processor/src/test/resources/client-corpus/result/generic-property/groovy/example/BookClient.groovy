package example

import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

class Box<T> {
    T value
}

@GraphQLClient(schema = 'books')
interface BookClient {

    @GraphQLOperation('query { stringBox { value } }')
    Box<String> stringBox()

    @GraphQLOperation('query { integerBox { value } }')
    Box<Integer> integerBox()

}

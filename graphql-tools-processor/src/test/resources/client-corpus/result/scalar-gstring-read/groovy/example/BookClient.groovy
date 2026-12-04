package example

import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

@GraphQLClient(schema = 'books')
interface BookClient {

    @GraphQLOperation('query Text { text }')
    groovy.lang.GString text()

    @GraphQLOperation('query Book { book { title } }')
    Book book()

    static class Book {
        groovy.lang.GString title
    }
}

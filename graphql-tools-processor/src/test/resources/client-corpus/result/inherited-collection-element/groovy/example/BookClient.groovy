package example

import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

class BaseList<U, E> extends ArrayList<E> {
}

class LabelList extends BaseList<Boolean, String> {
}

class WrongBook {
    Integer title
}

class BookList extends BaseList<Boolean, WrongBook> {
}

@GraphQLClient(schema = 'books')
interface BookClient {

    @GraphQLOperation('query { labels }')
    LabelList labels()

    @GraphQLOperation('query { books { title } }')
    BookList books()

}

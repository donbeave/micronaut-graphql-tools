package example

import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

open class BaseList<U, E> : ArrayList<E>()

class LabelList : BaseList<Boolean, String>()

data class WrongBook(val title: Int)

class BookList : BaseList<Boolean, WrongBook>()

@GraphQLClient(schema = "books")
interface BookClient {

    @GraphQLOperation("query { labels }")
    fun labels(): LabelList

    @GraphQLOperation("query { books { title } }")
    fun books(): BookList

}

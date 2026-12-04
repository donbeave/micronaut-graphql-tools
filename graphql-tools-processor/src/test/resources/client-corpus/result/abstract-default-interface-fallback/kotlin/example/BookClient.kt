package example

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

@GraphQLClient(schema = "books")
interface BookClient {

    @GraphQLOperation("Search")
    fun search(): List<Hit>
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "__typename", defaultImpl = UninstantiableFallback::class)
@JsonSubTypes(JsonSubTypes.Type(value = BookHit::class, name = "Book"))
interface Hit

data class BookHit(val id: String) : Hit

abstract class UninstantiableFallback : Hit

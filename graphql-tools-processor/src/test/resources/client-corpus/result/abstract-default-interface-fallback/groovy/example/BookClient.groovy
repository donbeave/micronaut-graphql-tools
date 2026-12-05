package example

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation

@GraphQLClient(schema = 'books')
interface BookClient {

    @GraphQLOperation('Search')
    List<Hit> search()
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = '__typename', defaultImpl = UninstantiableFallback)
@JsonSubTypes([@JsonSubTypes.Type(value = BookHit, name = 'Book')])
interface Hit {
}

class BookHit implements Hit {
}

abstract class UninstantiableFallback implements Hit {
}

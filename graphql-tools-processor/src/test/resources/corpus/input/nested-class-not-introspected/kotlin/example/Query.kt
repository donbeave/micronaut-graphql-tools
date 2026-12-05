package example

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLRootResolver
class Query {

    fun price(input: PriceInput?): Float? = input?.conversion?.let { 10.0f }

}

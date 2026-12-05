package example

import jakarta.inject.Singleton
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver

@Singleton
@GraphQLRootResolver
class Query {

    fun describe(filter: Filter): String = filter.text

    fun count(filter: Filter?): String = filter?.text ?: ""

}

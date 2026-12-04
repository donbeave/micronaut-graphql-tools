package example

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.input.ArgumentValue
import jakarta.inject.Singleton

@Singleton
@GraphQLRootResolver
class Query {

    fun tag(tags: List<ArgumentValue<String?>?>?): String? = tags?.size?.toString()

}

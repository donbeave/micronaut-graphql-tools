package example

import jakarta.inject.Singleton
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver

@Singleton
@GraphQLRootResolver
class Query {

    String describe(Filter filter) {
        return filter.text
    }

    String count(Filter filter) {
        return ''
    }

}

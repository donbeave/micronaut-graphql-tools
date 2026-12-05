package example

import jakarta.inject.Singleton
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver

@Singleton
@GraphQLRootResolver
class Query {

    String page(Integer count, Integer offset) {
        return 'offset=' + offset + ' count=' + count
    }

}

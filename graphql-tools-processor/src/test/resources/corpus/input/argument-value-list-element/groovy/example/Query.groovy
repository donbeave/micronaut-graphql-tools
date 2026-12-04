package example

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.input.ArgumentValue
import jakarta.inject.Singleton

@Singleton
@GraphQLRootResolver
class Query {

    String tag(List<ArgumentValue<String>> tags) {
        return tags.size().toString()
    }

}

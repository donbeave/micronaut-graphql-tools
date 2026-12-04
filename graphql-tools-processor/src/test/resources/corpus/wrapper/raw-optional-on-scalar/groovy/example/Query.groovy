package example

import jakarta.inject.Singleton
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver

import java.util.Optional

@Singleton
@GraphQLRootResolver
class Query {

    Optional value() {
        return null
    }

}

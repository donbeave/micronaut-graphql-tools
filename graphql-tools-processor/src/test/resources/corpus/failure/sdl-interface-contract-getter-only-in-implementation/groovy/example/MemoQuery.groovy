package example

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLRootResolver
class MemoQuery {
    List<EntryGraph> entries() {
        [new MemoModel()]
    }
}

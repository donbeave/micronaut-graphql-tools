package example

import io.micronaut.graphql.tools.annotation.GraphQLType

@GraphQLType
interface MemoGraph extends EntryGraph {
    String getTitle()
}

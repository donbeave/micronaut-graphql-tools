package example

import io.micronaut.graphql.tools.annotation.GraphQLType

@GraphQLType
interface MemoGraph : EntryGraph {
    fun getTitle(): String
}

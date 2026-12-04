package example

import io.micronaut.graphql.tools.annotation.GraphQLType

@GraphQLType(MemoGraph::class)
class MemoModel : MemoGraph {
    override fun getTitle(): String = "Agenda"

    fun getSubtitle(): String = "draft"
}

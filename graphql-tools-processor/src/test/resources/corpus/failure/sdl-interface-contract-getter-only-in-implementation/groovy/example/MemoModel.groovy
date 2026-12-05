package example

import io.micronaut.graphql.tools.annotation.GraphQLType

@GraphQLType(MemoGraph)
class MemoModel implements MemoGraph {
    String getTitle() {
        'Agenda'
    }

    String getSubtitle() {
        'draft'
    }
}

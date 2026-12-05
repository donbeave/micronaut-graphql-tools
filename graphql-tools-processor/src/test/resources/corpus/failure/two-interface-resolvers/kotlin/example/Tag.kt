package example

import io.micronaut.graphql.tools.annotation.GraphQLType

@GraphQLType(name = "Tag")
data class Tag(override val id: String = "tag") : Item, Labelled

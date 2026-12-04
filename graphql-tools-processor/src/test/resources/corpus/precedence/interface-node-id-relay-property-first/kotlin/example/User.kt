package example

import io.micronaut.graphql.tools.annotation.GraphQLType

@GraphQLType
data class User(override val id: Long = 7L, val name: String = "ann") : Node

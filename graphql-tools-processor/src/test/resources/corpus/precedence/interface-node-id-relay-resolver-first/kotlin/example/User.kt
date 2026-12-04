package example

import io.micronaut.graphql.tools.annotation.GraphQLType

@GraphQLType
data class User(override val id: String = "7", val name: String = "ann") : Node

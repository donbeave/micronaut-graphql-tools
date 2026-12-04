package example

import io.micronaut.graphql.tools.annotation.GraphQLType

@GraphQLType
data class Author(var name: String = "")

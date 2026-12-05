package example

import io.micronaut.graphql.tools.annotation.GraphQLType

@GraphQLType
data class Book(var id: String = "", var title: String = "")

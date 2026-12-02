package example

import io.micronaut.graphql.tools.annotation.GraphQLType

@GraphQLType(name = "Book")
data class Book(val id: String = "1", val title: String = "title")

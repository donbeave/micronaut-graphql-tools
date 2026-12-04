package example

import io.micronaut.graphql.tools.annotation.GraphQLInput

@GraphQLInput
class BookFilter {
    String title
    List<Genre> genres
}

package example

import io.micronaut.graphql.tools.annotation.GraphQLInput

@GraphQLInput
class BookFilter {
    var title: String? = null
    var genres: List<Genre>? = null
}

package example

import io.micronaut.graphql.tools.annotation.GraphQLInput

@GraphQLInput
class FilterInput(var term: String? = null)

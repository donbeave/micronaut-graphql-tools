package example

import io.micronaut.graphql.tools.annotation.GraphQLInput

@GraphQLInput
class HelloInput {

    var firstName: String? = null

}

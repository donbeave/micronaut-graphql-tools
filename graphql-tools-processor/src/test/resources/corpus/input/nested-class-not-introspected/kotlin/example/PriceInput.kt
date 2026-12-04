package example

import io.micronaut.graphql.tools.annotation.GraphQLInput

@GraphQLInput
class PriceInput {

    var conversion: ConversionInput = ConversionInput()

}

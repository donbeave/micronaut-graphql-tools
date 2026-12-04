package example;

import io.micronaut.graphql.tools.annotation.GraphQLInput;

@GraphQLInput
public class PriceInput {

    private ConversionInput conversion;

    public ConversionInput getConversion() {
        return conversion;
    }

    public void setConversion(ConversionInput conversion) {
        this.conversion = conversion;
    }

}

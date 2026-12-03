package example;

import io.micronaut.graphql.tools.annotation.GraphQLInput;

@GraphQLInput
public interface PriceInput {
    String getFrom();

    String getTo();
}

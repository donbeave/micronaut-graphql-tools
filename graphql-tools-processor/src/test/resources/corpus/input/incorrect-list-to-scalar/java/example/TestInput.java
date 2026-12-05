package example;

import io.micronaut.graphql.tools.annotation.GraphQLInput;

@GraphQLInput
public class TestInput {

    private String from;

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

}

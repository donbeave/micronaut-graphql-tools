package example;

import io.micronaut.graphql.tools.annotation.GraphQLInput;

@GraphQLInput
public class HelloInput {

    private String firstName;

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

}

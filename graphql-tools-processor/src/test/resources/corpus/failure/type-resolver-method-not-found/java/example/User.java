package example;

import io.micronaut.graphql.tools.annotation.GraphQLType;

@GraphQLType
public class User {
    private final String firstName = "Riley";

    public String getFirstName() {
        return firstName;
    }
}

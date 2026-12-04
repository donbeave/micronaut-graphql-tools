package example;

import io.micronaut.graphql.tools.annotation.GraphQLType;

@GraphQLType
public class SecurityError implements PayloadError {

    public String getCode() {
        return "AUTH";
    }
}

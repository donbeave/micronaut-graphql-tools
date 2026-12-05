package example;

import io.micronaut.graphql.tools.annotation.GraphQLType;

@GraphQLType
public class ValidationError implements PayloadError {

    public Integer getCode() {
        return 123;
    }
}

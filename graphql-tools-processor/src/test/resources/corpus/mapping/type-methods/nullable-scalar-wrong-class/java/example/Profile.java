package example;

import io.micronaut.graphql.tools.annotation.GraphQLType;

@GraphQLType
public class Profile {

    public Integer getDisplayName() {
        return 1;
    }

}

package example;

import graphql.schema.DataFetchingEnvironment;
import io.micronaut.graphql.tools.annotation.GraphQLField;
import io.micronaut.graphql.tools.annotation.GraphQLType;

@GraphQLType
public class Profile {

    @GraphQLField
    public String displayName() {
        return "display name";
    }

    @GraphQLField
    public String displayName(DataFetchingEnvironment env) {
        return "display name";
    }

}

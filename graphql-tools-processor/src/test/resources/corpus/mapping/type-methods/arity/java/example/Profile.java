package example;

import graphql.schema.DataFetchingEnvironment;
import io.micronaut.graphql.tools.annotation.GraphQLField;
import io.micronaut.graphql.tools.annotation.GraphQLType;

@GraphQLType
public class Profile {

    public String getAlias() {
        return "alias";
    }

    @GraphQLField
    public String displayName() {
        return "display name";
    }

    @GraphQLField
    public String handle(String userId, DataFetchingEnvironment env) {
        return "handle";
    }

    @GraphQLField
    public String label(String userId) {
        return "label";
    }

    @GraphQLField
    public String nickname(DataFetchingEnvironment env) {
        return "nickname";
    }

}

package example;

import io.micronaut.graphql.tools.annotation.GraphQLType;

@GraphQLType(name = "Tag")
public class Tag implements Item, Labelled {
    @Override
    public String getId() {
        return "tag";
    }
}

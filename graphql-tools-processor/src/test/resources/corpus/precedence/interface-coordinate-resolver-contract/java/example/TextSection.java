package example;

import io.micronaut.graphql.tools.annotation.GraphQLType;

@GraphQLType(name = "TextSection")
public class TextSection implements Section {
    @Override
    public String getTitle() {
        return "Notes";
    }
}

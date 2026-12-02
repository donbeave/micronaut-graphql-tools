package example;

import io.micronaut.graphql.tools.annotation.GraphQLType;

@GraphQLType(name = "MediaSection")
public class MediaSection implements Section {
    @Override
    public String getTitle() {
        return "Cover";
    }
}

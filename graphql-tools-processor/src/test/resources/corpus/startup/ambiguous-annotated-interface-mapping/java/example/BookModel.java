package example;

import io.micronaut.graphql.tools.annotation.GraphQLType;

@GraphQLType(BookGraph.class)
public class BookModel implements BookGraph {
    @Override
    public String getTitle() {
        return "title";
    }
}

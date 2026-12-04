package example;

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate;
import jakarta.inject.Singleton;

@Singleton
@GraphQLRootResolver
public class BookQuery {
    @GraphQLSchemaCoordinate("Book.title")
    public String title() {
        return "Title";
    }
}

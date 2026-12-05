package example;

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate;
import jakarta.inject.Singleton;

@Singleton
@GraphQLRootResolver
public class BookQuery {
    @GraphQLSchemaCoordinate("Query.book")
    public Book book(String id) {
        return new Book(id, "Title " + id);
    }
}

package example;

import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate;
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import jakarta.inject.Singleton;

@Singleton
@GraphQLTypeResolver(Book.class)
public class BookResolver {
    @GraphQLSchemaCoordinate("Book.synopsis")
    public String synopsis(Book book) {
        return "Synopsis of " + book.getTitle();
    }

    @GraphQLSchemaCoordinate("Genre.summary")
    public String summaryText(Book book) {
        return "Summary of " + book.getTitle();
    }
}

package example;

import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate;
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import jakarta.inject.Singleton;

@Singleton
@GraphQLTypeResolver(Book.class)
public class BookResolver {
    @GraphQLSchemaCoordinate("Query.book")
    public Book book(Book book) {
        return book;
    }
}

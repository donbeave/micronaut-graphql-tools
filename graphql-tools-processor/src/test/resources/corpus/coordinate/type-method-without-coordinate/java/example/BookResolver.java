package example;

import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate;
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import jakarta.inject.Singleton;

@Singleton
@GraphQLTypeResolver(Book.class)
public final class BookResolver {
    @GraphQLSchemaCoordinate("Book.summary")
    public String summary(Book book) {
        return book.getTitle() + " summary";
    }

    public String blurb(Book book) {
        return "unbound";
    }
}

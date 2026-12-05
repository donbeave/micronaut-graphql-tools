package example;

import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import jakarta.inject.Singleton;

@Singleton
@GraphQLTypeResolver(Book.class)
public final class PlainBookResolver {
    public String summary(Book book) {
        return "Summary of " + book.getTitle();
    }
}

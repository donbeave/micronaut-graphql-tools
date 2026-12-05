package example;

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import jakarta.inject.Singleton;

@Singleton
@GraphQLRootResolver
public final class BookQuery {
    public Book book() {
        return new Book("Dune");
    }
}

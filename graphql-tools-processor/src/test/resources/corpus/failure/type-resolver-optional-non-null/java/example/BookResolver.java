package example;

import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import jakarta.inject.Singleton;

import java.util.Optional;

@Singleton
@GraphQLTypeResolver(Book.class)
public class BookResolver {

    public Optional<String> author(Book book) {
        return Optional.empty();
    }

}

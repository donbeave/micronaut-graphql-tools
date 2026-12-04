package example;

import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate;
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import jakarta.inject.Singleton;

@Singleton
@GraphQLTypeResolver(Author.class)
public final class AuthorResolver {
    @GraphQLSchemaCoordinate("Book.summary")
    public String summary(Author author) {
        return "Summary of " + author.getName();
    }
}

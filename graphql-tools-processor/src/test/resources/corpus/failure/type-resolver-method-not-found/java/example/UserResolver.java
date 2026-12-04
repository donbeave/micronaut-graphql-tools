package example;

import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import jakarta.inject.Singleton;

@Singleton
@GraphQLTypeResolver(User.class)
public class UserResolver {
    public String lastName(User user) {
        return null;
    }
}

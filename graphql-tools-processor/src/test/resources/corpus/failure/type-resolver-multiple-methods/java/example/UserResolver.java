package example;

import graphql.schema.DataFetchingEnvironment;
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import jakarta.inject.Singleton;

import java.util.List;

@Singleton
@GraphQLTypeResolver(User.class)
public class UserResolver {
    public List<String> roles(User user) {
        return List.of();
    }

    public List<String> roles(User user, DataFetchingEnvironment env) {
        return List.of();
    }
}

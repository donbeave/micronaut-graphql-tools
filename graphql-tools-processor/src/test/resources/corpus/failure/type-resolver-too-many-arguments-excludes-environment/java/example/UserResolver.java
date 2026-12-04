package example;

import graphql.schema.DataFetchingEnvironment;
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import jakarta.inject.Singleton;

@Singleton
@GraphQLTypeResolver(User.class)
public class UserResolver {
    public String username(User user, String uid, DataFetchingEnvironment environment) {
        return null;
    }
}

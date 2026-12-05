package example;

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import jakarta.inject.Singleton;

@Singleton
@GraphQLRootResolver
public class UnscopedStatusQuery {

    public String status(String id) {
        return "unscoped " + id;
    }
}

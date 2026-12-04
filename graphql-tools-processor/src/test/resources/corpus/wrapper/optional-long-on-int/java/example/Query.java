package example;

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import jakarta.inject.Singleton;

import java.util.OptionalLong;

@Singleton
@GraphQLRootResolver
public class Query {
    public OptionalLong count() {
        return OptionalLong.of(1L);
    }
}

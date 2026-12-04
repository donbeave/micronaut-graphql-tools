package example;

import jakarta.inject.Singleton;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;

import java.util.Optional;

@Singleton
@GraphQLRootResolver
public class Query {

    @SuppressWarnings("rawtypes")
    public Optional value() {
        return null;
    }

}

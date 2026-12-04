package example;

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import jakarta.inject.Singleton;

import java.util.UUID;

@Singleton
@GraphQLRootResolver
public class Query {

    public UUID echo(UUID id) {
        return id;
    }

}

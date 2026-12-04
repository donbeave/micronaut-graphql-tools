package example;

import jakarta.inject.Singleton;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;

import java.util.concurrent.CompletionStage;

@Singleton
@GraphQLRootResolver
public class Query {

    @SuppressWarnings("rawtypes")
    public CompletionStage value() {
        return null;
    }

}

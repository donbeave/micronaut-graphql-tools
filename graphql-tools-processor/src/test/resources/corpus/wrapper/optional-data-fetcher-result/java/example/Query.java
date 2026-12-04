package example;

import graphql.execution.DataFetcherResult;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import jakarta.inject.Singleton;

import java.util.Optional;

@Singleton
@GraphQLRootResolver
public class Query {
    public Optional<DataFetcherResult<String>> name() {
        return Optional.empty();
    }
}

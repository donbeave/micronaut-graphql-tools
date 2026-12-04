package example;

import jakarta.inject.Singleton;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;

import graphql.execution.DataFetcherResult;

@Singleton
@GraphQLRootResolver
public class Query {

    @SuppressWarnings("rawtypes")
    public DataFetcherResult greeting() {
        return null;
    }

}

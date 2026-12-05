package example;

import jakarta.inject.Singleton;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;

import graphql.execution.DataFetcherResult;

@Singleton
@GraphQLRootResolver
public class Query {

    public String search(DataFetcherResult<FilterInput> filter) {
        return null;
    }

}

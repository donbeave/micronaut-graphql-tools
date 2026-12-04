package example;

import jakarta.inject.Singleton;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;

import org.reactivestreams.Publisher;
import graphql.execution.DataFetcherResult;

@Singleton
@GraphQLRootResolver
public class Query {

    public String hello() {
        return "hello";
    }

    public DataFetcherResult<Publisher<Integer>> ticks() {
        return null;
    }

}

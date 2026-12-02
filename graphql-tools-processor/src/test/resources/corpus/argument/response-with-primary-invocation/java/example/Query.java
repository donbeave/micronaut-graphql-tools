package example;

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.http.MutableHttpResponse;
import jakarta.inject.Singleton;

@Singleton
@GraphQLRootResolver
public class Query {

    public String hello(String prefix, MutableHttpResponse<?> response) {
        return prefix;
    }

}

package example;

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.http.MutableHttpResponse;
import jakarta.inject.Singleton;

import java.util.Optional;

@Singleton
@GraphQLRootResolver
public class Query {

    public String hello(String prefix, Optional<MutableHttpResponse<?>> response) {
        return prefix;
    }

}

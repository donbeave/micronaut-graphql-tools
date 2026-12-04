package example;

import jakarta.inject.Singleton;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;

import org.reactivestreams.Publisher;

@Singleton
@GraphQLRootResolver
public class Query {

    public String hello() {
        return "hello";
    }

    public Publisher<Integer> events() {
        return null;
    }

}

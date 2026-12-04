package example;

import jakarta.inject.Singleton;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;

import org.reactivestreams.Publisher;
import java.util.List;

@Singleton
@GraphQLRootResolver
public class Query {

    public String hello() {
        return "hello";
    }

    public List<Publisher<Integer>> ticks() {
        return null;
    }

}

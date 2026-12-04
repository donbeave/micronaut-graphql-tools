package example;

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import jakarta.inject.Singleton;

@Singleton
@GraphQLRootResolver
public class Query {

    public String hello(HelloInput input) {
        return input.getFirstName();
    }

    public String helloAgain(HelloInput input) {
        return input.getFirstName();
    }

}

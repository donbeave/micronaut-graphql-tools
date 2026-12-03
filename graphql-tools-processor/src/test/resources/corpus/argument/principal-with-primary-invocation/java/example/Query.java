package example;

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import jakarta.inject.Singleton;

import java.security.Principal;

@Singleton
@GraphQLRootResolver
public class Query {

    public String hello(String prefix, Principal principal) {
        return prefix;
    }

}

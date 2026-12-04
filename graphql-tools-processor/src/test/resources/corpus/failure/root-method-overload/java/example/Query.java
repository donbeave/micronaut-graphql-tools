package example;

import graphql.schema.DataFetchingEnvironment;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import jakarta.inject.Singleton;

@Singleton
@GraphQLRootResolver
public class Query {

    public String hello() {
        return "plain";
    }

    public String hello(DataFetchingEnvironment environment) {
        return environment.getFieldDefinition().getName();
    }
}

package example;

import graphql.GraphQLContext;
import graphql.schema.DataFetchingEnvironment;
import io.micronaut.graphql.tools.annotation.GraphQLContextValue;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import jakarta.inject.Singleton;

import java.util.Locale;

@Singleton
@GraphQLRootResolver
public class Query {

    public String hello(String prefix, GraphQLContext context, Locale locale, DataFetchingEnvironment environment,
                        @GraphQLContextValue("tenant") String tenant) {
        return prefix;
    }

}

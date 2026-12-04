package example;

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.input.ArgumentValue;
import jakarta.inject.Singleton;

import java.util.List;

@Singleton
@GraphQLRootResolver
public class Query {

    public String tag(List<ArgumentValue<String>> tags) {
        return Integer.toString(tags.size());
    }

}

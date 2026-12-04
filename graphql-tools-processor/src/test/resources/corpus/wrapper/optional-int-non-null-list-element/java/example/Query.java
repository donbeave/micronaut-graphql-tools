package example;

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import jakarta.inject.Singleton;

import java.util.List;
import java.util.OptionalInt;

@Singleton
@GraphQLRootResolver
public class Query {
    public List<OptionalInt> counts() {
        return List.of(OptionalInt.of(1));
    }
}

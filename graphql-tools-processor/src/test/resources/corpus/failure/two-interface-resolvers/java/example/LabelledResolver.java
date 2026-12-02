package example;

import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import jakarta.inject.Singleton;

@Singleton
@GraphQLTypeResolver(Labelled.class)
public class LabelledResolver {
    public String label(Labelled labelled) {
        return "labelled";
    }
}

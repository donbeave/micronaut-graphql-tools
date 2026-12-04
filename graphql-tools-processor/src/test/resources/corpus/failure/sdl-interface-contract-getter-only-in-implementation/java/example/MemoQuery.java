package example;

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import jakarta.inject.Singleton;

import java.util.List;

@Singleton
@GraphQLRootResolver
public class MemoQuery {
    public List<EntryGraph> entries() {
        return List.of(new MemoModel());
    }
}

package example;

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import jakarta.inject.Singleton;

@Singleton
@GraphQLRootResolver
public class BookQuery {

    public BookRecord book() {
        return new BookRecord();
    }

}

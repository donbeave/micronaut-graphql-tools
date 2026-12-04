package example;

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import jakarta.inject.Singleton;

import java.time.LocalDate;

@Singleton
@GraphQLRootResolver
public class Query {

    public Integer daysUntil(LocalDate date) {
        return null;
    }

}

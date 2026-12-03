package example;

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate;
import jakarta.inject.Singleton;

@Singleton
@GraphQLRootResolver
public class StatusQuery {

    @GraphQLSchemaCoordinate("Query.status")
    public String status(String id) {
        return "scoped " + id;
    }
}

package example;

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate;
import jakarta.inject.Singleton;
import reactor.core.publisher.Flux;

@Singleton
@GraphQLRootResolver
public class DuplicateSubscriptionStatus {

    @GraphQLSchemaCoordinate("Subscription.status")
    public Flux<String> status() {
        return Flux.just("duplicate");
    }
}

package example

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate
import jakarta.inject.Singleton
import reactor.core.publisher.Flux

@Singleton
@GraphQLRootResolver
class DuplicateSubscriptionStatus {

    @GraphQLSchemaCoordinate("Subscription.status")
    fun status(): Flux<String> = Flux.just("duplicate")
}

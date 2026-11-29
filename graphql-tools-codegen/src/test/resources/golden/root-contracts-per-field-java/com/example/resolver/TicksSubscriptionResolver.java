package com.example.resolver;

import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.SubscriptionResolver;
import java.util.List;
import javax.annotation.processing.Generated;
import org.reactivestreams.Publisher;

/**
 * The resolver contract of the field Subscription.ticks.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface TicksSubscriptionResolver extends SubscriptionResolver {
    Publisher<List<@Nullable Integer>> ticks();
}

package com.example.resolver

import io.micronaut.graphql.tools.resolver.SubscriptionResolver
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.jvm.JvmSuppressWildcards
import kotlinx.coroutines.flow.Flow

/**
 * The resolver contract of the field Subscription.ticks.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface TicksSubscriptionResolver : SubscriptionResolver {
    public fun ticks(): Flow<Int>
}

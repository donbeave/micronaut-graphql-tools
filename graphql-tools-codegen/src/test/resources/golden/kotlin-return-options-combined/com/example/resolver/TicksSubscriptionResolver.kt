package com.example.resolver

import graphql.schema.DataFetchingEnvironment
import io.micronaut.graphql.tools.resolver.SubscriptionResolver
import javax.`annotation`.processing.Generated
import kotlin.Exception
import kotlin.Int
import kotlin.jvm.JvmSuppressWildcards
import kotlin.jvm.Throws
import org.reactivestreams.Publisher

/**
 * The resolver contract of the field Subscription.ticks.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface TicksSubscriptionResolver : SubscriptionResolver {
    @Throws(Exception::class)
    public fun ticks(environment: DataFetchingEnvironment): Publisher<Int>
}

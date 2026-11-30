package com.example.resolver

import com.example.model.Color
import com.example.model.Product
import io.micronaut.graphql.tools.resolver.SubscriptionResolver
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.collections.List
import kotlin.jvm.JvmSuppressWildcards
import org.reactivestreams.Publisher

/**
 * The resolver contract of the root type Subscription.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface SubscriptionContract : SubscriptionResolver {
    public fun productAdded(color: Color?): Publisher<Product>

    public fun ticks(): Publisher<List<Int?>>
}

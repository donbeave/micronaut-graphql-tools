package com.example.resolver

import com.example.model.Color
import com.example.model.Product
import io.micronaut.graphql.tools.resolver.SubscriptionResolver
import javax.`annotation`.processing.Generated
import kotlin.jvm.JvmSuppressWildcards
import org.reactivestreams.Publisher

/**
 * The resolver contract of the field Subscription.productAdded.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface ProductAddedSubscriptionResolver : SubscriptionResolver {
    public fun productAdded(color: Color?): Publisher<Product>
}

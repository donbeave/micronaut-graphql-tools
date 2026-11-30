package com.example.resolver

import com.example.model.Product
import io.micronaut.graphql.tools.resolver.TypeResolver
import javax.`annotation`.processing.Generated
import kotlin.String
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the field Product.summary.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface ProductSummaryResolver : TypeResolver<Product> {
    public fun summary(source: Product): String?
}

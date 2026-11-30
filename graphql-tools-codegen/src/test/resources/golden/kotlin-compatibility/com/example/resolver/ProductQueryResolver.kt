package com.example.resolver

import com.example.model.Product
import io.micronaut.graphql.tools.resolver.QueryResolver
import javax.`annotation`.processing.Generated
import kotlin.String
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the field Query.product.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface ProductQueryResolver : QueryResolver {
    /**
     * Finds a product.
     */
    public fun product(id: String, language: String?): Product?
}

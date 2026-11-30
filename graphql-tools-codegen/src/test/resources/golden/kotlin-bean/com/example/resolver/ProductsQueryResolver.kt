package com.example.resolver

import com.example.model.Product
import io.micronaut.graphql.tools.resolver.QueryResolver
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.String
import kotlin.collections.List
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the field Query.products.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface ProductsQueryResolver : QueryResolver {
    public fun products(
        first: Int,
        after: String?,
        ids: List<String>?,
        tags: List<String?>?,
    ): List<Product>
}

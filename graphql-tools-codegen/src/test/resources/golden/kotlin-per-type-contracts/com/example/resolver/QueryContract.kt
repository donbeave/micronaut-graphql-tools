package com.example.resolver

import com.example.model.Node
import com.example.model.Product
import com.example.model.SearchResult
import io.micronaut.graphql.tools.resolver.QueryResolver
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Double
import kotlin.Int
import kotlin.String
import kotlin.collections.List
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the root type Query.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface QueryContract : QueryResolver {
    /**
     * Finds a product.
     */
    public fun product(id: String, language: String?): Product?

    public fun products(
        first: Int,
        after: String?,
        ids: List<String>?,
        tags: List<String?>?,
    ): List<Product>

    public fun version(): Int

    public fun ratio(scale: Double?, strict: Boolean): Double?

    public fun search(text: String): List<SearchResult>

    public fun node(id: String): Node?
}

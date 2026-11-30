package com.example.resolver

import com.example.model.Node
import com.example.model.Product
import io.micronaut.graphql.tools.resolver.TypeResolver
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.collections.List
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the field Product.related.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface ProductRelatedResolver : TypeResolver<Product> {
    public fun related(source: Product, first: Int?): List<Node>
}

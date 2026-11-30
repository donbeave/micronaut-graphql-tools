package com.example.resolver

import com.example.model.Product
import com.example.model.ProductInput
import io.micronaut.graphql.tools.resolver.MutationResolver
import javax.`annotation`.processing.Generated
import kotlin.Deprecated
import kotlin.String
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the root type Mutation.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface MutationContract : MutationResolver {
    public fun addProduct(input: ProductInput): Product

    @Deprecated("Use addProduct.")
    public fun oldAdd(name: String): Product?
}

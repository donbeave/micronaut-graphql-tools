package com.example.resolver

import com.example.model.Product
import com.example.model.ProductInput
import io.micronaut.graphql.tools.resolver.MutationResolver
import javax.`annotation`.processing.Generated
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the field Mutation.addProduct.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface AddProductMutationResolver : MutationResolver {
    public fun addProduct(input: ProductInput): Product
}

package com.example.resolver

import com.example.model.Product
import io.micronaut.graphql.tools.resolver.MutationResolver
import javax.`annotation`.processing.Generated
import kotlin.Deprecated
import kotlin.String
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the field Mutation.oldAdd.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface OldAddMutationResolver : MutationResolver {
    @Deprecated("Use addProduct.")
    public fun oldAdd(name: String): Product?
}

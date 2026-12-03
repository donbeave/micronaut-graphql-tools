package com.example.resolver

import com.example.Legacy
import com.example.model.State
import io.micronaut.graphql.tools.resolver.QueryResolver
import javax.`annotation`.processing.Generated
import kotlin.Deprecated
import kotlin.String
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the field Query.old.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface OldQueryResolver : QueryResolver {
    @Deprecated("Use current. */ &")
    @Legacy("Use current. */ &")
    public fun old(@Legacy("No longer supported") `value`: String?): State?
}

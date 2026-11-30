package com.example.resolver

import io.micronaut.graphql.tools.resolver.QueryResolver
import javax.`annotation`.processing.Generated
import kotlin.Long
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the field Query.total.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface TotalQueryResolver : QueryResolver {
    public fun total(): Long?
}

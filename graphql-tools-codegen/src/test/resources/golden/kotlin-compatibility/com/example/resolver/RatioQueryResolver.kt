package com.example.resolver

import io.micronaut.graphql.tools.resolver.QueryResolver
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Double
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the field Query.ratio.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface RatioQueryResolver : QueryResolver {
    public fun ratio(scale: Double?, strict: Boolean): Double?
}

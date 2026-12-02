package com.example.resolver

import com.example.model.State
import io.micronaut.graphql.tools.resolver.QueryResolver
import javax.`annotation`.processing.Generated
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the field Query.current.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface CurrentQueryResolver : QueryResolver {
    public fun current(): State?
}

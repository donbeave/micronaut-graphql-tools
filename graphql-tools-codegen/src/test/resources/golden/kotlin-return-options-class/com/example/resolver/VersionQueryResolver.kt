package com.example.resolver

import io.micronaut.graphql.tools.resolver.QueryResolver
import java.util.concurrent.CompletableFuture
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the field Query.version.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface VersionQueryResolver : QueryResolver {
    public fun version(): CompletableFuture<Int>
}

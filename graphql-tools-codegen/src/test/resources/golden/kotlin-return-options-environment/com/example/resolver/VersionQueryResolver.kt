package com.example.resolver

import graphql.schema.DataFetchingEnvironment
import io.micronaut.graphql.tools.resolver.QueryResolver
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the field Query.version.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface VersionQueryResolver : QueryResolver {
    public fun version(environment: DataFetchingEnvironment): Int
}

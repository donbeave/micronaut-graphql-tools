package com.example.resolver

import graphql.schema.DataFetchingEnvironment
import io.micronaut.graphql.tools.resolver.QueryResolver
import java.util.concurrent.CompletionStage
import javax.`annotation`.processing.Generated
import kotlin.Exception
import kotlin.Int
import kotlin.jvm.JvmSuppressWildcards
import kotlin.jvm.Throws

/**
 * The resolver contract of the field Query.version.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface VersionQueryResolver : QueryResolver {
    @Throws(Exception::class)
    public fun version(environment: DataFetchingEnvironment): CompletionStage<Int>
}

package com.example.resolver

import io.micronaut.graphql.tools.resolver.QueryResolver
import java.util.concurrent.CompletableFuture
import javax.`annotation`.processing.Generated
import kotlin.String
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the field Query.note.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface NoteQueryResolver : QueryResolver {
    public fun note(): CompletableFuture<String?>
}

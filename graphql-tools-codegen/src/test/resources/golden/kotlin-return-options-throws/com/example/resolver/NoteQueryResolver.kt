package com.example.resolver

import io.micronaut.graphql.tools.resolver.QueryResolver
import javax.`annotation`.processing.Generated
import kotlin.Exception
import kotlin.String
import kotlin.jvm.JvmSuppressWildcards
import kotlin.jvm.Throws

/**
 * The resolver contract of the field Query.note.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface NoteQueryResolver : QueryResolver {
    @Throws(Exception::class)
    public fun note(): String?
}

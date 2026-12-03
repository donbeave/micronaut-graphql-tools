package com.example.resolver

import com.example.model.SearchFilter
import com.example.model.State
import io.micronaut.graphql.tools.resolver.QueryResolver
import javax.`annotation`.processing.Generated
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the field Query.search.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface SearchQueryResolver : QueryResolver {
    public fun search(filter: SearchFilter?): State?
}

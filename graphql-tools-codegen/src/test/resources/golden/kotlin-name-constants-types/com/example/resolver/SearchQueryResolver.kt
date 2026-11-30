package com.example.resolver

import com.example.model.SearchResult
import io.micronaut.graphql.tools.resolver.QueryResolver
import javax.`annotation`.processing.Generated
import kotlin.String
import kotlin.collections.List
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the field Query.search.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface SearchQueryResolver : QueryResolver {
    public fun search(text: String): List<SearchResult>
}

package com.example.resolver

import com.example.model.Item
import io.micronaut.core.`annotation`.Internal
import io.micronaut.graphql.tools.resolver.QueryResolver
import java.lang.SuppressWarnings
import javax.`annotation`.processing.Generated
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the field Query.item.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
@Internal
public interface ItemQueryResolver : QueryResolver {
    @SuppressWarnings(value = ["q\"uote", "unchecked"])
    public fun item(): Item?
}

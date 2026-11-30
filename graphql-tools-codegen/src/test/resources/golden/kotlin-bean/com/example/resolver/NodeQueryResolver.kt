package com.example.resolver

import com.example.model.Node
import io.micronaut.graphql.tools.resolver.QueryResolver
import javax.`annotation`.processing.Generated
import kotlin.String
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the field Query.node.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface NodeQueryResolver : QueryResolver {
    public fun node(id: String): Node?
}

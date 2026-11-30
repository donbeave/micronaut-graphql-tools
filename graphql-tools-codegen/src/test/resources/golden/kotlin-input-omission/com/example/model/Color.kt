package com.example.model

import io.micronaut.core.`annotation`.Introspected
import javax.`annotation`.processing.Generated
import kotlin.Deprecated

/**
 * A colour of a thing.
 * Ends a comment with *&#47; and names a tag &#64;see here.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
public enum class Color {
    /**
     * The red one
     */
    RED,
    @Deprecated("Use RED")
    GREEN,
    @Deprecated("No longer supported")
    BLUE,
}

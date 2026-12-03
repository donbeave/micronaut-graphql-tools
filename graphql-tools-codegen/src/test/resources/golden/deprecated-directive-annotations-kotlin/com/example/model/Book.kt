package com.example.model

import com.example.Legacy
import io.micronaut.core.`annotation`.Introspected
import javax.`annotation`.processing.Generated
import kotlin.Deprecated
import kotlin.String

/**
 * @property oldTitle Deprecated: No longer supported
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
public data class Book(
    @Deprecated("No longer supported")
    @Legacy("No longer supported")
    public val oldTitle: String?,
    public val title: String?,
)

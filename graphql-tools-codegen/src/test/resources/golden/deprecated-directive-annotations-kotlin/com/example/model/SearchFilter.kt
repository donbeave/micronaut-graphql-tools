package com.example.model

import com.example.Legacy
import io.micronaut.core.`annotation`.Introspected
import javax.`annotation`.processing.Generated
import kotlin.Deprecated
import kotlin.String

/**
 * @property oldValue Deprecated: Use value. *&#47; &amp;
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
public data class SearchFilter(
    @Deprecated("Use value. */ &")
    @Legacy("Use value. */ &")
    public val oldValue: String? = null,
    public val `value`: String? = null,
)

package com.example.model

import io.micronaut.core.`annotation`.Introspected
import javax.`annotation`.processing.Generated
import kotlin.Double
import kotlin.Int
import kotlin.String
import kotlin.collections.List

/**
 * Fields of a new product.
 *
 * @property name The name.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
public data class ProductInput(
    public val name: String,
    public val nickname: String? = null,
    public val count: Int,
    public val price: Double? = null,
    public val color: Color? = null,
    public val tags: List<String>? = null,
    public val matrix: List<List<Int?>?>? = null,
    public val parent: ProductInput? = null,
)

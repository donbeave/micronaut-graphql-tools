package com.example.model

import io.micronaut.core.`annotation`.Introspected
import io.micronaut.graphql.tools.input.ArgumentValue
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
    public val nickname: ArgumentValue<String> = ArgumentValue.omitted(),
    public val count: Int,
    public val price: ArgumentValue<Double> = ArgumentValue.omitted(),
    public val color: ArgumentValue<Color> = ArgumentValue.omitted(),
    public val tags: ArgumentValue<List<String>> = ArgumentValue.omitted(),
    public val matrix: ArgumentValue<List<List<Int?>?>> = ArgumentValue.omitted(),
    public val parent: ArgumentValue<ProductInput> = ArgumentValue.omitted(),
)

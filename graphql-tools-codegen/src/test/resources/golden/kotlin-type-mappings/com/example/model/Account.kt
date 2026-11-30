package com.example.model

import io.micronaut.core.`annotation`.Introspected
import java.math.BigDecimal
import java.time.Instant
import javax.`annotation`.processing.Generated
import kotlin.Any
import kotlin.Long
import kotlin.String
import kotlin.collections.List

@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
public data class Account(
    public val id: String,
    public val balance: Long,
    public val opened: Instant?,
    public val fee: BigDecimal?,
    public val fees: List<BigDecimal>,
    public val raw: Any?,
)

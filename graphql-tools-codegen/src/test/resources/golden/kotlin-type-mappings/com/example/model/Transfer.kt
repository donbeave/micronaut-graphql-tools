package com.example.model

import io.micronaut.core.`annotation`.Introspected
import java.time.Instant
import javax.`annotation`.processing.Generated
import kotlin.Long

@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
public data class Transfer(
    public val amount: Long,
    public val at: Instant? = null,
)

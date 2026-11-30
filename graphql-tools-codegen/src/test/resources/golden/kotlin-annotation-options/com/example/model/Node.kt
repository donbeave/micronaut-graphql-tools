package com.example.model

import io.micronaut.core.`annotation`.Introspected
import io.micronaut.core.`annotation`.TypeHint
import java.lang.SuppressWarnings
import javax.`annotation`.processing.Generated
import kotlin.String

@Generated("io.micronaut.graphql.tools.codegen")
@TypeHint(value = [java.lang.String::class, java.lang.Integer::class])
@SuppressWarnings(value = ["n", "unchecked"])
@Introspected
public sealed interface Node {
    @get:SuppressWarnings(value = ["id", "unchecked"])
    public val id: String
}

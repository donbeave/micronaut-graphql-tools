package com.example.model

import graphql.execution.DataFetcherResult
import io.micronaut.core.`annotation`.Introspected
import java.time.Instant
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.String
import kotlin.collections.List

@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
public data class Book(
    override val id: String,
    public val title: DataFetcherResult<String>,
    public val year: DataFetcherResult<Int>,
    public val subtitle: DataFetcherResult<String?>,
    public val added: DataFetcherResult<Instant?>,
    public val reviews: List<DataFetcherResult<Review>>,
    public val notes: List<DataFetcherResult<String?>>?,
) : Node

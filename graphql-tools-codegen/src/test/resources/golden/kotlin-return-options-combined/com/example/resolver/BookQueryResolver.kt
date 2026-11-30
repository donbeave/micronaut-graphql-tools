package com.example.resolver

import com.example.model.Book
import graphql.execution.DataFetcherResult
import graphql.schema.DataFetchingEnvironment
import io.micronaut.graphql.tools.resolver.QueryResolver
import java.util.Optional
import java.util.concurrent.CompletionStage
import javax.`annotation`.processing.Generated
import kotlin.Exception
import kotlin.String
import kotlin.jvm.JvmSuppressWildcards
import kotlin.jvm.Throws

/**
 * The resolver contract of the field Query.book.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface BookQueryResolver : QueryResolver {
    @Throws(Exception::class)
    public fun book(id: String, environment: DataFetchingEnvironment): CompletionStage<DataFetcherResult<Optional<Book>>>
}

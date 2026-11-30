package com.example.resolver

import com.example.model.Book
import com.example.model.Review
import graphql.execution.DataFetcherResult
import graphql.schema.DataFetchingEnvironment
import io.micronaut.graphql.tools.resolver.TypeResolver
import java.util.Optional
import java.util.concurrent.CompletionStage
import javax.`annotation`.processing.Generated
import kotlin.Exception
import kotlin.Int
import kotlin.String
import kotlin.collections.List
import kotlin.jvm.JvmSuppressWildcards
import kotlin.jvm.Throws

/**
 * The resolver contract of the type Book.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface BookResolver : TypeResolver<Book> {
    @Throws(Exception::class)
    public fun reviews(
        source: Book,
        first: Int?,
        environment: DataFetchingEnvironment,
    ): CompletionStage<DataFetcherResult<List<Review>>>

    @Throws(Exception::class)
    public fun editors(
        source: Book,
        first: Int?,
        environment: DataFetchingEnvironment,
    ): CompletionStage<Optional<List<String?>>>

    @Throws(Exception::class)
    public fun rating(
        source: Book,
        scale: Int,
        environment: DataFetchingEnvironment,
    ): CompletionStage<Optional<Int>>
}

package com.example.resolver

import com.example.model.Book
import com.example.model.Review
import io.micronaut.graphql.tools.resolver.TypeResolver
import java.util.concurrent.CompletionStage
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.String
import kotlin.collections.List
import kotlin.jvm.JvmSuppressWildcards

/**
 * The resolver contract of the type Book.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@JvmSuppressWildcards
public interface BookResolver : TypeResolver<Book> {
    public fun reviews(source: Book, first: Int?): CompletionStage<List<Review>>

    public fun editors(source: Book, first: Int?): CompletionStage<List<String?>?>

    public fun rating(source: Book, scale: Int): CompletionStage<Int?>
}

package com.example.resolver

import com.example.model.Book
import com.example.model.Review
import io.micronaut.graphql.tools.resolver.TypeResolver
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
    public fun reviews(source: Book, first: Int?): List<Review>

    @Throws(Exception::class)
    public fun editors(source: Book, first: Int?): List<String?>?

    @Throws(Exception::class)
    public fun rating(source: Book, scale: Int): Int?
}

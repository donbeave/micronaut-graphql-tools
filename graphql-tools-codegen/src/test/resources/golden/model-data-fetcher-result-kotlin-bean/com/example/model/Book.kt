package com.example.model

import graphql.execution.DataFetcherResult
import io.micronaut.core.`annotation`.Introspected
import java.time.Instant
import java.util.Objects
import javax.`annotation`.processing.Generated
import kotlin.Any
import kotlin.Boolean
import kotlin.Int
import kotlin.String
import kotlin.collections.List

@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
public class Book : Node {
    override lateinit var id: String

    public lateinit var title: DataFetcherResult<String>

    public lateinit var year: DataFetcherResult<Int>

    public lateinit var subtitle: DataFetcherResult<String?>

    public lateinit var added: DataFetcherResult<Instant?>

    public lateinit var reviews: List<DataFetcherResult<Review>>

    public var notes: List<DataFetcherResult<String?>>? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is Book) {
            return false
        }
        return Objects.equals(this.id, other.id) && Objects.equals(this.title, other.title) && Objects.equals(this.year, other.year) && Objects.equals(this.subtitle, other.subtitle) && Objects.equals(this.added, other.added) && Objects.equals(this.reviews, other.reviews) && Objects.equals(this.notes, other.notes)
    }

    override fun hashCode(): Int {
        return Objects.hash(id, title, year, subtitle, added, reviews, notes)
    }

    override fun toString(): String {
        return "Book{" + "id=" + id + ", title=" + title + ", year=" + year + ", subtitle=" + subtitle + ", added=" + added + ", reviews=" + reviews + ", notes=" + notes + "}"
    }
}

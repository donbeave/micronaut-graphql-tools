/*
 * Copyright 2021-2026 original authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package example.library

import example.generated.model.Author
import example.generated.model.Book
import example.generated.model.Genre
import example.generated.model.Review
import jakarta.inject.Singleton
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

@Singleton
class Library {

    private val authors = ConcurrentHashMap<String, Author>()
    private val books = CopyOnWriteArrayList<Book>()
    private val reviews = ConcurrentHashMap<String, List<Review>>()

    init {
        val ada = Author("a1", "Ada", Instant.parse("1815-12-10T00:00:00Z"))
        val carl = Author("a2", "Carl", null)
        authors[ada.id] = ada
        authors[carl.id] = carl
        books.add(Book("b1", "Engines", "A history", Genre.HISTORY, ada, 1843))
        books.add(Book("b2", "Cosmos", null, Genre.SCIENCE, carl, 1980))
        reviews["b1"] = listOf(Review("r1", 5, "Superb"), Review("r2", 3, null), Review("r3", 4, "Solid"))
    }

    fun books(): List<Book> = books.toList()

    fun book(id: String): Book? = books.firstOrNull { it.id == id }

    fun author(id: String): Author? = authors[id]

    fun authors(): List<Author> = authors.values.toList()

    fun reviews(bookId: String): List<Review> = reviews[bookId] ?: emptyList()

    fun allReviews(): List<Review> = reviews.values.flatten()

    fun add(book: Book): Book {
        books.add(book)
        return book
    }

    fun replace(book: Book): Book {
        books.replaceAll { if (it.id == book.id) book else it }
        return book
    }

    companion object {
        val STARTED: Instant = Instant.parse("2024-01-02T03:04:05Z")
    }
}

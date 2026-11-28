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
package example.graphql.query

import example.data.Book
import example.data.BookRepository
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import jakarta.inject.Singleton

/**
 * The argument `limit` has the default 3 in the schema: a request that leaves it out gets three books, and one that sends
 * `null` gets all of them.
 */
@Singleton
@GraphQLRootResolver
open class RecentBooksQuery(private val bookRepository: BookRepository) {

    open fun recentBooks(limit: Int?): List<Book> {
        val books = bookRepository.findAll()
        return if (limit == null) books else books.subList(0, minOf(limit, books.size))
    }
}

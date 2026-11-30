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

import example.generated.model.Book
import example.generated.model.BookInput
import example.generated.model.BookPatch
import example.generated.model.Review
import example.generated.resolver.AddBookMutationResolver
import example.generated.resolver.BookAddedSubscriptionResolver
import example.generated.resolver.BookResolver
import example.generated.resolver.PatchBookMutationResolver
import jakarta.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

@Singleton
class BookFields(private val library: Library) : BookResolver {

    override suspend fun summary(source: Book): String = "${source.title} (${source.year}) by ${source.author.name}"

    override suspend fun reviews(source: Book, first: Int?): List<Review> {
        val all = library.reviews(source.id)
        return if (first == null) all else all.take(first)
    }
}

@Singleton
class BookAdded : BookAddedSubscriptionResolver {

    private val shared = MutableSharedFlow<Book>(extraBufferCapacity = 16)

    fun publish(book: Book) {
        shared.tryEmit(book)
    }

    override fun bookAdded(): Flow<Book> = shared.asSharedFlow()
}

@Singleton
class AddBook(private val library: Library, private val added: BookAdded) : AddBookMutationResolver {

    override suspend fun addBook(input: BookInput): Book {
        val book = library.add(
            Book("b" + (library.books().size + 1), input.title, input.subtitle.value, input.genre,
                library.author(input.authorId)!!, input.year)
        )
        added.publish(book)
        return book
    }
}

@Singleton
class PatchBook(private val library: Library) : PatchBookMutationResolver {

    override suspend fun patchBook(id: String, patch: BookPatch): Book? {
        val book = library.book(id) ?: return null
        return library.replace(
            Book(book.id, patch.title.orElse(book.title)!!, if (patch.subtitle.isOmitted) book.subtitle else patch.subtitle.value,
                book.genre, book.author, patch.year.orElse(book.year)!!)
        )
    }
}

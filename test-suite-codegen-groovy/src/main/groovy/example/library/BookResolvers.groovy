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
import groovy.transform.CompileStatic
import io.micronaut.core.annotation.Nullable
import jakarta.inject.Singleton
import org.reactivestreams.Publisher
import reactor.core.publisher.Flux
import reactor.core.publisher.Sinks

@CompileStatic
class BookResolvers {

    private BookResolvers() {
    }

    @Singleton
    static class BookFields implements BookResolver {
        private final Library library

        BookFields(Library library) {
            this.library = library
        }

        @Override
        String summary(Book source) {
            "${source.title} (${source.year}) by ${source.author.name}"
        }

        @Override
        List<Review> reviews(Book source, @Nullable Integer first) {
            List<Review> all = library.reviews(source.id)
            first == null ? all : all.take(first)
        }
    }

    @Singleton
    static class BookAdded implements BookAddedSubscriptionResolver {
        private final Sinks.Many<Book> sink = Sinks.many().multicast().directBestEffort()

        void publish(Book book) {
            sink.tryEmitNext(book)
        }

        @Override
        Publisher<Book> bookAdded() {
            sink.asFlux()
        }
    }

    @Singleton
    static class AddBook implements AddBookMutationResolver {
        private final Library library
        private final BookAdded added

        AddBook(Library library, BookAdded added) {
            this.library = library
            this.added = added
        }

        @Override
        Book addBook(BookInput input) {
            Book book = library.add(new Book('b' + (library.books().size() + 1), input.title, input.subtitle.orElse(null),
                    input.genre, library.author(input.authorId), input.year))
            added.publish(book)
            book
        }
    }

    @Singleton
    static class PatchBook implements PatchBookMutationResolver {
        private final Library library

        PatchBook(Library library) {
            this.library = library
        }

        @Override
        @Nullable Book patchBook(String id, BookPatch patch) {
            Book book = library.book(id)
            if (book == null) {
                return null
            }
            library.replace(new Book(book.id,
                    patch.title.orElse(book.title),
                    patch.subtitle.omitted ? book.subtitle : patch.subtitle.value,
                    book.genre, book.author, patch.year.orElse(book.year)))
        }
    }
}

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
package example.library;

import example.generated.model.Book;
import example.generated.model.BookInput;
import example.generated.model.BookPatch;
import example.generated.model.Review;
import example.generated.resolver.AddBookMutationResolver;
import example.generated.resolver.BookAddedSubscriptionResolver;
import example.generated.resolver.BookResolver;
import example.generated.resolver.PatchBookMutationResolver;
import io.micronaut.core.annotation.Nullable;
import jakarta.inject.Singleton;
import org.reactivestreams.Publisher;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.List;

public final class BookResolvers {

    private BookResolvers() {
    }

    @Singleton
    public record BookFields(Library library) implements BookResolver {
        @Override
        public String summary(Book source) {
            return source.getTitle() + " (" + source.getYear() + ") by " + source.getAuthor().getName();
        }

        @Override
        public List<Review> reviews(Book source, @Nullable Integer first) {
            List<Review> all = library.reviews(source.getId());
            return first == null ? all : all.stream().limit(first).toList();
        }
    }

    @Singleton
    public static final class BookAdded implements BookAddedSubscriptionResolver {
        private final Sinks.Many<Book> sink = Sinks.many().multicast().directBestEffort();

        void publish(Book book) {
            sink.tryEmitNext(book);
        }

        @Override
        public Publisher<Book> bookAdded() {
            return sink.asFlux();
        }
    }

    @Singleton
    public record AddBook(Library library, BookAdded added) implements AddBookMutationResolver {
        @Override
        public Book addBook(BookInput input) {
            Book book = library.add(Library.book("b" + (library.books().size() + 1), input.title(), input.subtitle().orElse(null),
                    input.genre(), library.author(input.authorId()).orElseThrow(), input.year()));
            added.publish(book);
            return book;
        }
    }

    @Singleton
    public record PatchBook(Library library) implements PatchBookMutationResolver {
        @Override
        public @Nullable Book patchBook(String id, BookPatch patch) {
            return library.book(id).map(book -> library.replace(Library.book(book.getId(),
                    patch.title().orElse(book.getTitle()),
                    patch.subtitle().isOmitted() ? book.getSubtitle() : patch.subtitle().getValue(),
                    book.getGenre(), book.getAuthor(), patch.year().orElse(book.getYear())))).orElse(null);
        }
    }
}

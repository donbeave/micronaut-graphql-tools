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
import example.generated.model.Genre;
import example.generated.resolver.BookQueryResolver;
import example.generated.resolver.BooksQueryResolver;
import io.micronaut.core.annotation.Nullable;
import jakarta.inject.Singleton;

import java.util.List;

// tag::resolvers[]
// Each class only implements a generated contract: the library finds it, and the build checks it against the schema.
public final class Resolvers {

    private Resolvers() {
    }

    @Singleton
    public static final class BookQuery implements BookQueryResolver {
        @Override
        public @Nullable Book book(String id) {
            return new Book(id, "Title " + id, Genre.FICTION);
        }
    }

    @Singleton
    public static final class BooksQuery implements BooksQueryResolver {
        @Override
        public List<Book> books() {
            return List.of(new Book("1", "First", Genre.POETRY));
        }
    }
}
// end::resolvers[]

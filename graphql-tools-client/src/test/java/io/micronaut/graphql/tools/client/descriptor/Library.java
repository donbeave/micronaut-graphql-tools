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
package io.micronaut.graphql.tools.client.descriptor;

import io.micronaut.core.annotation.Nullable;
import io.micronaut.core.type.Argument;
import io.micronaut.graphql.tools.client.OperationDescriptor;
import io.micronaut.graphql.tools.client.OperationType;
import io.micronaut.serde.annotation.Serdeable;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Operation descriptors of a library schema, written by hand in the shape that the code generator emits for the client models.
 */
public final class Library {

    private Library() {
    }

    /** The genres of the books in the library schema. */
    @Serdeable
    public enum Genre {
        NOVEL, POETRY, UNKNOWN__
    }

    /**
     * A book as the library schema returns it.
     *
     * @param id the id
     * @param title the title
     * @param genre the genre
     * @param tags the tags
     */
    @Serdeable
    public record Book(String id, String title, Genre genre, @Nullable List<String> tags) {
    }

    /**
     * The input that adds a book.
     *
     * @param title the title
     * @param genre the genre
     */
    @Serdeable
    public record BookInput(String title, Genre genre) {
    }

    /**
     * The variables of the FindBook query.
     *
     * @param id the id
     */
    @Serdeable
    public record FindBookVariables(String id) {
    }

    /**
     * The variables of the AddBook mutation.
     *
     * @param input the input
     * @param dryRun the dry run
     */
    @Serdeable
    public record AddBookVariables(BookInput input, @Nullable Boolean dryRun) {
    }

    /**
     * The variables of the operations that take none.
     *
     */
    @Serdeable
    public record SummaryVariables() {
    }

    /**
     * The shelf summary that the ShelfSummary query returns.
     *
     * @param books the books
     * @param latest the latest
     */
    @Serdeable
    public record Summary(Integer books, @Nullable Book latest) {
    }

    /** The descriptor of the FindBook query. */
    public static final class FindBook implements OperationDescriptor<FindBookVariables, Book> {
        public static final String NAME = "FindBook";
        public static final String DOCUMENT = "query FindBook($id:ID!){book(id:$id){id title genre tags}}";
        public static final String HASH = "1111111111111111111111111111111111111111111111111111111111111111";
        public static final OperationType TYPE = OperationType.QUERY;
        public static final String FIELD = "book";
        public static final Argument<Book> RESULT = Argument.of(Book.class);
        public static final Argument<Map<String, Book>> DATA = Argument.mapOf(Argument.STRING, RESULT);

        private final FindBookVariables variables;

        public FindBook(FindBookVariables variables) {
            this.variables = Objects.requireNonNull(variables, "variables");
        }

        @Override
        public FindBookVariables getVariables() {
            return variables;
        }

        @Override
        public String getName() {
            return NAME;
        }

        @Override
        public String getDocument() {
            return DOCUMENT;
        }

        @Override
        public String getHash() {
            return HASH;
        }

        @Override
        public OperationType getKind() {
            return TYPE;
        }

        @Override
        public Argument<Book> getResultType() {
            return RESULT;
        }

        @Override
        public @Nullable String getRootField() {
            return FIELD;
        }
    }

    /** The descriptor of the AddBook mutation. */
    public static final class AddBook implements OperationDescriptor<AddBookVariables, Book> {
        public static final String NAME = "AddBook";
        public static final String DOCUMENT = "mutation AddBook($input:BookInput!,$dryRun:Boolean=false){addBook(input:$input,dryRun:$dryRun){id title genre tags}}";
        public static final String HASH = "2222222222222222222222222222222222222222222222222222222222222222";
        public static final OperationType TYPE = OperationType.MUTATION;
        public static final String FIELD = "addBook";
        public static final Argument<Book> RESULT = Argument.of(Book.class);

        private final AddBookVariables variables;

        public AddBook(AddBookVariables variables) {
            this.variables = Objects.requireNonNull(variables, "variables");
        }

        @Override
        public AddBookVariables getVariables() {
            return variables;
        }

        @Override
        public String getName() {
            return NAME;
        }

        @Override
        public String getDocument() {
            return DOCUMENT;
        }

        @Override
        public String getHash() {
            return HASH;
        }

        @Override
        public OperationType getKind() {
            return TYPE;
        }

        @Override
        public Argument<Book> getResultType() {
            return RESULT;
        }

        @Override
        public @Nullable String getRootField() {
            return FIELD;
        }
    }

    /** The descriptor of the BookAdded subscription. */
    public static final class BookAdded implements OperationDescriptor<SummaryVariables, Book> {
        public static final String NAME = "BookAdded";
        public static final String DOCUMENT = "subscription BookAdded{bookAdded{id title genre tags}}";
        public static final String HASH = "3333333333333333333333333333333333333333333333333333333333333333";
        public static final OperationType TYPE = OperationType.SUBSCRIPTION;
        public static final String FIELD = "bookAdded";
        public static final Argument<Book> RESULT = Argument.of(Book.class);

        @Override
        public SummaryVariables getVariables() {
            return new SummaryVariables();
        }

        @Override
        public String getName() {
            return NAME;
        }

        @Override
        public String getDocument() {
            return DOCUMENT;
        }

        @Override
        public String getHash() {
            return HASH;
        }

        @Override
        public OperationType getKind() {
            return TYPE;
        }

        @Override
        public Argument<Book> getResultType() {
            return RESULT;
        }

        @Override
        public @Nullable String getRootField() {
            return FIELD;
        }
    }

    /** The descriptor of the ShelfSummary query. */
    public static final class ShelfSummary implements OperationDescriptor<SummaryVariables, Summary> {
        public static final String NAME = "ShelfSummary";
        public static final String DOCUMENT = "query ShelfSummary{books:bookCount latest:latestBook{id title genre tags}}";
        public static final String HASH = "4444444444444444444444444444444444444444444444444444444444444444";
        public static final OperationType TYPE = OperationType.QUERY;
        public static final Argument<Summary> RESULT = Argument.of(Summary.class);

        @Override
        public SummaryVariables getVariables() {
            return new SummaryVariables();
        }

        @Override
        public String getName() {
            return NAME;
        }

        @Override
        public String getDocument() {
            return DOCUMENT;
        }

        @Override
        public String getHash() {
            return HASH;
        }

        @Override
        public OperationType getKind() {
            return TYPE;
        }

        @Override
        public Argument<Summary> getResultType() {
            return RESULT;
        }

        @Override
        public @Nullable String getRootField() {
            return null;
        }
    }
}

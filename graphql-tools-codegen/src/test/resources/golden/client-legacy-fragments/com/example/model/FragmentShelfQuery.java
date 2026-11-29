package com.example.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.micronaut.core.type.Argument;
import io.micronaut.graphql.tools.client.OperationDescriptor;
import io.micronaut.graphql.tools.client.OperationType;
import io.micronaut.json.JsonMapper;
import io.micronaut.json.tree.JsonNode;
import io.micronaut.serde.Decoder;
import io.micronaut.serde.Deserializer;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.inject.Singleton;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import javax.annotation.processing.Generated;
import org.jspecify.annotations.Nullable;

/**
 * The request of the query {@code FragmentShelf}: its document, its variables and the types of its result. It sends nothing.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public final class FragmentShelfQuery implements OperationDescriptor<FragmentShelfQuery.Variables, FragmentShelfQuery.Data> {
    /**
     * The name of the operation.
     */
    public static final String NAME = "FragmentShelf";

    /**
     * The document that is sent: the operation and the fragments it uses, with the field {@code __typename} added where a result needs it.
     */
    public static final String DOCUMENT = "query FragmentShelf{__typename shelf{__typename name books{__typename ...BookTitle}featured{__typename ...BookTitle ...BookAuthor}}} fragment BookAuthor on Book {author{__typename name}} fragment BookTitle on Book {title genre}";

    /**
     * The SHA-256 of the UTF-8 bytes of the document, as 64 hexadecimal digits.
     */
    public static final String HASH = "1a2e454c8a862736f8a011b42577b1c0a600a13db852af2a48cbde3b4d9b96cb";

    /**
     * The kind of the operation.
     */
    public static final OperationType TYPE = OperationType.QUERY;

    /**
     * The type of the payload: the value of the root field when the operation selects one, and the {@code data} object otherwise.
     */
    public static final Argument<Data> RESULT = Argument.of(Data.class);

    /**
     * The type that the {@code data} object of the response is read as.
     */
    public static final Argument<Data> DATA = RESULT;

    private final Variables variables;

    public FragmentShelfQuery(Variables variables) {
        this.variables = Objects.requireNonNull(variables, "variables");
    }

    public FragmentShelfQuery() {
        this(new Variables());
    }

    /**
     * The variables of this request.
     */
    @Override
    public Variables getVariables() {
        return variables;
    }

    /**
     * The name of the operation.
     */
    @Override
    public String getName() {
        return NAME;
    }

    /**
     * The document of the operation.
     */
    @Override
    public String getDocument() {
        return DOCUMENT;
    }

    /**
     * The hash of the document.
     */
    @Override
    public String getHash() {
        return HASH;
    }

    /**
     * The kind of the operation.
     */
    @Override
    public OperationType getKind() {
        return TYPE;
    }

    /**
     * The type of the result.
     */
    @Override
    public Argument<Data> getResultType() {
        return RESULT;
    }

    /**
     * The response key of the one root field that the operation selects, or null when it selects more than one.
     */
    @Override
    public @Nullable String getRootField() {
        return null;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof FragmentShelfQuery that && variables.equals(that.variables);
    }

    @Override
    public int hashCode() {
        return variables.hashCode();
    }

    @Override
    public String toString() {
        return NAME + variables;
    }

    /**
     * Returns a new builder, which leaves every position that may be left out omitted.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * The builder of {@link FragmentShelfQuery}: reusable and not thread-safe, and {@code build()} does not reset it.
     */
    public static final class Builder {
        private Builder() {
        }

        /**
         * Builds the value.
         *
         * @return the value
         * @throws IllegalStateException when a required position was not set, or was set to null
         */
        public FragmentShelfQuery build() {
            return new FragmentShelfQuery(new Variables());
        }
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Data(
            String __typename,
            Shelf shelf
    ) {
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Shelf(
            String __typename,
            String name,
            List<Book> books,
            @Nullable Featured featured
    ) {
    }

    /**
     * @param fragments The fragments that the selection spreads, each read from the same object as the selection.
     */
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable.Serializable
    @Serdeable.Deserializable(
            using = Book.Reader.class
    )
    public record Book(
            String __typename,
            String title,
            Genre genre,
            @JsonIgnore Book.Fragments fragments
    ) implements com.example.model.BookTitle {
        @Generated("io.micronaut.graphql.tools.codegen")
        @Serdeable.Deserializable
        record Wire(
                String __typename,
                String title,
                Genre genre
        ) {
        }

        @Singleton
        static final class Reader implements Deserializer<Book> {
            private final JsonMapper mapper;

            Reader(JsonMapper mapper) {
                this.mapper = mapper;
            }

            @Override
            public Book deserialize(Decoder decoder, Deserializer.DecoderContext context, Argument<? super Book> type) throws IOException {
                JsonNode node = decoder.decodeNode();
                Wire wire = mapper.readValueFromTree(node, Argument.of(Wire.class));
                BookTitle bookTitle = mapper.readValueFromTree(node, Argument.of(BookTitle.class));
                return new Book(wire.__typename(), wire.title(), wire.genre(), new Fragments(bookTitle));
            }
        }

        /**
         * The fragments that a selection spreads, each a record that is read from the same object as the selection.
         */
        @Generated("io.micronaut.graphql.tools.codegen")
        public record Fragments(
                BookTitle bookTitle
        ) {
        }
    }

    /**
     * @param fragments The fragments that the selection spreads, each read from the same object as the selection.
     */
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable.Serializable
    @Serdeable.Deserializable(
            using = Featured.Reader.class
    )
    public record Featured(
            String __typename,
            String title,
            Genre genre,
            BookAuthorAuthor author,
            @JsonIgnore Featured.Fragments fragments
    ) implements com.example.model.BookTitle, com.example.model.BookAuthor {
        @Generated("io.micronaut.graphql.tools.codegen")
        @Serdeable.Deserializable
        record Wire(
                String __typename,
                String title,
                Genre genre,
                BookAuthorAuthor author
        ) {
        }

        @Singleton
        static final class Reader implements Deserializer<Featured> {
            private final JsonMapper mapper;

            Reader(JsonMapper mapper) {
                this.mapper = mapper;
            }

            @Override
            public Featured deserialize(Decoder decoder, Deserializer.DecoderContext context, Argument<? super Featured> type) throws IOException {
                JsonNode node = decoder.decodeNode();
                Wire wire = mapper.readValueFromTree(node, Argument.of(Wire.class));
                BookTitle bookTitle = mapper.readValueFromTree(node, Argument.of(BookTitle.class));
                BookAuthor bookAuthor = mapper.readValueFromTree(node, Argument.of(BookAuthor.class));
                return new Featured(wire.__typename(), wire.title(), wire.genre(), wire.author(), new Fragments(bookTitle, bookAuthor));
            }
        }

        /**
         * The fragments that a selection spreads, each a record that is read from the same object as the selection.
         */
        @Generated("io.micronaut.graphql.tools.codegen")
        public record Fragments(
                BookTitle bookTitle,
                BookAuthor bookAuthor
        ) {
        }
    }

    /**
     * A fragment as the selections that spread it read it.
     */
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    @JsonIgnoreProperties(
            ignoreUnknown = true
    )
    public record BookTitle(
            String title,
            Genre genre
    ) implements com.example.model.BookTitle {
    }

    /**
     * A fragment as the selections that spread it read it.
     */
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    @JsonIgnoreProperties(
            ignoreUnknown = true
    )
    public record BookAuthor(
            BookAuthorAuthor author
    ) implements com.example.model.BookAuthor {
    }

    /**
     * The variables of the operation {@code FragmentShelf}.
     */
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Variables() {
    }
}

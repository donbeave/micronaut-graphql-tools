package com.example.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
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
import java.util.Objects;
import javax.annotation.processing.Generated;
import org.jspecify.annotations.Nullable;

/**
 * The request of the query {@code FragmentBookTwo}: its document, its variables and the types of its result. It sends nothing.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public final class FragmentBookTwoQuery implements OperationDescriptor<FragmentBookTwoQuery.Variables, FragmentBookTwoQuery.Data> {
    /**
     * The name of the operation.
     */
    public static final String NAME = "FragmentBookTwo";

    /**
     * The document that is sent: the operation and the fragments it uses, with the field {@code __typename} added where a result needs it.
     */
    public static final String DOCUMENT = "query FragmentBookTwo($id:ID!){__typename book(id:$id){__typename id title ...BookTitle ...BookAuthor}} fragment BookAuthor on Book {author{__typename name}} fragment BookTitle on Book {title genre}";

    /**
     * The SHA-256 of the UTF-8 bytes of the document, as 64 hexadecimal digits.
     */
    public static final String HASH = "caf0aa3f65ed575cb8697c5bad95187c4868fbcd79561647756dbe6b2e1783a2";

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

    public FragmentBookTwoQuery(Variables variables) {
        this.variables = Objects.requireNonNull(variables, "variables");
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
        return this == other || other instanceof FragmentBookTwoQuery that && variables.equals(that.variables);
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
     * The builder of {@link FragmentBookTwoQuery}: reusable and not thread-safe, and {@code build()} does not reset it.
     */
    public static final class Builder {
        private String id;

        private Builder() {
        }

        /**
         * Sets the value of the required position {@code id}.
         */
        public Builder id(String id) {
            this.id = id;
            return this;
        }

        /**
         * Builds the value.
         *
         * @return the value
         * @throws IllegalStateException when a required position was not set, or was set to null
         */
        public FragmentBookTwoQuery build() {
            if (id == null) {
                throw new IllegalStateException("The required field FragmentBookTwoQuery.id is not set, or is null");
            }
            return new FragmentBookTwoQuery(new Variables(id));
        }
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Data(
            String __typename,
            @Nullable Book book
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
            String id,
            String title,
            Genre genre,
            BookAuthorAuthor author,
            @JsonIgnore Book.Fragments fragments
    ) implements com.example.model.BookTitle, com.example.model.BookAuthor {
        @Generated("io.micronaut.graphql.tools.codegen")
        @Serdeable.Deserializable
        record Wire(
                String __typename,
                String id,
                String title,
                Genre genre,
                BookAuthorAuthor author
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
                BookAuthor bookAuthor = mapper.readValueFromTree(node, Argument.of(BookAuthor.class));
                return new Book(wire.__typename(), wire.id(), wire.title(), wire.genre(), wire.author(), new Fragments(bookTitle, bookAuthor));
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
     * The variables of the operation {@code FragmentBookTwo}.
     */
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    @JsonInclude(JsonInclude.Include.NON_ABSENT)
    public record Variables(
            String id
    ) {
    }
}

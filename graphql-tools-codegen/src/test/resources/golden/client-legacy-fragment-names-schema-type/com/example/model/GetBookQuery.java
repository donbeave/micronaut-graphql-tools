package com.example.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.micronaut.core.type.Argument;
import io.micronaut.graphql.tools.client.OperationDescriptor;
import io.micronaut.graphql.tools.client.OperationType;
import io.micronaut.graphql.tools.client.internal.FragmentReads;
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
 * The request of the query {@code GetBook}: its document, its variables and the types of its result. It sends nothing.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public final class GetBookQuery implements OperationDescriptor<GetBookQuery.Variables, GetBookQuery.Data> {
    /**
     * The name of the operation.
     */
    public static final String NAME = "GetBook";

    /**
     * The document that is sent: the operation and the fragments it uses, with the field {@code __typename} added where a result needs it.
     */
    public static final String DOCUMENT = "query GetBook($id:ID!){__typename book(id:$id){__typename ...Author details{__typename ...BookDetails}review{__typename ...Review}}} fragment Author on Book {author{__typename name}} fragment BookDetails on BookDetails {title} fragment Review on Review {text}";

    /**
     * The SHA-256 of the UTF-8 bytes of the document, as 64 hexadecimal digits.
     */
    public static final String HASH = "4010ae753c40e301480d94ec7e3998b2b63630cc9eab7d3d9e49d38179e137d6";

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

    public GetBookQuery(Variables variables) {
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
        return this == other || other instanceof GetBookQuery that && variables.equals(that.variables);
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
     * The builder of {@link GetBookQuery}: reusable and not thread-safe, and {@code build()} does not reset it.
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
        public GetBookQuery build() {
            if (id == null) {
                throw new IllegalStateException("The required field GetBookQuery.id is not set, or is null");
            }
            return new GetBookQuery(new Variables(id));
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
            Author. @Nullable Author1 author,
            @Nullable Details details,
            @Nullable Review review,
            @JsonIgnore Book.Fragments fragments
    ) {
        @Generated("io.micronaut.graphql.tools.codegen")
        @Serdeable.Deserializable
        record Wire(
                String __typename,
                Author. @Nullable Author1 author,
                @Nullable Details details,
                @Nullable Review review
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
                return FragmentReads.once(node, Book.class, scope -> read(node, scope));
            }

            private Book read(JsonNode node, FragmentReads.Scope scope) throws IOException {
                Wire wire = mapper.readValueFromTree(node, Argument.of(Wire.class));
                Author fragment0 = scope.spread(() -> mapper.readValueFromTree(node, Argument.of(Author.class)));
                return new Book(wire.__typename(), wire.author(), wire.details(), wire.review(), new Fragments(fragment0));
            }
        }

        /**
         * The fragments that a selection spreads, each a record that is read from the same object as the selection.
         */
        @Generated("io.micronaut.graphql.tools.codegen")
        public record Fragments(
                Author author
        ) {
        }
    }

    /**
     * @param fragments The fragments that the selection spreads, each read from the same object as the selection.
     */
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable.Serializable
    @Serdeable.Deserializable(
            using = Details.Reader.class
    )
    public record Details(
            String __typename,
            String title,
            @JsonIgnore Details.Fragments fragments
    ) {
        @Generated("io.micronaut.graphql.tools.codegen")
        @Serdeable.Deserializable
        record Wire(
                String __typename,
                String title
        ) {
        }

        @Singleton
        static final class Reader implements Deserializer<Details> {
            private final JsonMapper mapper;

            Reader(JsonMapper mapper) {
                this.mapper = mapper;
            }

            @Override
            public Details deserialize(Decoder decoder, Deserializer.DecoderContext context, Argument<? super Details> type) throws IOException {
                JsonNode node = decoder.decodeNode();
                return FragmentReads.once(node, Details.class, scope -> read(node, scope));
            }

            private Details read(JsonNode node, FragmentReads.Scope scope) throws IOException {
                Wire wire = mapper.readValueFromTree(node, Argument.of(Wire.class));
                BookDetails fragment0 = scope.spread(() -> mapper.readValueFromTree(node, Argument.of(BookDetails.class)));
                return new Details(wire.__typename(), wire.title(), new Fragments(fragment0));
            }
        }

        /**
         * The fragments that a selection spreads, each a record that is read from the same object as the selection.
         */
        @Generated("io.micronaut.graphql.tools.codegen")
        public record Fragments(
                BookDetails bookDetails
        ) {
        }
    }

    /**
     * @param fragments The fragments that the selection spreads, each read from the same object as the selection.
     */
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable.Serializable
    @Serdeable.Deserializable(
            using = Review.Reader.class
    )
    public record Review(
            String __typename,
            String text,
            @JsonIgnore Review.Fragments fragments
    ) {
        @Generated("io.micronaut.graphql.tools.codegen")
        @Serdeable.Deserializable
        record Wire(
                String __typename,
                String text
        ) {
        }

        @Singleton
        static final class Reader implements Deserializer<Review> {
            private final JsonMapper mapper;

            Reader(JsonMapper mapper) {
                this.mapper = mapper;
            }

            @Override
            public Review deserialize(Decoder decoder, Deserializer.DecoderContext context, Argument<? super Review> type) throws IOException {
                JsonNode node = decoder.decodeNode();
                return FragmentReads.once(node, Review.class, scope -> read(node, scope));
            }

            private Review read(JsonNode node, FragmentReads.Scope scope) throws IOException {
                Wire wire = mapper.readValueFromTree(node, Argument.of(Wire.class));
                com.example.model.Review fragment0 = scope.spread(() -> mapper.readValueFromTree(node, Argument.of(com.example.model.Review.class)));
                return new Review(wire.__typename(), wire.text(), new Fragments(fragment0));
            }
        }

        /**
         * The fragments that a selection spreads, each a record that is read from the same object as the selection.
         */
        @Generated("io.micronaut.graphql.tools.codegen")
        public record Fragments(
                com.example.model.Review review
        ) {
        }
    }

    /**
     * The variables of the operation {@code GetBook}.
     */
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    @JsonInclude(JsonInclude.Include.NON_ABSENT)
    public record Variables(
            String id
    ) {
    }
}

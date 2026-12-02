package com.example.model;

import com.example.model.fragment.LibraryParts;
import com.fasterxml.jackson.annotation.JsonIgnore;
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
 * The request of the query {@code GetLibrary}: its document, its variables and the types of its result. It sends nothing.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public final class GetLibraryQuery implements OperationDescriptor<GetLibraryQuery.Variables, GetLibraryQuery.Data> {
    /**
     * The name of the operation.
     */
    public static final String NAME = "GetLibrary";

    /**
     * The document that is sent: the operation and the fragments it uses, with the field {@code __typename} added where a result needs it.
     */
    public static final String DOCUMENT = "query GetLibrary{__typename library{__typename ...LibraryParts}} fragment LibraryParts on Library {name featured{__typename ...on Book{pages}}}";

    /**
     * The SHA-256 of the UTF-8 bytes of the document, as 64 hexadecimal digits.
     */
    public static final String HASH = "e5ca22e82d7b0ece84c7661044f8d5980d31d065bebf4fda9a82cfe677d4ff33";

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

    public GetLibraryQuery(Variables variables) {
        this.variables = Objects.requireNonNull(variables, "variables");
    }

    public GetLibraryQuery() {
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
        return this == other || other instanceof GetLibraryQuery that && variables.equals(that.variables);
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
     * The builder of {@link GetLibraryQuery}: reusable and not thread-safe, and {@code build()} does not reset it.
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
        public GetLibraryQuery build() {
            return new GetLibraryQuery(new Variables());
        }
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Data(
            String __typename,
            Library library
    ) {
    }

    /**
     * @param fragments The fragments that the selection spreads, each read from the same object as the selection.
     */
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable.Serializable
    @Serdeable.Deserializable(
            using = Library.Reader.class
    )
    public record Library(
            String __typename,
            String name,
            LibraryParts. @Nullable Featured featured,
            @JsonIgnore Library.Fragments fragments
    ) {
        @Generated("io.micronaut.graphql.tools.codegen")
        @Serdeable.Deserializable
        record Wire(
                String __typename,
                String name,
                LibraryParts. @Nullable Featured featured
        ) {
        }

        @Singleton
        static final class Reader implements Deserializer<Library> {
            private final JsonMapper mapper;

            Reader(JsonMapper mapper) {
                this.mapper = mapper;
            }

            @Override
            public Library deserialize(Decoder decoder, Deserializer.DecoderContext context, Argument<? super Library> type) throws IOException {
                JsonNode node = decoder.decodeNode();
                return FragmentReads.once(node, Library.class, scope -> read(node, scope));
            }

            private Library read(JsonNode node, FragmentReads.Scope scope) throws IOException {
                Wire wire = mapper.readValueFromTree(node, Argument.of(Wire.class));
                LibraryParts fragment0 = scope.spread(() -> mapper.readValueFromTree(node, Argument.of(LibraryParts.class)));
                return new Library(wire.__typename(), wire.name(), wire.featured(), new Fragments(fragment0));
            }
        }

        /**
         * The fragments that a selection spreads, each a record that is read from the same object as the selection.
         */
        @Generated("io.micronaut.graphql.tools.codegen")
        public record Fragments(
                LibraryParts libraryParts
        ) {
        }
    }

    /**
     * The variables of the operation {@code GetLibrary}.
     */
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Variables() {
    }
}

package com.example.model;

import com.example.model.fragment.BookParts;
import com.example.model.type.Genre;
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
 * The request of the query {@code mIxedOperation}: its document, its variables and the types of its result. It sends nothing.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public final class MIxedOperationQuery implements OperationDescriptor<MIxedOperationQuery.Variables, MIxedOperationQuery.Data> {
    /**
     * The name of the operation.
     */
    public static final String NAME = "mIxedOperation";

    /**
     * The document that is sent: the operation and the fragments it uses, with the field {@code __typename} added where a result needs it.
     */
    public static final String DOCUMENT = "query mIxedOperation{__typename mixedCase{__typename ...bookParts}} fragment bookParts on Book {genre}";

    /**
     * The SHA-256 of the UTF-8 bytes of the document, as 64 hexadecimal digits.
     */
    public static final String HASH = "c578bd964dddf2da4a07273085f2e6b7be5461b786656695742e35f149b4b5ef";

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

    public MIxedOperationQuery(Variables variables) {
        this.variables = Objects.requireNonNull(variables, "variables");
    }

    public MIxedOperationQuery() {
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
        return this == other || other instanceof MIxedOperationQuery that && variables.equals(that.variables);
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
     * The builder of {@link MIxedOperationQuery}: reusable and not thread-safe, and {@code build()} does not reset it.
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
        public MIxedOperationQuery build() {
            return new MIxedOperationQuery(new Variables());
        }
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Data(
            String __typename,
            @Nullable MixedCase mixedCase
    ) {
    }

    /**
     * @param fragments The fragments that the selection spreads, each read from the same object as the selection.
     */
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable.Serializable
    @Serdeable.Deserializable(
            using = MixedCase.Reader.class
    )
    public record MixedCase(
            String __typename,
            @Nullable Genre genre,
            @JsonIgnore MixedCase.Fragments fragments
    ) {
        @Generated("io.micronaut.graphql.tools.codegen")
        @Serdeable.Deserializable
        record Wire(
                String __typename,
                @Nullable Genre genre
        ) {
        }

        @Singleton
        static final class Reader implements Deserializer<MixedCase> {
            private final JsonMapper mapper;

            Reader(JsonMapper mapper) {
                this.mapper = mapper;
            }

            @Override
            public MixedCase deserialize(Decoder decoder, Deserializer.DecoderContext context, Argument<? super MixedCase> type) throws IOException {
                JsonNode node = decoder.decodeNode();
                return FragmentReads.once(node, MixedCase.class, scope -> read(node, scope));
            }

            private MixedCase read(JsonNode node, FragmentReads.Scope scope) throws IOException {
                Wire wire = mapper.readValueFromTree(node, Argument.of(Wire.class));
                BookParts fragment0 = scope.spread(() -> mapper.readValueFromTree(node, Argument.of(BookParts.class)));
                return new MixedCase(wire.__typename(), wire.genre(), new Fragments(fragment0));
            }
        }

        /**
         * The fragments that a selection spreads, each a record that is read from the same object as the selection.
         */
        @Generated("io.micronaut.graphql.tools.codegen")
        public record Fragments(
                BookParts bookParts
        ) {
        }
    }

    /**
     * The variables of the operation {@code mIxedOperation}.
     */
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Variables() {
    }
}

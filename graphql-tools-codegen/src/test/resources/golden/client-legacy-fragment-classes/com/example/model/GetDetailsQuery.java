package com.example.model;

import com.example.model.fragment.ShelfDetails;
import com.example.model.fragment.ShelfParts;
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
import java.util.List;
import java.util.Objects;
import javax.annotation.processing.Generated;
import org.jspecify.annotations.Nullable;

/**
 * The request of the query {@code GetDetails}: its document, its variables and the types of its result. It sends nothing.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public final class GetDetailsQuery implements OperationDescriptor<GetDetailsQuery.Variables, GetDetailsQuery.Data> {
    /**
     * The name of the operation.
     */
    public static final String NAME = "GetDetails";

    /**
     * The document that is sent: the operation and the fragments it uses, with the field {@code __typename} added where a result needs it.
     */
    public static final String DOCUMENT = "query GetDetails($id:ID!){__typename shelf(id:$id){__typename ...ShelfDetails}} fragment ItemParts on Item {name next{__typename id}tags{__typename label}} fragment ShelfDetails on Shelf {name ...ShelfParts} fragment ShelfParts on Shelf {id items{__typename id owner{__typename name}...ItemParts}owner{__typename name}nodes{__typename id next{__typename id}}node{__typename id}featured{__typename ...on Item{id ...ItemParts}...on Shelf{name}}}";

    /**
     * The SHA-256 of the UTF-8 bytes of the document, as 64 hexadecimal digits.
     */
    public static final String HASH = "6d078ad9dbabe98b43a4ba464816cd27fe76e5702c7f80b325f6b434c54e881f";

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

    public GetDetailsQuery(Variables variables) {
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
        return this == other || other instanceof GetDetailsQuery that && variables.equals(that.variables);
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
     * The builder of {@link GetDetailsQuery}: reusable and not thread-safe, and {@code build()} does not reset it.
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
        public GetDetailsQuery build() {
            if (id == null) {
                throw new IllegalStateException("The required field GetDetailsQuery.id is not set, or is null");
            }
            return new GetDetailsQuery(new Variables(id));
        }
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Data(
            String __typename,
            @Nullable Shelf shelf
    ) {
    }

    /**
     * @param fragments The fragments that the selection spreads, each read from the same object as the selection.
     */
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable.Serializable
    @Serdeable.Deserializable(
            using = Shelf.Reader.class
    )
    public record Shelf(
            String __typename,
            String name,
            String id,
            List<ShelfParts.Item> items,
            ShelfParts. @Nullable Owner1 owner,
            List<ShelfParts.Node> nodes,
            ShelfParts. @Nullable Node1 node,
            ShelfParts. @Nullable Featured featured,
            @JsonIgnore Shelf.Fragments fragments
    ) {
        @Generated("io.micronaut.graphql.tools.codegen")
        @Serdeable.Deserializable
        record Wire(
                String __typename,
                String name,
                String id,
                List<ShelfParts.Item> items,
                ShelfParts. @Nullable Owner1 owner,
                List<ShelfParts.Node> nodes,
                ShelfParts. @Nullable Node1 node,
                ShelfParts. @Nullable Featured featured
        ) {
        }

        @Singleton
        static final class Reader implements Deserializer<Shelf> {
            private final JsonMapper mapper;

            Reader(JsonMapper mapper) {
                this.mapper = mapper;
            }

            @Override
            public Shelf deserialize(Decoder decoder, Deserializer.DecoderContext context, Argument<? super Shelf> type) throws IOException {
                JsonNode node = decoder.decodeNode();
                return FragmentReads.once(node, scope -> read(node, scope));
            }

            private Shelf read(JsonNode node, FragmentReads.Scope scope) throws IOException {
                Wire wire = mapper.readValueFromTree(node, Argument.of(Wire.class));
                ShelfDetails fragment0 = scope.spread(ShelfDetails.class, () -> mapper.readValueFromTree(node, Argument.of(ShelfDetails.class)));
                return new Shelf(wire.__typename(), wire.name(), wire.id(), wire.items(), wire.owner(), wire.nodes(), wire.node(), wire.featured(), new Fragments(fragment0));
            }
        }

        /**
         * The fragments that a selection spreads, each a record that is read from the same object as the selection.
         */
        @Generated("io.micronaut.graphql.tools.codegen")
        public record Fragments(
                ShelfDetails shelfDetails
        ) {
        }
    }

    /**
     * The variables of the operation {@code GetDetails}.
     */
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    @JsonInclude(JsonInclude.Include.NON_ABSENT)
    public record Variables(
            String id
    ) {
    }
}

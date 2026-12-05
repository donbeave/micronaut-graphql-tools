package com.example.model;

import com.example.model.fragment.Aliased;
import com.example.model.fragment.RepeatedOwners;
import com.example.model.fragment.ShelfBasics;
import com.example.model.fragment.Wrapper;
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
 * The request of the query {@code GetRepeats}: its document, its variables and the types of its result. It sends nothing.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public final class GetRepeatsQuery implements OperationDescriptor<GetRepeatsQuery.Variables, GetRepeatsQuery.Data> {
    /**
     * The name of the operation.
     */
    public static final String NAME = "GetRepeats";

    /**
     * The document that is sent: the operation and the fragments it uses, with the field {@code __typename} added where a result needs it.
     */
    public static final String DOCUMENT = "query GetRepeats($id:ID!){__typename shelf(id:$id){__typename ...RepeatedOwners ...Aliased ...Owner ...Item ...Wrapper ...shelfBasics}} fragment Aliased on Shelf {first:items{__typename id}second:items{__typename id}node{__typename id}nodes{__typename id}} fragment Item on Shelf {items{__typename id}} fragment Owner on Shelf {owner{__typename name}items{__typename owner{__typename name}}} fragment RepeatedOwners on Shelf {owner{__typename name}items{__typename owner{__typename name}tags{__typename label owner{__typename name}}}nodes{__typename owner{__typename name}}lead:owner{__typename name}} fragment Wrapper on Shelf {...Aliased ...Item items{__typename name}} fragment shelfBasics on Shelf {id}";

    /**
     * The SHA-256 of the UTF-8 bytes of the document, as 64 hexadecimal digits.
     */
    public static final String HASH = "15fd2ce04c27974c26fd291b271809b9161e772ef48251d0b77cbd457f7f5bab";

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

    public GetRepeatsQuery(Variables variables) {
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
        return this == other || other instanceof GetRepeatsQuery that && variables.equals(that.variables);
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
     * The builder of {@link GetRepeatsQuery}: reusable and not thread-safe, and {@code build()} does not reset it.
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
        public GetRepeatsQuery build() {
            if (id == null) {
                throw new IllegalStateException("The required field GetRepeatsQuery.id is not set, or is null");
            }
            return new GetRepeatsQuery(new Variables(id));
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
            @Nullable Owner owner,
            List<Item> items,
            List<Node> nodes,
            @Nullable Lead lead,
            List<First> first,
            List<Second> second,
            @Nullable Node1 node,
            String id,
            @JsonIgnore Shelf.Fragments fragments
    ) {
        @Generated("io.micronaut.graphql.tools.codegen")
        @Serdeable.Deserializable
        record Wire(
                String __typename,
                @Nullable Owner owner,
                List<Item> items,
                List<Node> nodes,
                @Nullable Lead lead,
                List<First> first,
                List<Second> second,
                @Nullable Node1 node,
                String id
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
                RepeatedOwners fragment0 = scope.value(RepeatedOwners.class, () -> mapper.readValueFromTree(node, Argument.of(RepeatedOwners.class)));
                Aliased fragment1 = scope.value(Aliased.class, () -> mapper.readValueFromTree(node, Argument.of(Aliased.class)));
                com.example.model.fragment.Owner fragment2 = scope.value(com.example.model.fragment.Owner.class, () -> mapper.readValueFromTree(node, Argument.of(com.example.model.fragment.Owner.class)));
                com.example.model.fragment.Item fragment3 = scope.value(com.example.model.fragment.Item.class, () -> mapper.readValueFromTree(node, Argument.of(com.example.model.fragment.Item.class)));
                Wrapper fragment4 = scope.spread(Wrapper.class, () -> mapper.readValueFromTree(node, Argument.of(Wrapper.class)));
                ShelfBasics fragment5 = scope.value(ShelfBasics.class, () -> mapper.readValueFromTree(node, Argument.of(ShelfBasics.class)));
                return new Shelf(wire.__typename(), wire.owner(), wire.items(), wire.nodes(), wire.lead(), wire.first(), wire.second(), wire.node(), wire.id(), new Fragments(fragment0, fragment1, fragment2, fragment3, fragment4, fragment5));
            }
        }

        /**
         * The fragments that a selection spreads, each a record that is read from the same object as the selection.
         */
        @Generated("io.micronaut.graphql.tools.codegen")
        public record Fragments(
                RepeatedOwners repeatedOwners,
                Aliased aliased,
                com.example.model.fragment.Owner owner,
                com.example.model.fragment.Item item,
                Wrapper wrapper,
                ShelfBasics shelfBasics
        ) {
        }
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Owner(
            String __typename,
            String name
    ) {
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Item(
            String __typename,
            @Nullable Owner1 owner,
            List<Tag> tags,
            String id,
            String name
    ) {
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Owner1(
            String __typename,
            String name
    ) {
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Tag(
            String __typename,
            String label,
            @Nullable Owner2 owner
    ) {
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Owner2(
            String __typename,
            String name
    ) {
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Node(
            String __typename,
            @Nullable Owner3 owner,
            String id
    ) {
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Owner3(
            String __typename,
            String name
    ) {
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Lead(
            String __typename,
            String name
    ) {
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record First(
            String __typename,
            String id
    ) {
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Second(
            String __typename,
            String id
    ) {
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Node1(
            String __typename,
            String id
    ) {
    }

    /**
     * The variables of the operation {@code GetRepeats}.
     */
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    @JsonInclude(JsonInclude.Include.NON_ABSENT)
    public record Variables(
            String id
    ) {
    }
}

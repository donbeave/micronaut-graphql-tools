package com.example.model.fragment;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.micronaut.core.type.Argument;
import io.micronaut.graphql.tools.client.internal.FragmentReads;
import io.micronaut.json.JsonMapper;
import io.micronaut.json.tree.JsonNode;
import io.micronaut.serde.Decoder;
import io.micronaut.serde.Deserializer;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.inject.Singleton;
import java.io.IOException;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jspecify.annotations.Nullable;

/**
 * A fragment, shared by every operation that spreads it: it is read from the object of the selection that spreads it.
 *
 * @param fragments The fragments that the selection spreads, each read from the same object as the selection.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable.Serializable
@Serdeable.Deserializable(
        using = Wrapper.Reader.class
)
@JsonIgnoreProperties(
        ignoreUnknown = true
)
public record Wrapper(
        List<Aliased.First> first,
        List<Aliased.Second> second,
        Aliased. @Nullable Node node,
        List<Aliased.Node1> nodes,
        List<Wrapper.Item> items,
        @JsonIgnore Wrapper.Fragments fragments
) {
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable.Deserializable
    @JsonIgnoreProperties(
            ignoreUnknown = true
    )
    record Wire(
            List<Aliased.First> first,
            List<Aliased.Second> second,
            Aliased. @Nullable Node node,
            List<Aliased.Node1> nodes,
            List<Item> items
    ) {
    }

    @Singleton
    static final class Reader implements Deserializer<Wrapper> {
        private final JsonMapper mapper;

        Reader(JsonMapper mapper) {
            this.mapper = mapper;
        }

        @Override
        public Wrapper deserialize(Decoder decoder, Deserializer.DecoderContext context, Argument<? super Wrapper> type) throws IOException {
            JsonNode node = decoder.decodeNode();
            return FragmentReads.once(node, scope -> read(node, scope));
        }

        private Wrapper read(JsonNode node, FragmentReads.Scope scope) throws IOException {
            Wire wire = mapper.readValueFromTree(node, Argument.of(Wire.class));
            Aliased fragment0 = scope.value(Aliased.class, () -> mapper.readValueFromTree(node, Argument.of(Aliased.class)));
            com.example.model.fragment.Item fragment1 = scope.value(com.example.model.fragment.Item.class, () -> mapper.readValueFromTree(node, Argument.of(com.example.model.fragment.Item.class)));
            return new Wrapper(wire.first(), wire.second(), wire.node(), wire.nodes(), wire.items(), new Fragments(fragment0, fragment1));
        }
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    @JsonIgnoreProperties(
            ignoreUnknown = true
    )
    public record Item(
            String __typename,
            String id,
            String name
    ) {
    }

    /**
     * The fragments that a selection spreads, each a record that is read from the same object as the selection.
     */
    @Generated("io.micronaut.graphql.tools.codegen")
    public record Fragments(
            Aliased aliased,
            com.example.model.fragment.Item item
    ) {
    }
}

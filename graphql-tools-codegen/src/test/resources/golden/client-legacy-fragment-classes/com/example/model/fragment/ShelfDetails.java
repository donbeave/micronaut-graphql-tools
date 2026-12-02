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
        using = ShelfDetails.Reader.class
)
@JsonIgnoreProperties(
        ignoreUnknown = true
)
public record ShelfDetails(
        String name,
        String id,
        List<ShelfParts.Item> items,
        ShelfParts. @Nullable Owner1 owner,
        List<ShelfParts.Node> nodes,
        ShelfParts. @Nullable Node1 node,
        ShelfParts. @Nullable Featured featured,
        @JsonIgnore ShelfDetails.Fragments fragments
) {
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable.Deserializable
    @JsonIgnoreProperties(
            ignoreUnknown = true
    )
    record Wire(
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
    static final class Reader implements Deserializer<ShelfDetails> {
        private final JsonMapper mapper;

        Reader(JsonMapper mapper) {
            this.mapper = mapper;
        }

        @Override
        public ShelfDetails deserialize(Decoder decoder, Deserializer.DecoderContext context, Argument<? super ShelfDetails> type) throws
                IOException {
            JsonNode node = decoder.decodeNode();
            return FragmentReads.once(node, ShelfDetails.class, scope -> read(node, scope));
        }

        private ShelfDetails read(JsonNode node, FragmentReads.Scope scope) throws IOException {
            Wire wire = mapper.readValueFromTree(node, Argument.of(Wire.class));
            ShelfParts fragment0 = scope.spread(() -> mapper.readValueFromTree(node, Argument.of(ShelfParts.class)));
            return new ShelfDetails(wire.name(), wire.id(), wire.items(), wire.owner(), wire.nodes(), wire.node(), wire.featured(), new Fragments(fragment0));
        }
    }

    /**
     * The fragments that a selection spreads, each a record that is read from the same object as the selection.
     */
    @Generated("io.micronaut.graphql.tools.codegen")
    public record Fragments(
            ShelfParts shelfParts
    ) {
    }
}

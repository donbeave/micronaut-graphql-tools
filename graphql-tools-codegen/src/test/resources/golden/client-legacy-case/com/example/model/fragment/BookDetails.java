package com.example.model.fragment;

import com.example.model.type.Genre;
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
        using = BookDetails.Reader.class
)
@JsonIgnoreProperties(
        ignoreUnknown = true
)
public record BookDetails(
        String title,
        @Nullable Genre genre,
        @JsonIgnore BookDetails.Fragments fragments
) {
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable.Deserializable
    @JsonIgnoreProperties(
            ignoreUnknown = true
    )
    record Wire(
            String title,
            @Nullable Genre genre
    ) {
    }

    @Singleton
    static final class Reader implements Deserializer<BookDetails> {
        private final JsonMapper mapper;

        Reader(JsonMapper mapper) {
            this.mapper = mapper;
        }

        @Override
        public BookDetails deserialize(Decoder decoder, Deserializer.DecoderContext context, Argument<? super BookDetails> type) throws IOException {
            JsonNode node = decoder.decodeNode();
            return FragmentReads.once(node, BookDetails.class, scope -> read(node, scope));
        }

        private BookDetails read(JsonNode node, FragmentReads.Scope scope) throws IOException {
            Wire wire = mapper.readValueFromTree(node, Argument.of(Wire.class));
            BookParts fragment0 = scope.spread(() -> mapper.readValueFromTree(node, Argument.of(BookParts.class)));
            return new BookDetails(wire.title(), wire.genre(), new Fragments(fragment0));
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

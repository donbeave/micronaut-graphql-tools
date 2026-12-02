package com.example.model;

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
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
@JsonIgnoreProperties(
        ignoreUnknown = true
)
public record Book(
        Book. @Nullable Details details
) {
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
}

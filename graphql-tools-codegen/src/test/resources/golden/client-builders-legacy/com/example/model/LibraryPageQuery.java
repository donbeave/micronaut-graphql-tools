package com.example.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.micronaut.core.annotation.NonNull;
import io.micronaut.core.type.Argument;
import io.micronaut.graphql.tools.client.InputValue;
import io.micronaut.graphql.tools.client.OperationDescriptor;
import io.micronaut.graphql.tools.client.OperationType;
import io.micronaut.serde.annotation.Serdeable;
import java.util.Objects;
import javax.annotation.processing.Generated;
import org.jspecify.annotations.Nullable;

/**
 * The request of the query {@code LibraryPage}: its document, its variables and the types of its result. It sends nothing.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public final class LibraryPageQuery implements OperationDescriptor<LibraryPageQuery.Variables, LibraryPageQuery.Data> {
    /**
     * The name of the operation.
     */
    public static final String NAME = "LibraryPage";

    /**
     * The document that is sent: the operation and the fragments it uses, with the field {@code __typename} added where a result needs it.
     */
    public static final String DOCUMENT = "query LibraryPage($size:Int,$after:String){__typename page(size:$size,after:$after){__typename size after}}";

    /**
     * The SHA-256 of the UTF-8 bytes of the document, as 64 hexadecimal digits.
     */
    public static final String HASH = "991a6f359a1fb93a9f7a4edc16fbd4a50d3ae2a84a2147fa07a0ac2e0edf1f4e";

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

    public LibraryPageQuery(Variables variables) {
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
        return this == other || other instanceof LibraryPageQuery that && variables.equals(that.variables);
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
     * The builder of {@link LibraryPageQuery}: reusable and not thread-safe, and {@code build()} does not reset it.
     */
    public static final class Builder {
        private InputValue<Integer> size = InputValue.omitted();

        private InputValue<String> after = InputValue.omitted();

        private Builder() {
        }

        /**
         * Sends the value of {@code size}; null sends an explicit null.
         */
        public Builder size(@Nullable Integer size) {
            this.size = InputValue.ofNullable(size);
            return this;
        }

        /**
         * Sets {@code size} to a value, to an explicit null, or back to omitted.
         */
        public Builder sizeInput(InputValue<Integer> size) {
            this.size = Objects.requireNonNull(size, "size");
            return this;
        }

        /**
         * Sends the value of {@code after}; null sends an explicit null.
         */
        public Builder after(@Nullable String after) {
            this.after = InputValue.ofNullable(after);
            return this;
        }

        /**
         * Sets {@code after} to a value, to an explicit null, or back to omitted.
         */
        public Builder afterInput(InputValue<String> after) {
            this.after = Objects.requireNonNull(after, "after");
            return this;
        }

        /**
         * Builds the value.
         *
         * @return the value
         * @throws IllegalStateException when a required position was not set, or was set to null
         */
        public LibraryPageQuery build() {
            return new LibraryPageQuery(new Variables(size, after));
        }
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Data(
            String __typename,
            Page page
    ) {
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Page(
            String __typename,
            @Nullable Integer size,
            @Nullable String after
    ) {
    }

    /**
     * The variables of the operation {@code LibraryPage}.
     */
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    @JsonInclude(JsonInclude.Include.NON_ABSENT)
    public record Variables(
            @NonNull InputValue<Integer> size,
            @NonNull InputValue<String> after
    ) {
    }
}

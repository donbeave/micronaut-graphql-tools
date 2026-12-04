package com.example.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.micronaut.core.annotation.NonNull;
import io.micronaut.graphql.tools.client.InputValue;
import io.micronaut.serde.annotation.Serdeable;
import java.util.Objects;
import javax.annotation.processing.Generated;
import org.jspecify.annotations.Nullable;

@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
@JsonInclude(JsonInclude.Include.NON_ABSENT)
public record YearRange(
        int from,
        @NonNull InputValue<Integer> to,
        @NonNull InputValue<String> note
) {
    /**
     * Returns a new builder, which leaves every position that may be left out omitted.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * The builder of {@link YearRange}: reusable and not thread-safe, and {@code build()} does not reset it.
     */
    public static final class Builder {
        private Integer from;

        private InputValue<Integer> to = InputValue.omitted();

        private InputValue<String> note = InputValue.omitted();

        private Builder() {
        }

        /**
         * Sets the value of the required position {@code from}.
         */
        public Builder from(int from) {
            this.from = from;
            return this;
        }

        /**
         * Sends the value of {@code to}; null sends an explicit null.
         */
        public Builder to(@Nullable Integer to) {
            this.to = InputValue.ofNullable(to);
            return this;
        }

        /**
         * Sets {@code to} to a value, to an explicit null, or back to omitted.
         */
        public Builder toInput(InputValue<Integer> to) {
            this.to = Objects.requireNonNull(to, "to");
            return this;
        }

        /**
         * Sends the value of {@code note}; null sends an explicit null.
         */
        public Builder note(@Nullable String note) {
            this.note = InputValue.ofNullable(note);
            return this;
        }

        /**
         * Sets {@code note} to a value, to an explicit null, or back to omitted.
         */
        public Builder noteInput(InputValue<String> note) {
            this.note = Objects.requireNonNull(note, "note");
            return this;
        }

        /**
         * Builds the value.
         *
         * @return the value
         * @throws IllegalStateException when a required position was not set, or was set to null
         */
        public YearRange build() {
            if (from == null) {
                throw new IllegalStateException("The required field YearRange.from is not set, or is null");
            }
            return new YearRange(from, to, note);
        }
    }
}

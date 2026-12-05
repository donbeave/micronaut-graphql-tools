package com.example.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.micronaut.core.annotation.NonNull;
import io.micronaut.graphql.tools.client.InputValue;
import io.micronaut.serde.annotation.Serdeable;
import java.util.List;
import java.util.Objects;
import javax.annotation.processing.Generated;
import org.jspecify.annotations.Nullable;

@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
@JsonInclude(JsonInclude.Include.NON_ABSENT)
public record LibraryFindBookInput(
        Genre genre,
        @NonNull InputValue<List<String>> tags,
        @NonNull InputValue<Integer> year,
        @NonNull InputValue<YearRange> range,
        @NonNull InputValue<List<YearRange>> ranges,
        @NonNull InputValue<String> label
) {
    /**
     * Returns a new builder, which leaves every position that may be left out omitted.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * The builder of {@link LibraryFindBookInput}: reusable and not thread-safe, and {@code build()} does not reset it.
     */
    public static final class Builder {
        private Genre genre;

        private InputValue<List<String>> tags = InputValue.omitted();

        private InputValue<Integer> year = InputValue.omitted();

        private InputValue<YearRange> range = InputValue.omitted();

        private InputValue<List<YearRange>> ranges = InputValue.omitted();

        private InputValue<String> label = InputValue.omitted();

        private Builder() {
        }

        /**
         * Sets the value of the required position {@code genre}.
         */
        public Builder genre(Genre genre) {
            this.genre = genre;
            return this;
        }

        /**
         * Sends the value of {@code tags}; null sends an explicit null.
         */
        public Builder tags(@Nullable List<String> tags) {
            this.tags = InputValue.ofNullable(tags);
            return this;
        }

        /**
         * Sets {@code tags} to a value, to an explicit null, or back to omitted.
         */
        public Builder tagsInput(InputValue<List<String>> tags) {
            this.tags = Objects.requireNonNull(tags, "tags");
            return this;
        }

        /**
         * Sends the value of {@code year}; null sends an explicit null.
         */
        public Builder year(@Nullable Integer year) {
            this.year = InputValue.ofNullable(year);
            return this;
        }

        /**
         * Sets {@code year} to a value, to an explicit null, or back to omitted.
         */
        public Builder yearInput(InputValue<Integer> year) {
            this.year = Objects.requireNonNull(year, "year");
            return this;
        }

        /**
         * Sends the value of {@code range}; null sends an explicit null.
         */
        public Builder range(@Nullable YearRange range) {
            this.range = InputValue.ofNullable(range);
            return this;
        }

        /**
         * Sets {@code range} to a value, to an explicit null, or back to omitted.
         */
        public Builder rangeInput(InputValue<YearRange> range) {
            this.range = Objects.requireNonNull(range, "range");
            return this;
        }

        /**
         * Sends the value of {@code ranges}; null sends an explicit null.
         */
        public Builder ranges(@Nullable List<YearRange> ranges) {
            this.ranges = InputValue.ofNullable(ranges);
            return this;
        }

        /**
         * Sets {@code ranges} to a value, to an explicit null, or back to omitted.
         */
        public Builder rangesInput(InputValue<List<YearRange>> ranges) {
            this.ranges = Objects.requireNonNull(ranges, "ranges");
            return this;
        }

        /**
         * Sends the value of {@code label}; null sends an explicit null.
         */
        public Builder label(@Nullable String label) {
            this.label = InputValue.ofNullable(label);
            return this;
        }

        /**
         * Sets {@code label} to a value, to an explicit null, or back to omitted.
         */
        public Builder labelInput(InputValue<String> label) {
            this.label = Objects.requireNonNull(label, "label");
            return this;
        }

        /**
         * Builds the value.
         *
         * @return the value
         * @throws IllegalStateException when a required position was not set, or was set to null
         */
        public LibraryFindBookInput build() {
            if (genre == null) {
                throw new IllegalStateException("The required field LibraryFindBookInput.genre is not set, or is null");
            }
            return new LibraryFindBookInput(genre, tags, year, range, ranges, label);
        }
    }
}

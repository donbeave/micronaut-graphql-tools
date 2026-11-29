package com.example.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.micronaut.serde.annotation.Serdeable;
import javax.annotation.processing.Generated;

@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
@JsonInclude(JsonInclude.Include.NON_ABSENT)
public record BookInput(
        String title,
        Genre genre,
        String authorId
) {
    /**
     * Returns a new builder, which leaves every position that may be left out omitted.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * The builder of {@link BookInput}: reusable and not thread-safe, and {@code build()} does not reset it.
     */
    public static final class Builder {
        private String title;

        private Genre genre;

        private String authorId;

        private Builder() {
        }

        /**
         * Sets the value of the required position {@code title}.
         */
        public Builder title(String title) {
            this.title = title;
            return this;
        }

        /**
         * Sets the value of the required position {@code genre}.
         */
        public Builder genre(Genre genre) {
            this.genre = genre;
            return this;
        }

        /**
         * Sets the value of the required position {@code authorId}.
         */
        public Builder authorId(String authorId) {
            this.authorId = authorId;
            return this;
        }

        /**
         * Builds the value.
         *
         * @return the value
         * @throws IllegalStateException when a required position was not set, or was set to null
         */
        public BookInput build() {
            if (title == null) {
                throw new IllegalStateException("The required field BookInput.title is not set, or is null");
            }
            if (genre == null) {
                throw new IllegalStateException("The required field BookInput.genre is not set, or is null");
            }
            if (authorId == null) {
                throw new IllegalStateException("The required field BookInput.authorId is not set, or is null");
            }
            return new BookInput(title, genre, authorId);
        }
    }
}

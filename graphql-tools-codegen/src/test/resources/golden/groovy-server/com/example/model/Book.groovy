package com.example.model;

import groovy.transform.Canonical;
import groovy.transform.CompileStatic;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.Nullable;
import java.time.Instant;
import java.util.List;
import javax.annotation.processing.Generated;

/**
 * A book.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
@Canonical(
        includeNames = true
)
@CompileStatic
public final class Book implements Node, SearchResult {
    final String id;

    /**
     * The title.
     */
    final String title;

    final @Nullable String subtitle;

    final List<String> tags;

    final @Nullable List<@Nullable String> notes;

    final @Nullable Instant added;

    final Genre genre;

    final int year;

    final @Nullable Double rating;

    final boolean available;

    /**
     * @deprecated Use title.
     */
    @Deprecated
    final @Nullable String oldTitle;
}

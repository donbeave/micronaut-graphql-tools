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
    String id;

    /**
     * The title.
     */
    String title;

    @Nullable String subtitle;

    List<String> tags;

    @Nullable List<@Nullable String> notes;

    @Nullable Instant added;

    Genre genre;

    int year;

    @Nullable Double rating;

    boolean available;

    /**
     * @deprecated Use title.
     */
    @Deprecated
    @Nullable String oldTitle;

    /**
     * Computed by a type contract.
     */
    String summary;
}

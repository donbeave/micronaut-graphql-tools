package com.example.model;

import graphql.execution.DataFetcherResult;
import groovy.transform.Canonical;
import groovy.transform.CompileStatic;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.Nullable;
import java.time.Instant;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
@Canonical
@CompileStatic
public final class Book implements Node {
    final String id;

    final DataFetcherResult<String> title;

    final DataFetcherResult<Integer> year;

    final DataFetcherResult<@Nullable String> subtitle;

    final DataFetcherResult<@Nullable Instant> added;

    final List<DataFetcherResult<Review>> reviews;

    final @Nullable List<DataFetcherResult<@Nullable String>> notes;
}

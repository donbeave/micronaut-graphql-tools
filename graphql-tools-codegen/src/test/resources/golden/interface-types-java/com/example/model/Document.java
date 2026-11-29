package com.example.model;

import io.micronaut.core.annotation.AccessorsStyle;
import io.micronaut.core.annotation.Introspected;
import javax.annotation.processing.Generated;

/**
 * A type that no interface or union lists.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
@AccessorsStyle(
        readPrefixes = ""
)
public interface Document {
    String title();

    int pages();
}

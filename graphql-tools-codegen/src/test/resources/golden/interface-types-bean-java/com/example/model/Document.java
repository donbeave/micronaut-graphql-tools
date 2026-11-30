package com.example.model;

import io.micronaut.core.annotation.Introspected;
import javax.annotation.processing.Generated;

/**
 * A type that no interface or union lists.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
public interface Document {
    String getTitle();

    int getPages();
}

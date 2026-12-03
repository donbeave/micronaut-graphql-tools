package com.example.model;

import com.example.Legacy;
import groovy.transform.Canonical;
import groovy.transform.CompileStatic;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.Nullable;
import javax.annotation.processing.Generated;

@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
@Canonical
@CompileStatic
public final class Book {
    /**
     * @deprecated No longer supported
     */
    @Deprecated
    @Legacy("No longer supported")
    final @Nullable String oldTitle;

    final @Nullable String title;
}

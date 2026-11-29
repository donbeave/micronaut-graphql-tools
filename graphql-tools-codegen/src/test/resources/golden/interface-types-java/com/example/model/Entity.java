package com.example.model;

import io.micronaut.core.annotation.AccessorsStyle;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.Nullable;
import java.util.List;
import javax.annotation.processing.Generated;

/**
 * A record that a hand-written class wraps.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
@AccessorsStyle(
        readPrefixes = ""
)
public non-sealed interface Entity extends Node {
    String id();

    /**
     * The display name.
     */
    String name();

    @Nullable String nickname();

    List<String> tags();

    /**
     * @deprecated Use name.
     */
    @Deprecated
    @Nullable String oldName();
}

package com.example.model;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.Nullable;
import java.util.List;
import javax.annotation.processing.Generated;

/**
 * A record that a hand-written class wraps.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
public non-sealed interface Entity extends Node {
    String getId();

    /**
     * The display name.
     */
    String getName();

    @Nullable String getNickname();

    List<String> getTags();

    /**
     * @deprecated Use name.
     */
    @Deprecated
    @Nullable String getOldName();
}

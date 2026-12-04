package com.example.model;

import com.example.Legacy;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.Nullable;
import javax.annotation.processing.Generated;

/**
 * @param oldValue Deprecated: Use value. *&#47; &amp;
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
public record SearchFilter(
        @Legacy("Use value. */ &") @Deprecated @Nullable String oldValue,
        @Nullable String value
) {
}

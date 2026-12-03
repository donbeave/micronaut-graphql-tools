package com.example.resolver;

import com.example.Legacy;
import com.example.model.State;
import groovy.transform.CompileStatic;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.old.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@CompileStatic
public interface OldQueryResolver extends QueryResolver {
    /**
     * @deprecated Use current. *&#47; &amp;
     */
    @Deprecated
    @Legacy("Use current. */ &")
    @Nullable State old(@Legacy("No longer supported") @Nullable String value);
}

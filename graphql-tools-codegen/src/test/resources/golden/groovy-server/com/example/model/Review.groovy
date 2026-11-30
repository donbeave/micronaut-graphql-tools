package com.example.model;

import groovy.transform.Canonical;
import groovy.transform.CompileStatic;
import io.micronaut.core.annotation.Introspected;
import javax.annotation.processing.Generated;

@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
@Canonical(
        includeNames = true
)
@CompileStatic
public final class Review implements Node {
    final String id;

    final int stars;
}

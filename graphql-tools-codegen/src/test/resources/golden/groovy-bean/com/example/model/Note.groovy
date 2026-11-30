package com.example.model;

import groovy.transform.Canonical;
import groovy.transform.CompileStatic;
import io.micronaut.core.annotation.Introspected;
import javax.annotation.processing.Generated;

/**
 * A note is a hand-written class: the generator writes an interface for it.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
@Canonical(
        includeNames = true
)
@CompileStatic
public final class Note implements Node {
    String id;

    String text;
}

package com.example.model;

import groovy.transform.CompileStatic;
import io.micronaut.core.annotation.Introspected;
import javax.annotation.processing.Generated;

/**
 * A note is a hand-written class: the generator writes an interface for it.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
@CompileStatic
public non-sealed interface Note extends Node {
    String getId();

    String getText();
}

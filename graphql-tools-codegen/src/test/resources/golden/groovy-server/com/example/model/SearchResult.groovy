package com.example.model;

import groovy.transform.CompileStatic;
import javax.annotation.processing.Generated;

@Generated("io.micronaut.graphql.tools.codegen")
@CompileStatic
public sealed interface SearchResult permits Book, Author {
}

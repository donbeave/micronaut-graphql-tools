package com.example.model;

import groovy.transform.Canonical;
import groovy.transform.CompileStatic;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.graphql.tools.input.ArgumentValue;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
@Canonical(
        includeNames = true
)
@CompileStatic
public final class BookFilter {
    ArgumentValue<String> title;

    ArgumentValue<Genre> genre;

    ArgumentValue<Integer> minYear;

    ArgumentValue<List<String>> tags;
}

package com.example.options.model;

import io.micronaut.core.type.Argument;
import io.micronaut.graphql.tools.client.OperationDescriptor;
import io.micronaut.graphql.tools.client.OperationType;
import java.util.Map;
import java.util.Objects;
import javax.annotation.processing.Generated;
import org.jspecify.annotations.Nullable;

/**
 * The request of the query {@code Moments}: its document, its variables and the types of its result. It sends nothing.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public final class Moments implements OperationDescriptor<MomentsVariables, MomentsTimes> {
    /**
     * The name of the operation.
     */
    public static final String NAME = "Moments";

    /**
     * The document that is sent: the operation and the fragments it uses, with the field {@code __typename} added where a result needs it.
     */
    public static final String DOCUMENT = "query Moments{times{stamp local moment zoned}}";

    /**
     * The SHA-256 of the UTF-8 bytes of the document, as 64 hexadecimal digits.
     */
    public static final String HASH = "1eb2418fb2dcb06945535cef674fb63e7b1c505066dd0fdd0793ed6b0f12e28d";

    /**
     * The kind of the operation.
     */
    public static final OperationType TYPE = OperationType.QUERY;

    /**
     * The response key of the one root field that the operation selects.
     */
    public static final String FIELD = "times";

    /**
     * The type of the payload: the value of the root field when the operation selects one, and the {@code data} object otherwise.
     */
    public static final Argument<MomentsTimes> RESULT = Argument.of(MomentsTimes.class);

    /**
     * The type that the {@code data} object of the response is read as: a map from the response key of the root field to its value.
     */
    public static final Argument<Map<String, MomentsTimes>> DATA = Argument.mapOf(Argument.STRING, RESULT);

    private final MomentsVariables variables;

    public Moments(MomentsVariables variables) {
        this.variables = Objects.requireNonNull(variables, "variables");
    }

    public Moments() {
        this(new MomentsVariables());
    }

    /**
     * The variables of this request.
     */
    @Override
    public MomentsVariables getVariables() {
        return variables;
    }

    /**
     * The name of the operation.
     */
    @Override
    public String getName() {
        return NAME;
    }

    /**
     * The document of the operation.
     */
    @Override
    public String getDocument() {
        return DOCUMENT;
    }

    /**
     * The hash of the document.
     */
    @Override
    public String getHash() {
        return HASH;
    }

    /**
     * The kind of the operation.
     */
    @Override
    public OperationType getKind() {
        return TYPE;
    }

    /**
     * The type of the result.
     */
    @Override
    public Argument<MomentsTimes> getResultType() {
        return RESULT;
    }

    /**
     * The response key of the one root field that the operation selects, or null when it selects more than one.
     */
    @Override
    public @Nullable String getRootField() {
        return FIELD;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Moments that && variables.equals(that.variables);
    }

    @Override
    public int hashCode() {
        return variables.hashCode();
    }

    @Override
    public String toString() {
        return NAME + variables;
    }
}

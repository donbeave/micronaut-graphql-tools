package com.example.model;

import io.micronaut.core.type.Argument;
import io.micronaut.graphql.tools.client.OperationDescriptor;
import io.micronaut.graphql.tools.client.OperationType;
import java.util.Map;
import java.util.Objects;
import javax.annotation.processing.Generated;
import org.jspecify.annotations.Nullable;

/**
 * The request of the query {@code Find}: its document, its variables and the types of its result. It sends nothing.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public final class Find implements OperationDescriptor<FindVariables, @Nullable FindFind> {
    /**
     * The name of the operation.
     */
    public static final String NAME = "Find";

    /**
     * The document that is sent: the operation and the fragments it uses, with the field {@code __typename} added where a result needs it.
     */
    public static final String DOCUMENT = "query Find($case:Int,$OrderId:ID){find(case:$case,OrderId:$OrderId){case class default OrderId ID label:name}}";

    /**
     * The SHA-256 of the UTF-8 bytes of the document, as 64 hexadecimal digits.
     */
    public static final String HASH = "17ad9f6c43ed90edc9f5939487c2c76a7fc086708f91a25576e54eda0ca88b5c";

    /**
     * The kind of the operation.
     */
    public static final OperationType TYPE = OperationType.QUERY;

    /**
     * The response key of the one root field that the operation selects.
     */
    public static final String FIELD = "find";

    /**
     * The type of the payload: the value of the root field when the operation selects one, and the {@code data} object otherwise.
     */
    public static final Argument<@Nullable FindFind> RESULT = Argument.of(FindFind.class);

    /**
     * The type that the {@code data} object of the response is read as: a map from the response key of the root field to its value.
     */
    public static final Argument<Map<String, @Nullable FindFind>> DATA = Argument.mapOf(Argument.STRING, RESULT);

    private final FindVariables variables;

    public Find(FindVariables variables) {
        this.variables = Objects.requireNonNull(variables, "variables");
    }

    /**
     * The variables of this request.
     */
    @Override
    public FindVariables getVariables() {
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
    public Argument<@Nullable FindFind> getResultType() {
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
        return this == other || other instanceof Find that && variables.equals(that.variables);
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

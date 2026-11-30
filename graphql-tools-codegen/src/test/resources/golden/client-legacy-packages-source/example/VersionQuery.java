package example;

import io.micronaut.core.type.Argument;
import io.micronaut.graphql.tools.client.OperationDescriptor;
import io.micronaut.graphql.tools.client.OperationType;
import io.micronaut.serde.annotation.Serdeable;
import java.util.Objects;
import javax.annotation.processing.Generated;
import org.jspecify.annotations.Nullable;

/**
 * The request of the query {@code Version}: its document, its variables and the types of its result. It sends nothing.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public final class VersionQuery implements OperationDescriptor<VersionQuery.Variables, VersionQuery.Data> {
    /**
     * The name of the operation.
     */
    public static final String NAME = "Version";

    /**
     * The document that is sent: the operation and the fragments it uses, with the field {@code __typename} added where a result needs it.
     */
    public static final String DOCUMENT = "query Version{__typename version}";

    /**
     * The SHA-256 of the UTF-8 bytes of the document, as 64 hexadecimal digits.
     */
    public static final String HASH = "e8d4209f148d8b6d822f9dad15baa890ac221141ae42bf36b73c4c27ed564b14";

    /**
     * The kind of the operation.
     */
    public static final OperationType TYPE = OperationType.QUERY;

    /**
     * The type of the payload: the value of the root field when the operation selects one, and the {@code data} object otherwise.
     */
    public static final Argument<Data> RESULT = Argument.of(Data.class);

    /**
     * The type that the {@code data} object of the response is read as.
     */
    public static final Argument<Data> DATA = RESULT;

    private final Variables variables;

    public VersionQuery(Variables variables) {
        this.variables = Objects.requireNonNull(variables, "variables");
    }

    public VersionQuery() {
        this(new Variables());
    }

    /**
     * The variables of this request.
     */
    @Override
    public Variables getVariables() {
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
    public Argument<Data> getResultType() {
        return RESULT;
    }

    /**
     * The response key of the one root field that the operation selects, or null when it selects more than one.
     */
    @Override
    public @Nullable String getRootField() {
        return null;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof VersionQuery that && variables.equals(that.variables);
    }

    @Override
    public int hashCode() {
        return variables.hashCode();
    }

    @Override
    public String toString() {
        return NAME + variables;
    }

    /**
     * Returns a new builder, which leaves every position that may be left out omitted.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * The builder of {@link VersionQuery}: reusable and not thread-safe, and {@code build()} does not reset it.
     */
    public static final class Builder {
        private Builder() {
        }

        /**
         * Builds the value.
         *
         * @return the value
         * @throws IllegalStateException when a required position was not set, or was set to null
         */
        public VersionQuery build() {
            return new VersionQuery(new Variables());
        }
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Data(
            String __typename,
            String version
    ) {
    }

    /**
     * The variables of the operation {@code Version}.
     */
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    public record Variables() {
    }
}

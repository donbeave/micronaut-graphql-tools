package example.generated.model;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.graphql.tools.input.ArgumentValue;
import javax.annotation.processing.Generated;

@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
public record Address(
        String street,
        ArgumentValue<String> city
) {
}

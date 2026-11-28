package example.generated.model;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.graphql.tools.input.ArgumentValue;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
public record ContactPatch(
        ArgumentValue<String> name,
        ArgumentValue<String> nickname,
        ArgumentValue<List<String>> tags,
        ArgumentValue<Address> address,
        int rank
) {
}

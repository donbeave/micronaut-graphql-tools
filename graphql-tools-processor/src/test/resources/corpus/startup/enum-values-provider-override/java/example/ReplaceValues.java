package example;

import graphql.schema.idl.MapEnumValuesProvider;
import graphql.schema.idl.RuntimeWiring;
import io.micronaut.graphql.tools.customizer.GraphQLRuntimeWiringCustomizer;
import jakarta.inject.Singleton;

import java.util.Map;

@Singleton
public class ReplaceValues implements GraphQLRuntimeWiringCustomizer {

    @Override
    public void customize(RuntimeWiring.Builder builder) {
        builder.type("Color", type -> type.enumValues(new MapEnumValuesProvider(Map.of("RED", "r", "GREEN", "g"))));
    }

}

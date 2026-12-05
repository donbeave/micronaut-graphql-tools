package example

import graphql.schema.idl.MapEnumValuesProvider
import graphql.schema.idl.RuntimeWiring
import io.micronaut.graphql.tools.customizer.GraphQLRuntimeWiringCustomizer
import jakarta.inject.Singleton

@Singleton
class ReplaceValues implements GraphQLRuntimeWiringCustomizer {

    @Override
    void customize(RuntimeWiring.Builder builder) {
        builder.type('Color') { type ->
            type.enumValues(new MapEnumValuesProvider([RED: 'r', GREEN: 'g']))
        }
    }

}

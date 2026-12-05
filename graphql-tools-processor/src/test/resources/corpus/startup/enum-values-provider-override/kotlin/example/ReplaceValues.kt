package example

import graphql.schema.idl.MapEnumValuesProvider
import graphql.schema.idl.RuntimeWiring
import io.micronaut.graphql.tools.customizer.GraphQLRuntimeWiringCustomizer
import jakarta.inject.Singleton

@Singleton
class ReplaceValues : GraphQLRuntimeWiringCustomizer {

    override fun customize(builder: RuntimeWiring.Builder) {
        builder.type("Color") { type ->
            type.enumValues(MapEnumValuesProvider(mapOf("RED" to "r", "GREEN" to "g")))
        }
    }

}

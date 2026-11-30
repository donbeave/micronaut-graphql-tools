// tag::imports[]
import io.micronaut.graphql.tools.gradle.ClientStyle
import io.micronaut.graphql.tools.gradle.Mode
// end::imports[]

// tag::styles[]
graphqlTools {
    codegen { enabled = false }
    codegen("legacy") {
        mode = Mode.CLIENT
        clientStyle = ClientStyle.APOLLO_LEGACY
        packageName = "example.legacy"
    }
    codegen("records") {
        mode = Mode.CLIENT
        packageName = "example.records"
        publishTypeMappings = false   // a module has one type mappings file: one spec publishes it
    }
}
// end::styles[]

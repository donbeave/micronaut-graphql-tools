// tag::imports[]
import io.micronaut.graphql.tools.gradle.ClientPackageLayout
import io.micronaut.graphql.tools.gradle.ClientStyle
import io.micronaut.graphql.tools.gradle.Mode
import io.micronaut.graphql.tools.gradle.OperationPackages
// end::imports[]

// tag::packages[]
graphqlTools {
    codegen { enabled = false }
    codegen("flat") {
        mode = Mode.CLIENT
        clientStyle = ClientStyle.APOLLO_LEGACY
        packageName = "example.flat"
        modelPackage = "example.flat"
    }
    codegen("split") {
        mode = Mode.CLIENT
        clientStyle = ClientStyle.APOLLO_LEGACY
        clientPackageLayout = ClientPackageLayout.SPLIT   // the inputs and enums in example.split.type, the fragments in example.split.fragment
        operationPackages = OperationPackages.SOURCE    // query/FindBook.graphql gives example.split.query.FindBookQuery
        packageName = "example.split"
        modelPackage = "example.split"
        publishTypeMappings = false          // a module has one type mappings file: one spec publishes it
    }
}
// end::packages[]

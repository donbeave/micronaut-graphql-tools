// tag::packages[]
graphqlTools {
    codegen { enabled = false }
    codegen("flat") {
        mode = "CLIENT"
        clientStyle = "APOLLO_LEGACY"
        packageName = "example.flat"
        modelPackage = "example.flat"
    }
    codegen("split") {
        mode = "CLIENT"
        clientStyle = "APOLLO_LEGACY"
        clientPackageLayout = "SPLIT"        // the inputs and enums in example.split.type, the fragments in example.split.fragment
        operationPackages = "SOURCE"         // query/FindBook.graphql gives example.split.query.FindBookQuery
        packageName = "example.split"
        modelPackage = "example.split"
        publishTypeMappings = false          // a module has one type mappings file: one spec publishes it
    }
}
// end::packages[]

// tag::styles[]
graphqlTools {
    codegen { enabled = false }
    codegen("legacy") {
        mode = "CLIENT"
        clientStyle = "APOLLO_LEGACY"
        packageName = "example.legacy"
    }
    codegen("records") {
        mode = "CLIENT"
        packageName = "example.records"
        publishTypeMappings = false   // a module has one type mappings file: one spec publishes it
    }
}
// end::styles[]

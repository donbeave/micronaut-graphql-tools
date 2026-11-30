// tag::canonical[]
// client-a/build.gradle.kts, and the same in client-b with another packageName
graphqlTools {
    codegen {
        mode = "CLIENT"
        packageName = "example.a"
        schemaDirs.from(rootProject.file("canonical/schema"))
        operationDirs.from(rootProject.file("canonical/operations"))
    }
}
// end::canonical[]

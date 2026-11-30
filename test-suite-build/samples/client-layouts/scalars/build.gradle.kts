// tag::scalars[]
graphqlTools {
    codegen {
        mode = "CLIENT"
        packageName = "example.books"
        typeMappings.put("Big", "java.lang.Long")
        scalarWireForms.put("Big", "STRING")
    }
}
// end::scalars[]

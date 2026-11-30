// tag::included-build[]
pluginManagement {
    includeBuild("../micronaut-graphql-tools")
}
includeBuild("../micronaut-graphql-tools")

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}
// end::included-build[]

rootProject.name = "codegen-application"

plugins {
    java
    id("io.micronaut.graphql.tools")
}

val graphqlToolsVersion = providers.gradleProperty("graphqlToolsVersion").get()

java {
    sourceCompatibility = JavaVersion.toVersion("21")
    targetCompatibility = JavaVersion.toVersion("21")
}

// tag::consumer[]
// The plugin, the generator, the processor and the client library all come from one version: the BOM manages the two
// that the build declares, and the plugin adds the generator and the client library at its own version.
dependencies {
    val micronautPlatform = platform("io.micronaut.platform:micronaut-platform:${providers.gradleProperty("micronautPlatformVersion").get()}")
    val graphqlToolsBom = platform("io.micronaut.graphql.tools:micronaut-graphql-tools-bom:$graphqlToolsVersion")
    implementation(micronautPlatform)
    implementation(graphqlToolsBom)
    annotationProcessor(micronautPlatform)
    annotationProcessor(graphqlToolsBom)
    implementation("io.micronaut.graphql.tools:micronaut-graphql-tools")
    annotationProcessor("io.micronaut.graphql.tools:micronaut-graphql-tools-processor")
    annotationProcessor("io.micronaut:micronaut-inject-java")
    annotationProcessor("io.micronaut.serde:micronaut-serde-processor")
    implementation("io.micronaut.serde:micronaut-serde-jackson")
}

graphqlTools {
    codegen {
        mode = "CLIENT"
        packageName = "example.catalog"
        schemaDirs.setFrom("src/main/graphql/catalog")
    }
}
// end::consumer[]

// Prints the version of every GraphQL tools artifact that the build resolves, for the test to read.
tasks.register("toolsVersions") {
    val configurations = listOf("graphqlToolsCodegenClasspath", "compileClasspath", "annotationProcessor")
        .map { project.configurations.getByName(it) }
    doLast {
        configurations.forEach { configuration ->
            configuration.incoming.resolutionResult.allComponents
                .mapNotNull { it.moduleVersion }
                .filter { it.group == "io.micronaut.graphql.tools" }
                .forEach { println("TOOLS ${configuration.name} ${it.name} ${it.version}") }
        }
    }
}

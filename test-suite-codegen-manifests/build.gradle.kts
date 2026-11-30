plugins {
    id("io.micronaut.build.internal.graphql-tools-test-module")
}

// The cross-language comparison of the generator suites (#188): the startup binding manifests of the Java, bean, Kotlin and Groovy suites
// are read as data and compared after one documented normalisation. Nothing here is published, and nothing here runs an application: the
// suites each assert that their golden manifest equals the one their application prints at startup, and `check` here runs after them.
dependencies {
    testImplementation(platform(libs.micronaut.platform))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

val suites = listOf("java", "java-bean", "kotlin", "groovy")

tasks.test {
    useJUnitPlatform()
    val root = rootProject.layout.projectDirectory
    systemProperty("suites.root", root.asFile.absolutePath)
    systemProperty("suites.names", suites.joinToString(","))
    inputs.files(suites.map { root.file("test-suite-codegen-$it/src/test/resources/manifest/binding-manifest.txt") })
        .withPropertyName("goldenManifests").withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.dir(root.dir("config/codegen-suites/resources")).withPropertyName("sharedSchema").withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.files(suites.map { s -> fileTree(root.dir("test-suite-codegen-$s/src")) { include("test/**/GeneratedBinding*") } })
        .withPropertyName("bindingTests").withPathSensitivity(PathSensitivity.RELATIVE)
}

// Failing one language fails the build: the comparison runs only after the four suites passed their own tests.
tasks.test {
    dependsOn(suites.map { ":test-suite-codegen-$it:test" })
}

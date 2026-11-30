import io.micronaut.graphql.tools.codegen.GenerateServerCode

plugins {
    id("io.micronaut.build.internal.graphql-tools-license")
    id("io.micronaut.application")
    id("org.jetbrains.kotlin.jvm")
    id("com.google.devtools.ksp")
}

repositories {
    mavenCentral()
}

// One schema for every language suite (#188); the suites differ only in the language, the model style and the generator options.
val sharedSchemaRoot = rootProject.layout.projectDirectory.dir("config/codegen-suites/resources")
val sharedSchema = sharedSchemaRoot.dir("graphql")

// The Kotlin counterpart of test-suite-codegen-java (#187): the sources of the application's contracts and models are the Kotlin output of
// the code generator, written by an internal build task and compiled with this module by Kotlin with KSP2, whose Micronaut processor and the
// compile-time checks of the library run over them like over any source. The resolvers in `example` only implement the generated contracts.
dependencies {
    implementation(projects.micronautGraphqlTools)
    implementation(projects.micronautGraphqlToolsScalars)
    implementation(mn.reactor)
    implementation(mnKotlin.micronaut.kotlin.runtime)
    implementation(mn.kotlin.stdlib)
    implementation(mn.kotlinx.coroutines.core)
    implementation(mn.kotlinx.coroutines.reactive)
    runtimeOnly(mn.micronaut.jackson.databind)
    ksp(mn.micronaut.inject.kotlin)
    ksp(projects.micronautGraphqlToolsProcessor)
    testImplementation(projects.micronautGraphqlToolsCodegen)
    runtimeOnly(mnLogging.logback.classic)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass.set("example.ApplicationKt")
}

java {
    sourceCompatibility = JavaVersion.toVersion("21")
    targetCompatibility = JavaVersion.toVersion("21")
}

// The runtime library follows the Kotlin compiler plugin, as in test-suite-kotlin.
configurations.matching { !it.name.startsWith("ksp") }.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.jetbrains.kotlin" && (requested.name.startsWith("kotlin-stdlib") || requested.name == "kotlin-reflect")) {
            useVersion(org.jetbrains.kotlin.gradle.plugin.getKotlinPluginVersion(logger))
            because("the runtime library follows the Kotlin compiler plugin")
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
        javaParameters.set(true)
    }
}

graalvmNative.toolchainDetection = false
graalvmNative.binaries.configureEach { buildArgs.add("-H:+SharedArenaSupport") }

micronaut {
    version.set(libs.versions.micronaut.platform)
    runtime("netty")
    testRuntime("junit5")
    processing {
        incremental(true)
        annotations("example.*")
    }
}

val serverCodegen: Configuration = configurations.create("serverCodegen") {
    isCanBeConsumed = false
    isCanBeResolved = true
}
dependencies {
    serverCodegen(projects.micronautGraphqlToolsCodegen)
}

val generateServerCode = tasks.register<GenerateServerCode>("generateServerCode") {
    description = "Generates the Kotlin contracts and models of the application from its schema."
    schemaDirectory.set(sharedSchema)
    generatorOptions.set(listOf(
        "language=KOTLIN",
        "kotlinSuspend=true",
        "subscriptionReturnType=kotlinx.coroutines.flow.Flow",
        "packageName=example.generated",
        "interfaceTypes.size=1", "interfaceTypes.0=@open",
        "inputOmission=ARGUMENT_VALUE",
        "resolverFields.size=1", "resolverFields.0=Book.summary"))
    launcher.set(rootProject.layout.projectDirectory.file("config/server-codegen/GenerateServerCode.java"))
    generatorClasspath.from(serverCodegen)
    sourcesDirectory.set(layout.buildDirectory.dir("generated/serverCode/kotlin"))
    resourcesDirectory.set(layout.buildDirectory.dir("generated/serverCode/resources"))
    doFirst { cleanOutputs() }
}
kotlin.sourceSets.main {
    kotlin.srcDir(generateServerCode.flatMap { it.sourcesDirectory })
}
sourceSets.main {
    resources.srcDir(generateServerCode.flatMap { it.resourcesDirectory })
    resources.srcDir(sharedSchemaRoot)
}

// The directory that the checks read the schema from; KSP does not track the schema files by itself.
val graphqlSchemaDirs = files(sharedSchema)
ksp {
    arg("micronaut.graphql.tools.processor.schema.dirs", graphqlSchemaDirs.files.joinToString(File.pathSeparator) { it.absolutePath })
    arg("micronaut.graphql.tools.processor.module.dir", layout.projectDirectory.asFile.absolutePath)
}
tasks.matching { it.name.startsWith("ksp") && it.name.endsWith("Kotlin") }.configureEach {
    inputs.files(graphqlSchemaDirs).withPropertyName("graphqlSchemaDirs").withPathSensitivity(PathSensitivity.RELATIVE)
}
// KSP gives kspTest the processors of ksp in releases before 2.3, and the checks cover main only.
configurations.matching { it.name == "kspTest" }.configureEach {
    val processor = project(projects.micronautGraphqlToolsProcessor.path)
    exclude(group = processor.group.toString(), module = processor.name)
}

// -Pmanifest.update rewrites the golden binding manifest (GeneratedManifestTest)
tasks.named<Test>("test") {
    providers.gradleProperty("manifest.update").orNull?.let {
        systemProperty("manifest.update", layout.projectDirectory.dir("src/test/resources/manifest").asFile.absolutePath)
    }
}

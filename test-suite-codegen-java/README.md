# test-suite-codegen-java

Gradle project `:test-suite-codegen-java`, folder `test-suite-codegen-java/`. Not published.

## Purpose

The proof that generated code binds end to end with no hand-written glue. The contracts and models of the application are the output
of the code generator, written by an internal build task (`GenerateServerCode` in `buildSrc`, a `JavaExec` of the single-file launcher
`config/server-codegen/GenerateServerCode.java`, the pattern of the generator test suites of Micronaut, not the published plugin) and compiled
with this module. The module is also the Java input of the native-image tests of generated code.

## Responsibility

- `config/codegen-suites/resources/graphql/schema.graphqls`: the sample schema (the one file of every language suite, `test-suite-codegen-manifests` compares the manifests). It has an object, an interface, two unions (one type belongs to both),
  an enum, inputs (two track omission), a resolver field and a field with arguments, a custom scalar, a marker directive (`@open`) that selects an
  interface type, and a subscription.
- `src/main/java/example/library`: the application. It only implements the generated contracts (one class per contract, no annotation of the
  library) and one hand-written class for the interface type. The marker directive has no wiring, so `application.properties` lists it in
  `micronaut.graphql.tools.allow.inert-directives`.
- `src/test/java/example/library`: the tests. `GeneratedBindingTest` starts the application in strict mode and runs a query for each artifact kind;
  `GeneratedManifestTest` compares the startup binding manifest with `src/test/resources/manifest/binding-manifest.txt`; `RegenerationTest`
  regenerates after a schema edit and asserts that only the affected files change.
- Generator options of the suite: `packageName=example.generated`, `interfaceTypes=@open`, `inputOmission=ARGUMENT_VALUE`, `resolverFields=Book.summary`.

## Who uses it

Nobody: it is a test suite. The native-image tests of generated Java code take it as their input.

## Public and internal

Nothing is public. The module is not published.

## Relation to other modules

It depends on `micronaut-graphql-tools`, `micronaut-graphql-tools-scalars` and the processor, and on `micronaut-graphql-tools-codegen` for the
generator (the `serverCodegen` configuration and the regeneration test).

## Build and test

`./gradlew :test-suite-codegen-java:test` and `./gradlew :test-suite-codegen-java:nativeTest` (Oracle GraalVM 25, about 5 GB; the `native` job of CI runs it). `RegenerationTest` is skipped in the native image. The module runs in every leg of `./gradlew build`, so it runs on both graphql-java legs.
`-Pmanifest.update` rewrites the golden binding manifest.

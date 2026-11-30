# test-suite-codegen-groovy

Gradle project `:test-suite-codegen-groovy`, folder `test-suite-codegen-groovy/`. Not published.

## Purpose

The Groovy counterpart of `test-suite-codegen-java`: the proof that generated Groovy code binds end to end with no hand-written glue. The
contracts and models of the application are the Groovy output of the code generator (`language=GROOVY`), written by an internal build task
(`GenerateServerCode` in `buildSrc`) and compiled by groovyc with this module, together with the compile-time checks of the processor
module, which run in groovyc over the generated classes. The Groovy suite runs on the JVM only.

## Responsibility

- `config/codegen-suites/resources/graphql/schema.graphqls`: the same sample schema as `test-suite-codegen-java` (an object, an interface, two unions, an
  enum, inputs that track omission, a resolver field and a field with arguments, a custom scalar, a marker directive and a subscription).
- `src/main/groovy/example/library`: the application, in Groovy. It only implements the generated contracts (no annotation of the library) and
  has one hand-written class for the interface type.
- `src/test/groovy/example/library`: the tests. `GeneratedBindingSpec` starts the application in strict mode and runs a query for each artifact
  kind; `GeneratedManifestSpec` compares the startup binding manifest with `src/test/resources/manifest/binding-manifest.txt`, which is the
  manifest of `test-suite-codegen-java` except for the implementation class names; `RegenerationSpec` regenerates after a schema edit and
  asserts that only the affected files change.
- Generator options of the suite: `language=GROOVY`, `packageName=example.generated`, `interfaceTypes=@open`, `inputOmission=ARGUMENT_VALUE`,
  `resolverFields=Book.summary`.

## Who uses it

Nobody: it is a test suite.

## Public and internal

Nothing is public. The module is not published.

## Relation to other modules

It depends on `micronaut-graphql-tools`, `micronaut-graphql-tools-scalars`, the processor (compile only, for the checks) and
`micronaut-graphql-tools-codegen` for the generator (the `serverCodegen` configuration and the regeneration test).

## Build and test

`./gradlew :test-suite-codegen-groovy:test`. The suite has no native test: Spock does not run natively, and the Groovy example keeps the native smoke test. The module runs in every leg of `./gradlew build`. `-Pmanifest.update` rewrites the golden binding
manifest.

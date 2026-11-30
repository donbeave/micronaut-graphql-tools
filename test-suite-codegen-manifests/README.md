# test-suite-codegen-manifests

Gradle project `:test-suite-codegen-manifests`, folder `test-suite-codegen-manifests/`. Not published.

## Purpose

The proof that the same schema generates, compiles and binds identically in every language. The four generator suites
(`test-suite-codegen-java`, `-java-bean`, `-kotlin`, `-groovy`) each start an application over generated contracts and models and
assert that their startup binding manifest equals a golden file. This module compares those golden files with each other.

## Responsibility

- `src/test/java/example/manifests/CrossLanguageManifestTest`: reads the golden manifest of each suite and asserts
  - the four suites build from one schema (`config/codegen-suites/resources/graphql/schema.graphqls`, no suite keeps a copy);
  - the manifests are equal after one normalisation: the implementation class of a `root` or `resolver` row is dropped, because the
    class a resolver is written in belongs to the language (Java and the bean style nest the resolver classes in their holder
    classes, Kotlin has top-level classes, Groovy has static nested classes), not to the binding. The Flow return type of the Kotlin subscription (`kotlinx.coroutines.flow.Flow`) reads as `org.reactivestreams.Publisher`, because the library adapts a Flow to a publisher. Nothing else is normalised: the type
    of every property, input field and resolver parameter, nullability, wrappers and `ArgumentValue` omission tracking stay exact,
    so a language that binds a field differently fails the test;
  - every manifest covers each artifact kind (object, interface, union, enum, input with omission, resolver field, subscription);
  - every suite has a binding test that runs a query for each of those kinds.
- `check` depends on `:test-suite-codegen-<suite>:test` of the four suites, so a failure in one language fails the build.

## Who uses it

Nobody: it is a test suite.

## Public and internal

Nothing is public. The module is not published.

## Relation to other modules

It reads the files of the four `test-suite-codegen-*` modules and of `config/codegen-suites`; it has no dependency on the library.
The native-image runs of the Java and Kotlin suites are a separate concern; the Groovy suite runs on the JVM only.

## Build and test

`./gradlew :test-suite-codegen-manifests:check`. After a deliberate change of the schema, rewrite the goldens of the suites with
`./gradlew :test-suite-codegen-java:test :test-suite-codegen-java-bean:test :test-suite-codegen-kotlin:test :test-suite-codegen-groovy:test -Pmanifest.update`
and read the diff.

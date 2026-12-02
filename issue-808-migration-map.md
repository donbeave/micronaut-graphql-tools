# Issue #808 migration map (working)

Baseline: 16 Groovy specs, 97 feature methods, and 98 executions (one shared-class omission feature has two data rows). After the verified TCK retirements below, 13 specs retain 50 feature methods and 51 executions. The shared-class omission feature still has its two data rows.

| Spec | Features before → after | Destination or reason to keep |
| --- | ---: | --- |
| `ArgumentBindingSpec` | 11 → 5 | Keep the five startup-failure checks mapped to corpus `argument/{misnamed-parameter,duplicate-parameter,extra-parameter,too-few-arguments,misspelled-annotation-value}`; their diagnostic assertions remain in Spock until the #804 corpus runner is available. |
| `ArgumentOmissionSpec` | 13 → 6 | Keep the three startup failures for non-null, list-element, and read-only `ArgumentValue` properties; the shared-class feature's reversed SDL registration order; and two direct `ArgumentValue` API utility features. The TCK now covers the retired success cases. |
| `EnumValuesSpec` | 8 → 3 | Keep missing-introspection startup, enum-provider replacement, and direct `GraphQLSchema` enum-value object identity checks. TCK `enums` covers the retired literal, variable, list/default, output, and unknown-value behavior. |
| `InputConversionShapesSpec` | 12 → 6 | Keep startup failures for unsupported lists, un-introspected classes, and post-converter missing properties; retain the `strict=false` unmapped-`ArgumentValue` case, primitive-default, and configuration-specific checks. The successful shape cases are listed under verified retirements below. |
| `InputIncorrectInputValueMappingListToBuiltInClassSpec` | 1 | New all-language `corpus/input/incorrect-list-to-scalar` reproduces the list-to-scalar input mapping failure. |
| `InputMethodNotFoundSpec` | 1 | New all-language `corpus/input/missing-input-property` reproduces the missing input member at its exact coordinate and checks the diagnostic message. |
| `InputNotIntrospectedClassAsInputValueSpec` | 1 | New all-language `corpus/input/nested-class-not-introspected` reproduces the nested input class failure and its parent field path. |
| `InputObjectConversionSpec` | 3 | Scalar input-object success: #810's `scalar-mappings` TCK. Read-only field: existing `corpus/input/field-not-settable`. Keep the Jackson-configuration-independence check in Spock as a configuration boundary assertion. |
| `InputPropertiesSpec` | 10 | Missing property, unmapped property, and non-settable failures: existing `corpus/input/{missing-property,unmapped-input-property,field-not-settable}` plus new `missing-input-property`; exact list/nested/ArgumentValue/type-resolver shapes remain to be checked against corpus coverage. Success: existing TCK input-object cases and new generic collection/shared-class cases. Keep direct warning/manifest and Jackson-annotation behavior checks in Spock. |
| `InputSharedClassSpec` | 3 | Success: new TCK `arguments/shared-input-class-subsets`; uncovered property: existing `corpus/input/shared-class-uncovered`; excluded server property: existing `corpus/input/ignored-property` and new TCK `arguments/excluded-input-property`. Repeated use of an un-introspected shared class is covered by the now all-language `corpus/input/shared-class-not-introspected`. Keep the direct manifest-diagnostics assertion in Spock. |
| `InputStrictModeSpec` | 11 → 8 | Keep strictness, nullable-primitive, log, manifest, and strict-false checks. Successful non-null primitive, TypeConverter, and immutable-constructor cases moved to the TCK as listed below. |
| `RecordInputSpec` | 2 | Constructor TCK cases overlap the ordinary constructor/setter mapping. Retain these rows for Java record explicit-null and wrapped nested-record variable states in direct and list positions; this batch does not cover those combinations. |
| `SerdeInputMutationSpec` | 1 | Keep in Spock: it explicitly verifies the module test classpath has no Jackson databind and then exercises a Serde-backed mutation; generic input mutation execution is covered by the TCK. |

## Verified legacy-row retirements

The scoped Java/Kotlin/Groovy TCK command below passed at HEAD `bae86ed0b20c802a31170fca9182c8d5b352beaf`: each suite reported 36 tests, 0 failures, and 0 errors. The deletions remove 47 feature methods and 47 executions; corpus-dependent and direct manifest/API assertions remain.

| Legacy spec | Retired features (before → after) | Verified TCK replacement |
| --- | ---: | --- |
| `ArgumentBindingSpec` | 6 (11 → 5) | `arguments/{by-name,window-by-name,argument-contract,generic-input-sets-and-resolver}` and `arguments-sdl-reordered/window-by-name`; the resolver case checks a source, two same-typed reversed arguments, and trailing `DataFetchingEnvironment`. |
| `ArgumentOmissionSpec` | 7 (13 → 6) | `arguments/{defaults,default-and-explicit-null,omitted-and-null,inputs-literal,inputs-variables,inputs-constructor,inputs-constructor-nested,argument-value-variable-*,argument-value-input-variable-*,argument-value-input-literal-states,profile-argument-states,write-only-input-properties}`; `default-and-explicit-null` covers a nullable boxed `Int` overriding its SDL default with explicit null. |
| `EnumValuesSpec` | 5 (8 → 3) | `enums` covers enum arguments, variables, list/default values, output, and rejection before resolver invocation; `arguments/introspection-enum` covers its schema representation. |
| `InputConversionErrorsSpec` | 7 (7 → 0) | `input-errors`, including top-level list element and conversion-failure behavior. |
| `InputConversionShapesSpec` | 6 (12 → 6) | `arguments/{float-narrowing,float-nullable,mutable-list-and-set,self-recursive-input,constructor-and-setters,conversion-service-input}` and `input-errors/value-that-converts`. |
| `InputGenericArgumentsSpec` | 11 (11 → 0) | `arguments/{generic-input-lists,generic-input-list-variable,generic-input-sets-and-resolver,generic-input-collections}`. |
| `InputRecursionSpec` | 2 (2 → 0) | `arguments/{recursive-inputs-node-first,recursive-inputs-edge-first}`. |
| `InputStrictModeSpec` | 3 (11 → 8) | `arguments/scalars-literals` covers the non-null primitive `Int` resolver argument; `arguments/conversion-service-input` covers TypeConverter conversion; `arguments/inputs-constructor` covers the immutable input constructor. `arguments/constructor-and-setters` separately covers constructor-bound `ArgumentValue` beside a setter-bound note. |

Scoped command: `./gradlew :test-suite-java:test --tests example.tck.GraphQLToolsTckTest :test-suite-kotlin:test --tests example.tck.GraphQLToolsTckTest :test-suite-groovy:test --tests example.tck.GraphQLToolsTckSpec --no-daemon --max-workers=2 --console=plain`.

The input and enum corpus cases use the S9 runner's `message-contains` assertion contract; the current master base does not include that runner yet. Current independent TCK changes touch the `arguments`, new `arguments-sdl-reordered`, `enums`, and `input-errors` scenarios and their three language fixtures. No scalar TCK, abstract-type TCK, or shared build file changes are included.

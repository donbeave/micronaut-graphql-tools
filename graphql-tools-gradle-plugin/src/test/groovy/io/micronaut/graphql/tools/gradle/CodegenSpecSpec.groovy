/*
 * Copyright 2021-2026 original authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.micronaut.graphql.tools.gradle

import io.micronaut.graphql.tools.codegen.ClientPackageLayout
import io.micronaut.graphql.tools.codegen.ClientStyle
import io.micronaut.graphql.tools.codegen.Compatibility
import io.micronaut.graphql.tools.codegen.DeprecatedRequiredInputs
import io.micronaut.graphql.tools.codegen.DuplicateOperations
import io.micronaut.graphql.tools.codegen.DuplicateTypes
import io.micronaut.graphql.tools.codegen.InputOmission
import io.micronaut.graphql.tools.codegen.Language
import io.micronaut.graphql.tools.codegen.Mode
import io.micronaut.graphql.tools.codegen.ModelStyle
import io.micronaut.graphql.tools.codegen.NameConstants
import io.micronaut.graphql.tools.codegen.OperationPackages
import io.micronaut.graphql.tools.codegen.SealedAbstractTypes
import io.micronaut.graphql.tools.codegen.Options
import io.micronaut.graphql.tools.codegen.RootContracts
import io.micronaut.graphql.tools.codegen.TypeContracts
import io.micronaut.graphql.tools.codegen.UnmappedScalars
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.testfixtures.ProjectBuilder
import spock.lang.Specification

import java.lang.reflect.Method

class CodegenSpecSpec extends Specification {

    /** The getters of the spec that are not options: the plugin's own paths and flags, and the name. */
    private static final Set<String> NOT_OPTIONS = ['Name', 'SchemaDirs', 'OperationDirs', 'Enabled', 'PublishTypeMappings', 'OutputDirectory', 'ResourcesDirectory', 'Class'] as Set

    def "the spec has one property for each component of the Options record, and nothing else"() {
        given:
        def components = Options.recordComponents.collect { it.name } as Set
        def properties = optionGetters().collect { name(it) } as Set

        expect:
        (components - properties) == [] as Set
        (properties - components) == [] as Set
    }

    def "the type of each property is the string form of the component"() {
        expect:
        Options.recordComponents.every { component ->
            def getter = optionGetters().find { name(it) == component.name }
            def type = component.type
            if (List.isAssignableFrom(type)) {
                ListProperty.isAssignableFrom(getter.returnType)
            } else if (Map.isAssignableFrom(type)) {
                MapProperty.isAssignableFrom(getter.returnType)
            } else {
                Property.isAssignableFrom(getter.returnType) && getter.genericReturnType.actualTypeArguments[0] ==
                        (type == boolean ? Boolean : String)
            }
        }
    }

    def "the preset is the string form that gives the preset defaults, and an explicit value wins"() {
        given:
        def spec = newSpec()
        spec.compatibility.set('THIRD_PARTY_CODEGEN')
        spec.packageName.set('com.example')

        expect:
        Options.fromMap(spec.toOptionMap()).options() == Options.builder().packageName('com.example')
                .compatibility(Compatibility.THIRD_PARTY_CODEGEN).build()
        Options.fromMap(spec.toOptionMap()).options().modelStyle() == ModelStyle.BEAN

        when:
        spec.throwsException.set(false)

        then:
        !Options.fromMap(spec.toOptionMap()).options().throwsException()
        Options.fromMap(spec.toOptionMap()).options().environmentParameter()
    }

    def "an empty spec contributes no option"() {
        expect:
        newSpec().toOptionMap().isEmpty()
    }

    def "a fully set spec reads back as the equal Options record"() {
        given:
        def spec = newSpec()
        spec.language.set('KOTLIN')
        spec.compatibility.set('THIRD_PARTY_CODEGEN')
        spec.mode.set('SERVER')
        spec.packageName.set('com.example')
        spec.modelPackage.set('com.example.m')
        spec.resolverPackage.set('com.example.r')
        spec.namesPackage.set('com.example.n')
        spec.generatedAnnotation.set('com.example.Gen')
        spec.modelStyle.set('BEAN')
        spec.interfaceTypes.set(['Node', 'Entity'])
        spec.sealedAbstractTypes.set('NEVER')
        spec.inputOmission.set('ARGUMENT_VALUE')
        spec.omissionFields.set(['Pet.*', '*.note'])
        spec.typeNamePrefix.set('Pre')
        spec.typeNameSuffix.set('Suf')
        spec.nullableAnnotation.set('com.example.Nullable')
        spec.rootContracts.set('NONE')
        spec.contractNameTemplate.set('{Field}Contract')
        spec.typeContractNameTemplate.set('{Type}Contract')
        spec.kotlinSuspend.set(true)
        spec.subscriptionReturnType.set('kotlinx.coroutines.flow.Flow')
        spec.resolverReturnType.set('java.util.concurrent.CompletableFuture')
        spec.asyncResolverFields.set(['Query'])
        spec.environmentParameter.set(true)
        spec.throwsException.set(true)
        spec.optionalForNullable.set(true)
        spec.dataFetcherResultFields.set(['Query.book', 'Book.reviews[]'])
        spec.directiveAnnotations.set([auth: 'com.example.Secured("{{role}}")'])
        spec.contractAnnotations.set(['com.example.Audited'])
        spec.modelAnnotations.set(['com.example.Documented'])
        spec.typeContracts.set('PER_FIELD')
        spec.resolverFields.set(['Book.author', '@lazy'])
        spec.parameterizedFieldResolvers.set(false)
        spec.interfaceContracts.set(true)
        spec.typeMappings.set([DateTime: 'java.time.Instant', Url: 'java.net.URI'])
        spec.nameConstants.set('TYPES')
        spec.includes.set(['**/*.graphqls'])
        spec.excludes.set(['**/internal/**'])
        spec.commentsAsDescriptions.set(true)
        spec.typeMappingsFromDependencies.set(false)
        spec.operationIncludes.set(['ops/**/*.graphql'])
        spec.operationExcludes.set(['**/draft/**'])
        spec.generateInterface.set(true)
        spec.clientStyle.set('APOLLO_LEGACY')
        spec.clientPackageLayout.set('SPLIT')
        spec.operationPackages.set('SOURCE')
        spec.typePackage.set('example.types')
        spec.fragmentPackage.set('example.parts')
        spec.clientInterface.set('BookClient')
        spec.clientId.set('books')
        spec.clientSchema.set('books-schema')
        spec.duplicateTypes.set('MERGE')
        spec.duplicateOperations.set('DEDUPLICATE')
        spec.deprecatedRequiredInputs.set('ALLOW')

        when:
        def result = Options.fromMap(spec.toOptionMap())

        then:
        result.diagnostics().empty
        result.options() == Options.builder()
                .language(Language.KOTLIN).compatibility(Compatibility.THIRD_PARTY_CODEGEN).mode(Mode.SERVER).packageName('com.example').modelPackage('com.example.m')
                .resolverPackage('com.example.r').namesPackage('com.example.n').generatedAnnotation('com.example.Gen')
                .modelStyle(ModelStyle.BEAN).interfaceTypes(['Node', 'Entity']).sealedAbstractTypes(SealedAbstractTypes.NEVER).inputOmission(InputOmission.ARGUMENT_VALUE)
                .omissionFields(['Pet.*', '*.note']).typeNamePrefix('Pre')
                .typeNameSuffix('Suf').nullableAnnotation('com.example.Nullable').rootContracts(RootContracts.NONE)
                .contractNameTemplate('{Field}Contract').typeContractNameTemplate('{Type}Contract').kotlinSuspend(true)
                .subscriptionReturnType('kotlinx.coroutines.flow.Flow')
                .resolverReturnType('java.util.concurrent.CompletableFuture').asyncResolverFields(['Query'])
                .environmentParameter(true).throwsException(true).optionalForNullable(true)
                .dataFetcherResultFields(['Query.book', 'Book.reviews[]'])
                .directiveAnnotations([auth: 'com.example.Secured("{{role}}")']).contractAnnotations(['com.example.Audited'])
                .modelAnnotations(['com.example.Documented'])
                .typeContracts(TypeContracts.PER_FIELD).resolverFields(['Book.author', '@lazy']).parameterizedFieldResolvers(false)
                .interfaceContracts(true)
                .typeMappings([DateTime: 'java.time.Instant', Url: 'java.net.URI']).nameConstants(NameConstants.TYPES)
                .includes(['**/*.graphqls']).excludes(['**/internal/**']).commentsAsDescriptions(true)
                .operationIncludes(['ops/**/*.graphql']).operationExcludes(['**/draft/**'])
                .typeMappingsFromDependencies(false)
                .generateInterface(true).clientStyle(ClientStyle.APOLLO_LEGACY).clientPackageLayout(ClientPackageLayout.SPLIT)
                .operationPackages(OperationPackages.SOURCE).typePackage('example.types').fragmentPackage('example.parts').clientInterface('BookClient').clientId('books').clientSchema('books-schema')
                .duplicateTypes(DuplicateTypes.MERGE).duplicateOperations(DuplicateOperations.DEDUPLICATE)
                .deprecatedRequiredInputs(DeprecatedRequiredInputs.ALLOW).build()
    }

    def "scalarWireForms is the wire form of the custom scalars of a client"() {
        given:
        def spec = newSpec()
        spec.packageName.set('com.example')
        spec.mode.set('CLIENT')
        spec.scalarWireForms.set([Big: 'STRING', Moment: 'EPOCH_SECONDS'])

        when:
        def result = Options.fromMap(spec.toOptionMap())

        then:
        result.diagnostics().empty
        result.options().scalarWireForms() == [Big: 'STRING', Moment: 'EPOCH_SECONDS']
    }

    def "unmappedScalars and scalarCodecs are the unmapped scalar rule and the codec classes of a client"() {
        given:
        def spec = newSpec()
        spec.packageName.set('com.example')
        spec.mode.set('CLIENT')
        spec.unmappedScalars.set('OBJECT')
        spec.scalarCodecs.set([Color: 'com.example.ColorCodec'])

        when:
        def result = Options.fromMap(spec.toOptionMap())

        then:
        result.diagnostics().empty
        result.options().unmappedScalars() == UnmappedScalars.OBJECT
        result.options().scalarCodecs() == [Color: 'com.example.ColorCodec']
    }

    def "an empty list option is the default of the generator"() {
        given:
        def spec = newSpec()
        spec.packageName.set('com.example')
        spec.includes.set([])

        expect:
        !spec.toOptionMap().keySet().any { it.startsWith('includes') }
        Options.fromMap(spec.toOptionMap()).options().includes() == Options.DEFAULT_INCLUDES
    }

    def "the default includes are the ones of the generator"() {
        expect:
        CodegenSpec.DEFAULT_INCLUDES == Options.DEFAULT_INCLUDES
    }

    private static CodegenSpec newSpec() {
        ProjectBuilder.builder().build().objects.newInstance(CodegenSpec, 'main')
    }

    private static List<Method> optionGetters() {
        CodegenSpec.methods.findAll { it.name.startsWith('get') && it.parameterCount == 0 && !(name(it).capitalize() in NOT_OPTIONS) }
    }

    private static String name(Method getter) {
        getter.name.substring(3).uncapitalize()
    }
}

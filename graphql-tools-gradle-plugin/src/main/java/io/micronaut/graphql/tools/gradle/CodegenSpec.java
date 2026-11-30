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
package io.micronaut.graphql.tools.gradle;

import io.micronaut.graphql.tools.gradle.options.Compatibility;
import io.micronaut.graphql.tools.gradle.options.DuplicateTypes;
import io.micronaut.graphql.tools.gradle.options.InputOmission;
import io.micronaut.graphql.tools.gradle.options.Language;
import io.micronaut.graphql.tools.gradle.options.Mode;
import io.micronaut.graphql.tools.gradle.options.ModelStyle;
import io.micronaut.graphql.tools.gradle.options.NameConstants;
import io.micronaut.graphql.tools.gradle.options.RootContracts;
import io.micronaut.graphql.tools.gradle.options.SealedAbstractTypes;
import io.micronaut.graphql.tools.gradle.options.TypeContracts;
import io.micronaut.graphql.tools.gradle.options.client.ClientPackageLayout;
import io.micronaut.graphql.tools.gradle.options.client.ClientStyle;
import io.micronaut.graphql.tools.gradle.options.client.DeprecatedRequiredInputs;
import io.micronaut.graphql.tools.gradle.options.client.DuplicateOperations;
import io.micronaut.graphql.tools.gradle.options.client.OperationPackages;
import io.micronaut.graphql.tools.gradle.options.client.UnmappedScalars;
import org.gradle.api.Action;
import org.gradle.api.GradleException;
import org.gradle.api.Named;
import org.gradle.api.NamedDomainObjectContainer;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.MapProperty;
import org.gradle.api.provider.Property;

import javax.inject.Inject;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * One code generation: the options of the generator, the schema directories and the output directory. Every option has the name
 * of the component of the generator's {@code Options} record; an option that is not set has the default of the generator, and so does a list option that is empty. An enum
 * option is a property of an enum of {@code io.micronaut.graphql.tools.gradle.options}, for example {@code language = Language.KOTLIN}; the Maven parameters and the generator's
 * option map keep the constant name as a string.
 */
public abstract class CodegenSpec implements Named {

    /** The name of the spec that {@code codegen { }} configures. */
    public static final String MAIN = "main";

    private static final List<String> DEFAULT_INCLUDES = List.of("**/*.graphqls", "**/*.graphql");

    private final String name;

    /**
     * Creates the spec.
     *
     * @param name the name of the spec
     */
    @Inject
    public CodegenSpec(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    /**
     * Whether the spec generates. The default is {@code true}. It switches a spec off, for example by a project property: a disabled
     * spec skips its task, adds no source directory and no runtime dependency, and needs no package name. A build with only named
     * specs needs no setting for {@code main}, which exists only when {@code codegen { }} is called.
     *
     * @return the property
     */
    public abstract Property<Boolean> getEnabled();

    /**
     * Whether the type mappings file of this spec is added to the resources of the main source set, so that it is in the jar and
     * the modules that depend on this one read it. The default is {@code true}. A module has one mappings file, so when several
     * enabled specs publish it, the build fails with the names of the specs: set {@code false} on all but one, for example on the
     * clients of a module that generates one client for each schema.
     *
     * @return the property
     */
    public abstract Property<Boolean> getPublishTypeMappings();

    /**
     * The directories that hold the schema files of this spec. The default is {@code graphqlTools.schemaDirs}.
     *
     * @return the directories
     */
    public abstract ConfigurableFileCollection getSchemaDirs();

    /**
     * The directories that hold the operation documents of client mode. A directory can be outside the project, for example a
     * directory that several clients share. The documents are the files that match {@code operationIncludes} and not
     * {@code operationExcludes}, relative to their directory; the order of the directories and of the files does not change the
     * generated sources. With no directory the task reads the documents from {@code schemaDirs}, so a client whose schema and operations share a directory
     * sets nothing. A directory that is set replaces that default.
     * Server mode does not read them, and they are no input of its task.
     *
     * @return the directories
     */
    public abstract ConfigurableFileCollection getOperationDirs();

    /**
     * The directory that the task writes the generated sources to, and that is added to the main source set. The task recreates it
     * before every run. The default is {@code build/generated/sources/graphqlTools/<name>}.
     *
     * @return the directory
     */
    public abstract DirectoryProperty getOutputDirectory();

    /**
     * The directory that the task writes the generated resources to, and that is added to the resources of the main source set:
     * the type mappings file {@code META-INF/micronaut-graphql-tools/type-mappings.properties} of the module. The task recreates it
     * before every run. The default is {@code build/generated/resources/graphqlTools/<name>}.
     *
     * @return the directory
     */
    public abstract DirectoryProperty getResourcesDirectory();

    /**
     * The generated language: {@code JAVA}, {@code KOTLIN} or {@code GROOVY}. The default is {@code JAVA}, also in a Kotlin or Groovy
     * project, which compiles the generated Java together with its own sources. {@code KOTLIN} writes Kotlin sources into the Kotlin source set and {@code GROOVY} Groovy sources into the Groovy source set.
     *
     * @return the property
     */
    public abstract Property<Language> getLanguage();

    /**
     * A preset that changes the defaults of {@code modelStyle}, {@code resolverReturnType}, {@code environmentParameter} and
     * {@code throwsException}: {@code NONE} (the default) or {@code THIRD_PARTY_CODEGEN}. An option that is set wins.
     *
     * @return the property
     */
    public abstract Property<Compatibility> getCompatibility();

    /**
     * {@code SERVER} (the default) or {@code CLIENT}.
     *
     * @return the property
     */
    public abstract Property<Mode> getMode();

    /**
     * The Java package of the generated sources. Required: the generator reports an error when it is empty.
     *
     * @return the property
     */
    public abstract Property<String> getPackageName();

    /**
     * The package of the models; empty derives it from {@code packageName}.
     *
     * @return the property
     */
    public abstract Property<String> getModelPackage();

    /**
     * The package of the resolver contracts; empty derives it from {@code packageName}.
     *
     * @return the property
     */
    public abstract Property<String> getResolverPackage();

    /**
     * The package of the name constants; empty derives it from {@code packageName}.
     *
     * @return the property
     */
    public abstract Property<String> getNamesPackage();

    /**
     * The class name of the {@code @Generated} annotation; empty for none.
     *
     * @return the property
     */
    public abstract Property<String> getGeneratedAnnotation();

    /**
     * {@code RECORD} (the default, {@code BEAN} with the preset {@code THIRD_PARTY_CODEGEN}) or {@code BEAN}.
     *
     * @return the property
     */
    public abstract Property<ModelStyle> getModelStyle();

    /**
     * The selectors of the object types that are generated as non-sealed interfaces: an SDL type name, or a directive name with a leading @ for every object type that applies it.
     *
     * @return the property
     */
    public abstract ListProperty<String> getInterfaceTypes();

    /**
     * {@code AUTO} (the default) or {@code NEVER}: whether unions and interfaces are sealed interfaces that permit their members.
     *
     * @return the property
     */
    public abstract Property<SealedAbstractTypes> getSealedAbstractTypes();

    /**
     * {@code NONE} (the default) or {@code ARGUMENT_VALUE}: whether a nullable input field is an {@code ArgumentValue}, which tells a
     * left-out field from an explicit {@code null}.
     *
     * @return the property
     */
    public abstract Property<InputOmission> getInputOmission();

    /**
     * The input fields that {@code inputOmission} {@code ARGUMENT_VALUE} applies to, as {@code Type.field} with {@code *} for either part;
     * empty selects every nullable field.
     *
     * @return the property
     */
    public abstract ListProperty<String> getOmissionFields();

    /**
     * The prefix of every generated type name.
     *
     * @return the property
     */
    public abstract Property<String> getTypeNamePrefix();

    /**
     * The suffix of every generated type name.
     *
     * @return the property
     */
    public abstract Property<String> getTypeNameSuffix();

    /**
     * The class name of the annotation on a nullable element; empty for none.
     *
     * @return the property
     */
    public abstract Property<String> getNullableAnnotation();

    /**
     * {@code PER_FIELD} (the default), {@code PER_TYPE} or {@code NONE}: how the resolver contracts of the root types are grouped.
     *
     * @return the property
     */
    public abstract Property<RootContracts> getRootContracts();

    /**
     * The name of a resolver contract, with placeholders; see the generator's {@code Options}.
     *
     * @return the property
     */
    public abstract Property<String> getContractNameTemplate();

    /**
     * The name of a type resolver contract, with placeholders; see the generator's {@code Options}.
     *
     * @return the property
     */
    public abstract Property<String> getTypeContractNameTemplate();

    /**
     * Whether the Kotlin contracts use {@code suspend} functions.
     *
     * @return the property
     */
    public abstract Property<Boolean> getKotlinSuspend();

    /**
     * The class name of the return type of a subscription field.
     *
     * @return the property
     */
    public abstract Property<String> getSubscriptionReturnType();

    /**
     * {@code PLAIN} (the default), {@code COMPLETION_STAGE} or the class name of a generic return type: what a query, mutation or type
     * contract method returns.
     *
     * @return the property
     */
    public abstract Property<String> getResolverReturnType();

    /**
     * The fields whose method returns a {@code CompletionStage} while {@code resolverReturnType} is {@code PLAIN}: an SDL type name,
     * {@code Type.field} or {@code @directive}.
     *
     * @return the property
     */
    public abstract ListProperty<String> getAsyncResolverFields();

    /**
     * Whether every contract method takes the {@code DataFetchingEnvironment} as its last parameter. {@code false} by default.
     *
     * @return the property
     */
    public abstract Property<Boolean> getEnvironmentParameter();

    /**
     * Whether every contract method declares {@code throws Exception}. {@code false} by default, {@code true} with the preset {@code THIRD_PARTY_CODEGEN}.
     *
     * @return the property
     */
    public abstract Property<Boolean> getThrowsException();

    /**
     * Whether a method that returns a nullable type returns an {@code Optional} of it. {@code false} by default.
     *
     * @return the property
     */
    public abstract Property<Boolean> getOptionalForNullable();

    /**
     * The fields whose method returns a {@code DataFetcherResult}: {@code Type.field} wraps the value, {@code Type.field[]} each element
     * of a list.
     *
     * @return the property
     */
    public abstract ListProperty<String> getDataFetcherResultFields();

    /**
     * The annotation that a directive adds to the generated code, keyed by the directive name without {@code @}: the text of an
     * annotation such as {@code com.example.Secured("{{role}}")}, where {@code {{role}}} is the value of the directive argument
     * {@code role}.
     *
     * @return the property
     */
    public abstract MapProperty<String, String> getDirectiveAnnotations();

    /**
     * The annotations that every generated resolver contract gets, as annotation texts without placeholders.
     *
     * @return the property
     */
    public abstract ListProperty<String> getContractAnnotations();

    /**
     * The annotations that every generated enum, interface, union, record and input type gets, as annotation texts without placeholders.
     *
     * @return the property
     */
    public abstract ListProperty<String> getModelAnnotations();

    /**
     * {@code PER_TYPE} (the default), {@code PER_FIELD} or {@code NONE}: how the resolver contracts of the object types are grouped.
     *
     * @return the property
     */
    public abstract Property<TypeContracts> getTypeContracts();

    /**
     * The fields that a type contract resolves although they have no arguments: an SDL type name, {@code Type.field} or
     * {@code @directive}.
     *
     * @return the property
     */
    public abstract ListProperty<String> getResolverFields();

    /**
     * Whether a field with arguments is a method of a type contract. {@code true} by default.
     *
     * @return the property
     */
    public abstract Property<Boolean> getParameterizedFieldResolvers();

    /**
     * Whether the resolver fields of an interface type are one contract of the interface. {@code false} by default.
     *
     * @return the property
     */
    public abstract Property<Boolean> getInterfaceContracts();

    /**
     * The classes of single fields, keyed by the field coordinate {@code Type.field}. A custom scalar is set in {@code scalars}; a key
     * that is a scalar name fails the build.
     *
     * @return the property
     */
    public abstract MapProperty<String, String> getTypeMappings();

    /**
     * What client mode does with a custom scalar that has no Java class: {@code ERROR} (the default) or {@code OBJECT}, which makes it
     * {@code Object} with a warning.
     *
     * @return the property
     */
    public abstract Property<UnmappedScalars> getUnmappedScalars();

    /**
     * The custom scalars of client mode, each with its Java class, wire form and codec: {@code scalars { register("Big") { type =
     * "java.lang.Long"; wireForm = ScalarWireForm.STRING } }}. They are the generator's {@code typeMappings.Big},
     * {@code scalarWireForms.Big} and {@code scalarCodecs.Big}.
     *
     * @return the container
     */
    public abstract NamedDomainObjectContainer<ScalarSpec> getScalars();

    /**
     * Configures the custom scalars.
     *
     * @param action the configuration
     */
    public void scalars(Action<? super NamedDomainObjectContainer<ScalarSpec>> action) {
        action.execute(getScalars());
    }

    /**
     * {@code NONE}, {@code TYPES} or {@code FIELDS} (the default).
     *
     * @return the property
     */
    public abstract Property<NameConstants> getNameConstants();

    /**
     * Whether the type mappings file of each dependency of the project is read. The plugin gives the generator the jars and class
     * directories of the {@code implementation} and {@code compileOnly} dependencies (project dependencies as jars), so a type that a
     * dependency maps needs no {@code typeMappings} entry. The default is {@code true}; with {@code false} the task does not read the
     * dependencies, and they are not an input of the task.
     *
     * @return the property
     */
    public abstract Property<Boolean> getTypeMappingsFromDependencies();

    /**
     * The globs that select the schema files, relative to a schema directory.
     *
     * @return the property
     */
    public abstract ListProperty<String> getIncludes();

    /**
     * The globs that remove schema files from the selection.
     *
     * @return the property
     */
    public abstract ListProperty<String> getExcludes();

    /**
     * Whether comments in the schema become descriptions.
     *
     * @return the property
     */
    public abstract Property<Boolean> getCommentsAsDescriptions();

    /**
     * The globs that select the operation documents of client mode, relative to the directory that holds them.
     *
     * @return the property
     */
    public abstract ListProperty<String> getOperationIncludes();

    /**
     * The globs that remove operation documents from the selection.
     *
     * @return the property
     */
    public abstract ListProperty<String> getOperationExcludes();

    /**
     * Whether client mode also generates a {@code @GraphQLClient} interface with one method for each operation.
     *
     * @return the property
     */
    public abstract Property<Boolean> getGenerateInterface();

    /**
     * The shapes of the generated client: {@code DEFAULT} (the default) or {@code APOLLO_LEGACY}. Client mode only.
     *
     * @return the property
     */
    public abstract Property<ClientStyle> getClientStyle();

    /**
     * Where the generated types of an {@code APOLLO_LEGACY} client are written: {@code FLAT} (the default) or {@code SPLIT}, which writes
     * the inputs, the enums and the scalar codecs to {@link #getTypePackage()} and the fragments to {@link #getFragmentPackage()}.
     *
     * @return the property
     */
    public abstract Property<ClientPackageLayout> getClientPackageLayout();

    /**
     * The package of the request classes of an {@code APOLLO_LEGACY} client: {@code MODEL} (the default) or {@code SOURCE}, which adds the
     * dotted directory of the operation document, relative to its operation directory.
     *
     * @return the property
     */
    public abstract Property<OperationPackages> getOperationPackages();

    /**
     * The package of the inputs, enums and scalar codecs of a {@code SPLIT} client. The default is {@code <modelPackage>.type}.
     *
     * @return the property
     */
    public abstract Property<String> getTypePackage();

    /**
     * The package of the fragments of a {@code SPLIT} client. The default is {@code <modelPackage>.fragment}.
     *
     * @return the property
     */
    public abstract Property<String> getFragmentPackage();

    /**
     * The simple name of the generated interface.
     *
     * @return the property
     */
    public abstract Property<String> getClientInterface();

    /**
     * The service id or the URL of the server, the {@code id} of the annotation of the generated interface.
     *
     * @return the property
     */
    public abstract Property<String> getClientId();

    /**
     * The name of the client schema, the {@code schema} of the annotation of the generated interface.
     *
     * @return the property
     */
    public abstract Property<String> getClientSchema();

    /**
     * What to do with a type defined in more than one schema file: {@code ERROR} (the default), or {@code MERGE} to merge
     * identical definitions.
     *
     * @return the property
     */
    public abstract Property<DuplicateTypes> getDuplicateTypes();

    /**
     * What to do with an operation defined in more than one operation document, in client mode: {@code ERROR} (the default), or
     * {@code DEDUPLICATE} to drop identical definitions.
     *
     * @return the property
     */
    public abstract Property<DuplicateOperations> getDuplicateOperations();

    /**
     * What to do with a deprecated required input field or argument, in client mode: {@code ERROR} (the default), or
     * {@code ALLOW} to pass it with a warning.
     *
     * @return the property
     */
    public abstract Property<DeprecatedRequiredInputs> getDeprecatedRequiredInputs();

    /**
     * The options in their string form: the keys of the generator's {@code Options.fromMap}, only for the options that are set.
     *
     * @return the options, in key order
     */
    Map<String, String> toOptionMap() {
        Map<String, String> map = new TreeMap<>();
        put(map, "language", getLanguage());
        put(map, "compatibility", getCompatibility());
        put(map, "mode", getMode());
        put(map, "packageName", getPackageName());
        put(map, "modelPackage", getModelPackage());
        put(map, "resolverPackage", getResolverPackage());
        put(map, "namesPackage", getNamesPackage());
        put(map, "generatedAnnotation", getGeneratedAnnotation());
        put(map, "modelStyle", getModelStyle());
        putList(map, "interfaceTypes", getInterfaceTypes());
        put(map, "sealedAbstractTypes", getSealedAbstractTypes());
        put(map, "inputOmission", getInputOmission());
        putList(map, "omissionFields", getOmissionFields());
        put(map, "typeNamePrefix", getTypeNamePrefix());
        put(map, "typeNameSuffix", getTypeNameSuffix());
        put(map, "nullableAnnotation", getNullableAnnotation());
        put(map, "rootContracts", getRootContracts());
        put(map, "contractNameTemplate", getContractNameTemplate());
        put(map, "typeContractNameTemplate", getTypeContractNameTemplate());
        put(map, "kotlinSuspend", getKotlinSuspend());
        put(map, "subscriptionReturnType", getSubscriptionReturnType());
        put(map, "resolverReturnType", getResolverReturnType());
        putList(map, "asyncResolverFields", getAsyncResolverFields());
        put(map, "environmentParameter", getEnvironmentParameter());
        put(map, "throwsException", getThrowsException());
        put(map, "optionalForNullable", getOptionalForNullable());
        putList(map, "dataFetcherResultFields", getDataFetcherResultFields());
        getDirectiveAnnotations().getOrElse(Map.of()).forEach((key, value) -> map.put("directiveAnnotations." + key, value));
        putList(map, "contractAnnotations", getContractAnnotations());
        putList(map, "modelAnnotations", getModelAnnotations());
        put(map, "typeContracts", getTypeContracts());
        putList(map, "resolverFields", getResolverFields());
        put(map, "parameterizedFieldResolvers", getParameterizedFieldResolvers());
        put(map, "interfaceContracts", getInterfaceContracts());
        getTypeMappings().getOrElse(Map.of()).forEach((key, value) -> {
            if (!key.contains(".")) {
                throw new GradleException("typeMappings has the key '" + key + "', which is not a field coordinate (Type.field). "
                        + "Set the class of a custom scalar in scalars { register(\"" + key + "\") { type = \"" + value + "\" } }.");
            }
            map.put("typeMappings." + key, value);
        });
        for (ScalarSpec scalar : getScalars()) {
            String scalarName = scalar.getName();
            if (scalar.getType().isPresent()) {
                map.put("typeMappings." + scalarName, scalar.getType().get());
            }
            if (scalar.getWireForm().isPresent()) {
                map.put("scalarWireForms." + scalarName, scalar.getWireForm().get().name());
            }
            if (scalar.getCodec().isPresent()) {
                map.put("scalarCodecs." + scalarName, scalar.getCodec().get());
            }
        }
        put(map, "typeMappingsFromDependencies", getTypeMappingsFromDependencies());
        put(map, "unmappedScalars", getUnmappedScalars());
        put(map, "nameConstants", getNameConstants());
        putList(map, "includes", getIncludes());
        putList(map, "excludes", getExcludes());
        put(map, "commentsAsDescriptions", getCommentsAsDescriptions());
        putList(map, "operationIncludes", getOperationIncludes());
        putList(map, "operationExcludes", getOperationExcludes());
        put(map, "generateInterface", getGenerateInterface());
        put(map, "clientStyle", getClientStyle());
        put(map, "clientPackageLayout", getClientPackageLayout());
        put(map, "operationPackages", getOperationPackages());
        put(map, "typePackage", getTypePackage());
        put(map, "fragmentPackage", getFragmentPackage());
        put(map, "clientInterface", getClientInterface());
        put(map, "clientId", getClientId());
        put(map, "clientSchema", getClientSchema());
        put(map, "duplicateTypes", getDuplicateTypes());
        put(map, "duplicateOperations", getDuplicateOperations());
        put(map, "deprecatedRequiredInputs", getDeprecatedRequiredInputs());
        return map;
    }

    private static void put(Map<String, String> map, String key, Property<?> property) {
        if (property.isPresent()) {
            Object value = property.get();
            map.put(key, value instanceof Enum<?> constant ? constant.name() : String.valueOf(value));
        }
    }

    private static void putList(Map<String, String> map, String key, ListProperty<String> property) {
        List<String> values = property.get();
        if (!values.isEmpty()) {
            map.put(key + ".size", String.valueOf(values.size()));
            for (int i = 0; i < values.size(); i++) {
                map.put(key + "." + i, values.get(i));
            }
        }
    }
}

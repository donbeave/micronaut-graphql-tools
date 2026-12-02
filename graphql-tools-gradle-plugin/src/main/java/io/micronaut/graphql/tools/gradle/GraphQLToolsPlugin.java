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

import io.micronaut.graphql.tools.gradle.options.Language;
import io.micronaut.graphql.tools.gradle.options.Mode;
import org.gradle.api.GradleException;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.artifacts.Configuration;
import org.gradle.api.attributes.Attribute;
import org.gradle.api.attributes.Category;
import org.gradle.api.attributes.LibraryElements;
import org.gradle.api.attributes.Usage;
import org.gradle.api.file.FileCollection;
import org.gradle.api.file.SourceDirectorySet;
import org.gradle.api.plugins.JavaPlugin;
import org.gradle.api.plugins.JavaPluginExtension;
import org.gradle.api.provider.Provider;
import org.gradle.api.tasks.SourceSet;
import org.gradle.api.tasks.TaskProvider;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Locale;
import java.util.Properties;
import java.util.concurrent.Callable;

/**
 * The plugin {@code io.micronaut.graphql.tools}. It adds the {@code graphqlTools} extension, the configurations that resolve the
 * generator (the bucket {@value #CODEGEN_CONFIGURATION} and the resolvable {@value #CODEGEN_CLASSPATH_CONFIGURATION}), one
 * {@link GenerateGraphQLTask} per {@link CodegenSpec}, and the wiring of each task's output into the main source set of the
 * language the spec generates.
 */
public class GraphQLToolsPlugin implements Plugin<Project> {

    /** The id of the plugin. */
    public static final String PLUGIN_ID = "io.micronaut.graphql.tools";

    /** The name of the extension. */
    public static final String EXTENSION_NAME = "graphqlTools";

    /** The name of the bucket configuration that holds the generator dependency. */
    public static final String CODEGEN_CONFIGURATION = "graphqlToolsCodegen";

    /** The name of the resolvable configuration that the generation tasks read the generator classpath from. */
    public static final String CODEGEN_CLASSPATH_CONFIGURATION = "graphqlToolsCodegenClasspath";

    /** The name of the resolvable configuration that holds the jars of the project's dependencies, whose type mappings the generator reads. */
    public static final String DEPENDENCY_CLASSPATH_CONFIGURATION = "graphqlToolsDependencyClasspath";

    private static final String GROUP = "io.micronaut.graphql.tools";
    private static final String CODEGEN_ARTIFACT = "micronaut-graphql-tools-codegen";
    private static final String RUNTIME_ARTIFACT = "micronaut-graphql-tools";
    private static final String CLIENT_ARTIFACT = "micronaut-graphql-tools-client";
    private static final String BINDING_INDEX_MANIFESTS =
            "META-INF/micronaut-graphql-tools/binding-index/**/*.expected";

    @Override
    public void apply(Project project) {
        GraphQLToolsExtension extension = project.getExtensions().create(EXTENSION_NAME, GraphQLToolsExtension.class);
        String version = pluginVersion();
        extension.getAddRuntimeDependency().convention(true);

        Configuration bucket = project.getConfigurations().dependencyScope(CODEGEN_CONFIGURATION, c ->
                c.setDescription("The dependencies of the GraphQL code generator, which runs in an isolated worker.")).get();
        project.getConfigurations().resolvable(CODEGEN_CLASSPATH_CONFIGURATION, c -> {
            c.setDescription("The class path of the GraphQL code generator.");
            c.extendsFrom(bucket);
            c.getAttributes().attribute(Usage.USAGE_ATTRIBUTE, project.getObjects().named(Usage.class, Usage.JAVA_RUNTIME));
            c.getAttributes().attribute(Category.CATEGORY_ATTRIBUTE, project.getObjects().named(Category.class, Category.LIBRARY));
            c.getAttributes().attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE,
                    project.getObjects().named(LibraryElements.class, LibraryElements.JAR));
        });
        project.getConfigurations().resolvable(DEPENDENCY_CLASSPATH_CONFIGURATION, c ->
                c.setDescription("The dependencies of the project, as jars, whose type mappings the GraphQL code generator reads."));
        project.getDependencies().add(CODEGEN_CONFIGURATION, coordinate(CODEGEN_ARTIFACT, version));

        extension.getCodegenSpecs().all(spec -> configure(project, extension, spec));
        CompileTimeWiring.wire(project, extension);

        project.getPluginManager().withPlugin("java", plugin -> {
            configureDependencyClasspath(project);
            extension.getCodegenSpecs().all(spec -> addRuntimeDependency(project, extension, spec, version));
            extension.getCodegenSpecs().all(spec -> wireResources(project, extension, spec));
            wire(project, extension, Language.JAVA, mainSourceSet(project).getJava());
        });
        project.getPluginManager().withPlugin("groovy", plugin -> wire(project, extension, Language.GROOVY, extensionOf(project, "groovy")));
        project.getPluginManager().withPlugin("org.jetbrains.kotlin.jvm", plugin -> wire(project, extension, Language.KOTLIN, extensionOf(project, "kotlin")));
    }

    static FileCollection effectiveSchemaDirs(Project project, GraphQLToolsExtension extension, CodegenSpec spec) {
        return project.files((Callable<FileCollection>) () -> {
            if (spec != null && !spec.getSchemaDirs().getFrom().isEmpty()) {
                return spec.getSchemaDirs();
            }
            if (!extension.getSchemaDirs().getFrom().isEmpty()) {
                return extension.getSchemaDirs();
            }
            return project.files(project.getLayout().getProjectDirectory().dir("src/main/resources/graphql"));
        });
    }

    private static void configure(Project project, GraphQLToolsExtension extension, CodegenSpec spec) {
        // The conventions of the options are set by the spec itself; the language default is Java in every project: a Kotlin or Groovy
        // project that keeps it compiles the Java output (mixed compilation).
        spec.getOutputDirectory().convention(project.getLayout().getBuildDirectory().dir("generated/sources/graphqlTools/" + spec.getName()));
        spec.getResourcesDirectory().convention(project.getLayout().getBuildDirectory().dir("generated/resources/graphqlTools/" + spec.getName()));
        project.getTasks().register(taskName(spec.getName()), GenerateGraphQLTask.class, task -> {
            task.setDescription("Generates sources from the GraphQL schema files of the spec '" + spec.getName() + "'.");
            task.setGroup("build");
            Provider<Boolean> enabled = spec.getEnabled();
            task.onlyIf("the spec '" + spec.getName() + "' is enabled", t -> enabled.get());
            task.getSchemaDirectories().from(effectiveSchemaDirs(project, extension, spec));
            task.getOperationDirectories().from(spec.getMode().map(mode ->
                    mode == Mode.CLIENT ? (FileCollection) spec.getClient().getOperations().getDirs() : project.files()));
            task.getOperationDirectoriesConfigured().set(spec.getMode().zip(spec.getClient().getOperations().getDirs().getElements(),
                    (mode, directories) -> mode == Mode.CLIENT && !directories.isEmpty()));
            task.getOptions().set(project.provider(spec::toOptionMap));
            task.getClientOptionsSetInServerMode().set(project.provider(() ->
                    spec.getMode().get() == Mode.CLIENT ? List.<String>of() : spec.getClient().setPaths()));
            task.getTypeMappingKeys().set(spec.getTypeMappings().map(Map::keySet).orElse(Set.of()));
            task.getPluginVersion().set(pluginVersion());
            task.getResolvedToolsArtifacts().set(project.provider(() -> VersionAlignment.resolved(project)));
            task.getGeneratorClasspath().from(project.getConfigurations().named(CODEGEN_CLASSPATH_CONFIGURATION));
            task.getDependencyClasspath().from(spec.getTypeMappingsFromDependencies().map(read ->
                    read ? (FileCollection) project.getConfigurations().getByName(DEPENDENCY_CLASSPATH_CONFIGURATION) : project.files()));
            task.getOutputDirectory().set(spec.getOutputDirectory());
            task.getResourcesDirectory().set(spec.getResourcesDirectory());
            task.getSpecName().set(spec.getName());
            task.getProtectedDirectories().set(project.provider(() -> PathGuards.protectedDirectories(project, extension, spec)));
            task.getMissingLanguagePlugin().set(spec.getLanguage().map(language -> {
                String id = PathGuards.missingPlugin(project, language);
                return id == null ? "" : id;
            }));
        });
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void configureDependencyClasspath(Project project) {
        Configuration compile = project.getConfigurations().getByName(JavaPlugin.COMPILE_CLASSPATH_CONFIGURATION_NAME);
        project.getConfigurations().named(DEPENDENCY_CLASSPATH_CONFIGURATION, c -> {
            c.extendsFrom(project.getConfigurations().getByName(JavaPlugin.IMPLEMENTATION_CONFIGURATION_NAME),
                    project.getConfigurations().getByName(JavaPlugin.COMPILE_ONLY_CONFIGURATION_NAME));
            // The attributes of compileClasspath include the JVM version, which comes from the Java toolchain: reading a value now would
            // finalize the toolchain while the build is still configuring, so each value is read when the configuration resolves.
            for (Attribute attribute : compile.getAttributes().keySet()) {
                if (!Usage.USAGE_ATTRIBUTE.equals(attribute) && !LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE.equals(attribute)) {
                    c.getAttributes().attributeProvider(attribute, project.provider(() -> compile.getAttributes().getAttribute(attribute)));
                }
            }
            c.getAttributes().attribute(Usage.USAGE_ATTRIBUTE, project.getObjects().named(Usage.class, Usage.JAVA_RUNTIME));
            c.getAttributes().attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE,
                    project.getObjects().named(LibraryElements.class, LibraryElements.JAR));
        });
    }

    private static void wireResources(Project project, GraphQLToolsExtension extension, CodegenSpec spec) {
        TaskProvider<GenerateGraphQLTask> task = project.getTasks().named(taskName(spec.getName()), GenerateGraphQLTask.class);
        Provider<Object> selectedMappings = publishes(spec).map(publish -> {
            if (!publish) {
                return List.of();
            }
            List<String> clashing = extension.getCodegenSpecs().stream().filter(other -> other != spec && publishes(other).get())
                    .map(CodegenSpec::getName).sorted().toList();
            if (!clashing.isEmpty()) {
                throw new GradleException("The specs " + clashing + " and '" + spec.getName()
                        + "' all publish a type mappings file, and a module"
                        + " has one: set publishTypeMappings = false on all but one of them.");
            }
            return spec.getResourcesDirectory().get().getAsFile();
        });
        mainSourceSet(project).getResources().srcDir(project.files(selectedMappings).builtBy(task));

        Provider<Boolean> generatesBindingIndex = spec.getEnabled().zip(spec.getGenerateBindingIndex(), (enabled, generate) -> enabled && generate)
                .zip(spec.getPublishTypeMappings(), (generate, publish) -> generate && !publish);
        Provider<Object> selectedBindingIndexResources = generatesBindingIndex.flatMap(generate -> {
            if (generate) {
                return spec.getResourcesDirectory().map(directory -> (Object) directory.getAsFile());
            }
            return project.provider(() -> (Object) List.of());
        });
        SourceDirectorySet bindingIndexResources = project.getObjects().sourceDirectorySet(
                "graphqlToolsBindingIndex" + spec.getName(), "GraphQL binding-index resources for spec " + spec.getName());
        bindingIndexResources.srcDir(selectedBindingIndexResources);
        bindingIndexResources.include(BINDING_INDEX_MANIFESTS);
        mainSourceSet(project).getResources().source(bindingIndexResources);
    }

    private static Provider<Boolean> publishes(CodegenSpec spec) {
        return spec.getEnabled().zip(spec.getPublishTypeMappings(), (enabled, publish) -> enabled && publish);
    }

    static String taskName(String specName) {
        PathGuards.checkSpecName(specName);
        if (CodegenSpec.MAIN.equals(specName)) {
            return "generateGraphQL";
        }
        return "generate" + specName.substring(0, 1).toUpperCase(Locale.ROOT) + specName.substring(1) + "GraphQL";
    }

    private static void addRuntimeDependency(Project project, GraphQLToolsExtension extension, CodegenSpec spec, String version) {
        Provider<String> notation = extension.getAddRuntimeDependency().zip(spec.getEnabled(), (add, on) -> add && on).flatMap(add -> {
            if (!add) {
                return project.getProviders().provider(() -> null);
            }
            return spec.getMode().map(mode -> coordinate(mode == Mode.CLIENT ? CLIENT_ARTIFACT : RUNTIME_ARTIFACT, version));
        });
        project.getDependencies().addProvider("implementation", notation);
    }

    private static String coordinate(String artifact, String version) {
        return GROUP + ":" + artifact + ":" + version;
    }

    private static SourceSet mainSourceSet(Project project) {
        return project.getExtensions().getByType(JavaPluginExtension.class).getSourceSets().getByName(SourceSet.MAIN_SOURCE_SET_NAME);
    }

    private static SourceDirectorySet extensionOf(Project project, String name) {
        return mainSourceSet(project).getExtensions().findByName(name) instanceof SourceDirectorySet set ? set : null;
    }

    private static void wire(Project project, GraphQLToolsExtension extension, Language language, SourceDirectorySet target) {
        if (target == null) {
            return;
        }
        extension.getCodegenSpecs().all(spec -> {
            TaskProvider<?> task = project.getTasks().named(taskName(spec.getName()));
            Provider<Object> selected = spec.getEnabled().zip(spec.getLanguage(), (on, value) ->
                    on && language == value ? (Object) spec.getOutputDirectory().get().getAsFile() : List.of());
            target.srcDir(project.files(selected).builtBy(task));
        });
    }

    private static String pluginVersion() {
        Properties properties = new Properties();
        try (InputStream in = GraphQLToolsPlugin.class.getResourceAsStream("plugin-version.properties")) {
            if (in == null) {
                throw new IllegalStateException("The plugin jar has no plugin-version.properties");
            }
            properties.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return properties.getProperty("version");
    }
}

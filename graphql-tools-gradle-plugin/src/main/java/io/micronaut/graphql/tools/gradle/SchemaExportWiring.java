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

import org.gradle.api.Action;
import org.gradle.api.GradleException;
import org.gradle.api.Project;
import org.gradle.api.Task;
import org.gradle.api.file.Directory;
import org.gradle.api.plugins.JavaPluginExtension;
import org.gradle.api.provider.Provider;
import org.gradle.api.tasks.JavaExec;
import org.gradle.api.tasks.SourceSet;
import org.gradle.api.tasks.TaskProvider;
import org.gradle.jvm.toolchain.JavaLauncher;
import org.gradle.jvm.toolchain.JavaToolchainService;

import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Registers the task that exports the application schema after its classes are built. */
final class SchemaExportWiring {

    private static final String TASK_NAME = "exportGraphQLSchema";
    private static final String EXPORT_MAIN_CLASS = "io.micronaut.graphql.tools.internal.GraphQLSchemaExportMain";

    private SchemaExportWiring() {
    }

    static void wire(Project project) {
        project.getPluginManager().withPlugin("java", plugin -> {
            JavaPluginExtension java = project.getExtensions().getByType(JavaPluginExtension.class);
            SourceSet main = java.getSourceSets().getByName(SourceSet.MAIN_SOURCE_SET_NAME);
            JavaToolchainService toolchains = project.getExtensions().getByType(JavaToolchainService.class);
            Provider<JavaLauncher> launcher = toolchains.launcherFor(java.getToolchain());
            Provider<Directory> outputDirectory = project.getLayout().getBuildDirectory().dir("graphql-schema");
            TaskProvider<Task> prepareExport = project.getTasks().register("prepareGraphQLSchemaExport", task ->
                    task.doLast("Remove previous schema export files", new ClearSchemaExportFiles(outputDirectory)));
            project.getTasks().register(TASK_NAME, JavaExec.class, task -> {
                task.setGroup("build");
                task.setDescription("Exports the bound GraphQL schema as SDL and introspection JSON.");
                task.getJavaLauncher().convention(launcher);
                task.getMainClass().set(EXPORT_MAIN_CLASS);
                task.setClasspath(main.getRuntimeClasspath());
                task.getArgumentProviders().add(() -> List.of(outputDirectory.get().getAsFile().getAbsolutePath()));
                task.getOutputs().dir(outputDirectory);
                // The bound schema depends on runtime configuration that Gradle cannot model as task inputs.
                task.getOutputs().upToDateWhen(ignored -> false);
                task.dependsOn(main.getClassesTaskName(), prepareExport);
            });
        });
    }

    private static final class ClearSchemaExportFiles implements Action<Task>, Serializable {

        private static final long serialVersionUID = 1L;
        private final Provider<Directory> outputDirectory;

        private ClearSchemaExportFiles(Provider<Directory> outputDirectory) {
            this.outputDirectory = outputDirectory;
        }

        @Override
        public void execute(Task task) {
            Path directory = outputDirectory.get().getAsFile().toPath();
            IOException failure = null;
            try {
                Files.deleteIfExists(directory.resolve("schema.graphqls"));
            } catch (IOException e) {
                failure = new IOException("Could not remove previous GraphQL schema export file "
                        + directory.resolve("schema.graphqls") + ".", e);
            }
            try {
                Files.deleteIfExists(directory.resolve("introspection.json"));
            } catch (IOException e) {
                IOException fileFailure = new IOException("Could not remove previous GraphQL schema export file "
                        + directory.resolve("introspection.json") + ".", e);
                if (failure == null) {
                    failure = fileFailure;
                } else {
                    failure.addSuppressed(fileFailure);
                }
            }
            if (failure != null) {
                throw new GradleException("Could not clear previous GraphQL schema export files.", failure);
            }
        }
    }
}

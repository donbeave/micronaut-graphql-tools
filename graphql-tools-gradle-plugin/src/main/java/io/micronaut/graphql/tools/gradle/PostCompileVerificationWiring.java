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

import org.gradle.api.Project;
import org.gradle.api.plugins.JavaPlugin;
import org.gradle.api.plugins.JavaPluginExtension;
import org.gradle.api.tasks.SourceSet;
import org.gradle.jvm.toolchain.JavaLanguageVersion;
import org.gradle.jvm.toolchain.JavaToolchainSpec;
import org.gradle.jvm.toolchain.JvmImplementation;

/** Registers post-compile verification against the application's runtime class path. */
final class PostCompileVerificationWiring {

    private PostCompileVerificationWiring() {
    }

    static void wire(Project project, String version) {
        project.getPluginManager().withPlugin("java", ignored -> {
            JavaPluginExtension java = project.getExtensions().getByType(JavaPluginExtension.class);
            SourceSet main = java.getSourceSets().getByName(SourceSet.MAIN_SOURCE_SET_NAME);
            JavaToolchainSpec toolchain = java.getToolchain();
            project.getTasks().register("verifyGraphQL", VerifyGraphQLTask.class, task -> {
                task.setDescription("Verifies the compiled GraphQL schema with the application's runtime bindings.");
                task.setGroup("verification");
                task.dependsOn(JavaPlugin.CLASSES_TASK_NAME);
                task.getRuntimeClasspath().from(main.getRuntimeClasspath());
                task.getPluginVersion().set(version);
                task.getResolvedToolsArtifacts().set(project.provider(() -> VersionAlignment.runtime(project)));
                task.getJavaLanguageVersion().convention(toolchain.getLanguageVersion().map(JavaLanguageVersion::asInt));
                task.getJavaVendor().convention(toolchain.getVendor());
                task.getJavaImplementationJ9().convention(toolchain.getImplementation()
                        .map(implementation -> implementation == JvmImplementation.J9));
                task.getJavaNativeImageCapable().convention(toolchain.getNativeImageCapable());
                task.getManifestFile().convention(project.getLayout().getBuildDirectory()
                        .file("reports/graphql-tools/binding.manifest"));
                task.getWorkingDirectory().convention(project.getLayout().getProjectDirectory());
                task.getOutputs().upToDateWhen(ignoredTask -> false);
            });
        });
    }
}

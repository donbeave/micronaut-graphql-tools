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
package io.micronaut.graphql.tools.maven;

import org.apache.maven.artifact.DependencyResolutionRequiredException;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.Component;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.plugins.annotations.ResolutionScope;
import org.apache.maven.project.MavenProject;
import org.apache.maven.toolchain.ToolchainManager;

import java.io.File;
import java.util.List;

/** Exports the GraphQL schema built from the application's runtime beans. */
@Mojo(name = "export-schema", defaultPhase = LifecyclePhase.PROCESS_CLASSES,
        requiresDependencyResolution = ResolutionScope.RUNTIME, threadSafe = true)
public final class ExportSchemaMojo extends AbstractMojo {

    private static final String PROPERTY = "micronaut.graphql.tools.schema.export.";

    @Parameter(defaultValue = "${project}", readonly = true, required = true)
    private MavenProject project;

    @Parameter(defaultValue = "${session}", readonly = true, required = true)
    private MavenSession session;

    @Component(role = ToolchainManager.class)
    private ToolchainManager toolchainManager;

    /** The directory that receives {@code schema.graphqls} and {@code introspection.json}. */
    @Parameter(property = PROPERTY + "output.directory", defaultValue = "${project.build.directory}/graphql-schema")
    private File outputDirectory;

    /** Whether to skip schema export. */
    @Parameter(property = PROPERTY + "skip", defaultValue = "false")
    private boolean skip;

    /** The Java executable to use when the compiler has a toolchain that differs from the active Maven toolchain. */
    @Parameter(property = PROPERTY + "java.executable")
    private String javaExecutable;

    @Override
    public void execute() throws MojoExecutionException {
        if (skip) {
            getLog().info("GraphQL schema export is skipped.");
            return;
        }

        List<String> classpath;
        try {
            classpath = project.getRuntimeClasspathElements();
        } catch (DependencyResolutionRequiredException e) {
            throw new MojoExecutionException("Could not resolve the project runtime class path for GraphQL schema export.", e);
        }
        getLog().info("Exporting the bound GraphQL schema to " + outputDirectory.getAbsolutePath());
        SchemaExportProcess.run(classpath, project.getBasedir(), outputDirectory, javaExecutable, toolchainManager, session, getLog());
    }
}

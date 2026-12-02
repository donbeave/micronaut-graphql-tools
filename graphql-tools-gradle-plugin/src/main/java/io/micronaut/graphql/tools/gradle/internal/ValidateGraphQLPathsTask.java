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
package io.micronaut.graphql.tools.gradle.internal;

import org.gradle.api.DefaultTask;
import org.gradle.api.provider.MapProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.TaskAction;

import java.io.File;

/** Checks materialized paths before Gradle handles a generator task's outputs. */
public abstract class ValidateGraphQLPathsTask extends DefaultTask {

    /** Whether the corresponding generation spec is enabled. */
    @Input
    public abstract Property<Boolean> getSpecEnabled();

    /** The name of the spec, for diagnostics. */
    @Input
    public abstract Property<String> getSpecName();

    /** The project directory used to shorten paths in diagnostics. */
    @Input
    public abstract Property<String> getProjectDirectory();

    /** The generator's source output directory. */
    @Input
    public abstract Property<String> getOutputDirectory();

    /** The generator's resource output directory. */
    @Input
    public abstract Property<String> getResourcesDirectory();

    /** Directories that neither generator output may overlap. */
    @Input
    public abstract MapProperty<String, String> getProtectedDirectories();

    /** Output directories of related plugin tasks that must not overlap either generator output. */
    @Input
    public abstract MapProperty<String, String> getOtherOutputDirectories();

    /** Validates before the output-producing task can inspect, clean, or restore its outputs. */
    @TaskAction
    public void validate() {
        String specName = getSpecName().get();
        String projectDirectory = getProjectDirectory().get();
        File output = new File(getOutputDirectory().get());
        File resources = new File(getResourcesDirectory().get());
        PathValidation.verifyOwnDirectories(specName, projectDirectory, output, resources);
        PathValidation.verifyProjectDirectory(specName, projectDirectory, "output directory", "outputDirectory", output);
        PathValidation.verifyProjectDirectory(specName, projectDirectory, "resources directory", "resourcesDirectory", resources);
        PathValidation.verifyDirectories(specName, projectDirectory, getProtectedDirectories().get(),
                "output directory", "outputDirectory", output);
        PathValidation.verifyDirectories(specName, projectDirectory, getProtectedDirectories().get(),
                "resources directory", "resourcesDirectory", resources);
        PathValidation.verifyOutputDoesNotOverlap(specName, projectDirectory, getOtherOutputDirectories().get(),
                "output directory", "outputDirectory", output);
        PathValidation.verifyOutputDoesNotOverlap(specName, projectDirectory, getOtherOutputDirectories().get(),
                "resources directory", "resourcesDirectory", resources);
    }
}

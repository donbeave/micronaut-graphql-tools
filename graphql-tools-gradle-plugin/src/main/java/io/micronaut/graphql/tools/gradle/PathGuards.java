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

import io.micronaut.graphql.tools.gradle.internal.PathValidation;
import io.micronaut.graphql.tools.gradle.options.Language;
import org.gradle.api.GradleException;
import org.gradle.api.Project;
import org.gradle.api.file.SourceDirectorySet;
import org.gradle.api.plugins.JavaPluginExtension;
import org.gradle.api.tasks.SourceSet;

import java.io.File;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** The checks that run before a generation task deletes its directories, and when a spec is created. */
final class PathGuards {

    private static final Pattern SPEC_NAME = Pattern.compile("[a-z][A-Za-z0-9]*");

    private PathGuards() {
    }

    static void checkSpecName(String name) {
        if (name == null || !SPEC_NAME.matcher(name).matches()) {
            throw new GradleException("The name of a codegen spec must match [a-z][A-Za-z0-9]*: '" + name + "'.");
        }
    }

    // Snapshot user roots before the plugin wires any generated roots to a SourceDirectorySet.
    static Map<String, String> sourceRoots(Project project) {
        Map<String, String> result = new LinkedHashMap<>();
        for (String conventional : new String[] {"java", "groovy", "kotlin", "resources"}) {
            File dir = new File(project.getProjectDir(), "src/main/" + conventional);
            result.put("the source root " + relative(project, dir), path(dir));
        }

        JavaPluginExtension java = project.getExtensions().findByType(JavaPluginExtension.class);
        if (java != null) {
            for (SourceSet sourceSet : java.getSourceSets()) {
                String scope = SourceSet.MAIN_SOURCE_SET_NAME.equals(sourceSet.getName())
                        ? "" : " of source set '" + sourceSet.getName() + "'";
                addRoots(project, result, scope, sourceSet.getAllSource());
                addRoots(project, result, scope, sourceSet.getResources());
                for (String language : new String[] {"java", "groovy", "kotlin"}) {
                    if (sourceSet.getExtensions().findByName(language) instanceof SourceDirectorySet set) {
                        addRoots(project, result, scope, set);
                    }
                }
            }
        }
        return result;
    }

    // Descriptions and absolute paths of inputs, source roots and outputs of other specs.
    static Map<String, String> protectedDirectories(Project project, GraphQLToolsExtension extension, CodegenSpec spec,
                                                    Map<String, String> sourceRoots) {
        Map<String, String> result = new LinkedHashMap<>();
        for (CodegenSpec inputSpec : extension.getCodegenSpecs()) {
            String scope = inputSpec == spec ? "" : " of the spec '" + inputSpec.getName() + "'";
            for (File dir : GraphQLToolsPlugin.effectiveSchemaDirs(project, extension, inputSpec).getFiles()) {
                result.put("the schema directory" + scope + " " + relative(project, dir), path(dir));
            }
            for (File dir : inputSpec.getClient().getOperations().getDirs().getFiles()) {
                result.put("the operation directory" + scope + " " + relative(project, dir), path(dir));
            }
        }
        for (CodegenSpec other : extension.getCodegenSpecs()) {
            if (other != spec) {
                result.put("the output directory of the spec '" + other.getName() + "'", path(other.getOutputDirectory().get().getAsFile()));
                result.put("the resources directory of the spec '" + other.getName() + "'",
                        path(other.getResourcesDirectory().get().getAsFile()));
            }
        }
        result.putAll(sourceRoots);
        return result;
    }

    private static void addRoots(Project project, Map<String, String> result, String scope, SourceDirectorySet set) {
        Set<File> dirs;
        try {
            dirs = set.getSrcDirs();
        } catch (GradleException e) {
            // The wiring reports its own configuration errors when the compile tasks resolve the source set.
            return;
        }
        for (File dir : dirs) {
            result.put("the source root" + scope + " " + relative(project, dir), path(dir));
        }
    }

    static String missingPlugin(Project project, Language language) {
        String id = switch (language) {
            case KOTLIN -> "org.jetbrains.kotlin.jvm";
            case GROOVY -> "groovy";
            default -> null;
        };
        return id == null || project.getPluginManager().hasPlugin(id) ? null : id;
    }

    private static String relative(Project project, File dir) {
        return PathValidation.shown(path(project.getProjectDir()), Path.of(path(dir)));
    }

    static String path(File file) {
        return PathValidation.path(file);
    }
}

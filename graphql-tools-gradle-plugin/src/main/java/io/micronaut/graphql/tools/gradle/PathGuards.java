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
import org.gradle.api.GradleException;
import org.gradle.api.Project;
import org.gradle.api.file.SourceDirectorySet;
import org.gradle.api.plugins.JavaPluginExtension;
import org.gradle.api.tasks.SourceSet;

import java.io.File;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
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

    static String property(String specName, String property) {
        return "graphqlTools." + (CodegenSpec.MAIN.equals(specName) ? "codegen" : "codegen(\"" + specName + "\")") + "." + property;
    }

    // Description to absolute path of what the directories of the spec must not equal or contain.
    static Map<String, String> protectedDirectories(Project project, GraphQLToolsExtension extension, CodegenSpec spec) {
        Map<String, String> result = new LinkedHashMap<>();
        result.put("the project directory", path(project.getProjectDir()));
        for (File dir : GraphQLToolsPlugin.effectiveSchemaDirs(project, extension, spec).getFiles()) {
            result.put("the schema directory " + relative(project, dir), path(dir));
        }
        for (File dir : spec.getClient().getOperations().getDirs().getFiles()) {
            result.put("the operation directory " + relative(project, dir), path(dir));
        }
        for (CodegenSpec other : extension.getCodegenSpecs()) {
            if (other != spec) {
                result.put("the output directory of the spec '" + other.getName() + "'", path(other.getOutputDirectory().get().getAsFile()));
                result.put("the resources directory of the spec '" + other.getName() + "'",
                        path(other.getResourcesDirectory().get().getAsFile()));
            }
        }
        Set<String> generated = new LinkedHashSet<>();
        for (CodegenSpec any : extension.getCodegenSpecs()) {
            generated.add(path(any.getOutputDirectory().get().getAsFile()));
            generated.add(path(any.getResourcesDirectory().get().getAsFile()));
        }
        for (String conventional : new String[] {"java", "groovy", "kotlin", "resources"}) {
            File dir = new File(project.getProjectDir(), "src/main/" + conventional);
            result.put("the source root " + relative(project, dir), path(dir));
        }
        if (project.getExtensions().findByType(JavaPluginExtension.class) != null) {
            SourceSet main = project.getExtensions().getByType(JavaPluginExtension.class).getSourceSets().getByName(SourceSet.MAIN_SOURCE_SET_NAME);
            addRoots(project, result, generated, main.getAllSource());
            addRoots(project, result, generated, main.getResources());
            for (Language language : Language.values()) {
                if (main.getExtensions().findByName(language.name().toLowerCase(java.util.Locale.ROOT)) instanceof SourceDirectorySet set) {
                    addRoots(project, result, generated, set);
                }
            }
        }
        return result;
    }

    private static void addRoots(Project project, Map<String, String> result, Set<String> generated, SourceDirectorySet set) {
        Set<File> dirs;
        try {
            dirs = set.getSrcDirs();
        } catch (GradleException e) {
            // The wiring reports its own configuration errors when the compile tasks resolve the source set.
            return;
        }
        for (File dir : dirs) {
            String path = path(dir);
            if (!generated.contains(path)) {
                result.put("the source root " + relative(project, dir), path);
            }
        }
    }

    // Fails when the directory equals or contains a protected one.
    static void verifyDirectories(String specName, String projectDir, Map<String, String> protectedDirectories,
                                  String outputKind, String property, File directory) {
        Path dir = Path.of(path(directory));
        for (Map.Entry<String, String> entry : protectedDirectories.entrySet()) {
            Path other = Path.of(entry.getValue());
            if (other.startsWith(dir)) {
                String shown = shown(projectDir, dir);
                throw new GradleException("The " + outputKind + " of the spec '" + specName + "' (" + shown + ") "
                        + (other.equals(dir) ? "is " : "holds ") + entry.getKey() + ". Set " + property(specName, property)
                        + " to a directory that only the task writes to, for example build/generated/"
                        + ("outputDirectory".equals(property) ? "sources" : "resources") + "/graphqlTools/" + specName + ".");
            }
        }
    }

    static void verifyOwnDirectories(String specName, String projectDir, File output, File resources) {
        Path out = Path.of(path(output));
        Path res = Path.of(path(resources));
        if (out.startsWith(res) || res.startsWith(out)) {
            throw new GradleException("The output directory of the spec '" + specName + "' (" + shown(projectDir, out) + ") and its resources directory ("
                    + shown(projectDir, res) + ") overlap. Set " + property(specName, "resourcesDirectory") + " to a separate directory.");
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

    private static String shown(String projectDir, Path dir) {
        Path base = Path.of(projectDir);
        return dir.startsWith(base) && !dir.equals(base) ? base.relativize(dir).toString().replace('\\', '/') : dir.toString();
    }

    private static String relative(Project project, File dir) {
        return shown(path(project.getProjectDir()), Path.of(path(dir)));
    }

    private static String path(File file) {
        return file.toPath().toAbsolutePath().normalize().toString();
    }
}

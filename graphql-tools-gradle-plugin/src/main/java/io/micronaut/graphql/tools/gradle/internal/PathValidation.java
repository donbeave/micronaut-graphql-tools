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

import io.micronaut.graphql.tools.gradle.CodegenSpec;
import org.gradle.api.GradleException;

import java.io.File;
import java.nio.file.Path;
import java.util.Map;

/** Pure path checks shared by the task boundary and the generation task's defensive check. */
public final class PathValidation {

    private PathValidation() {
    }

    public static String property(String specName, String property) {
        return "graphqlTools." + (CodegenSpec.MAIN.equals(specName) ? "codegen" : "codegen(\"" + specName + "\")") + "." + property;
    }

    public static void verifyDirectories(String specName, String projectDir, Map<String, String> protectedDirectories,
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
            if (dir.startsWith(other)) {
                throw new GradleException("The " + outputKind + " of the spec '" + specName + "' (" + shown(projectDir, dir) + ") overlaps "
                        + entry.getKey() + " (" + shown(projectDir, other) + "). Set " + property(specName, property)
                        + " to a directory that only the task writes to, for example build/generated/"
                        + ("outputDirectory".equals(property) ? "sources" : "resources") + "/graphqlTools/" + specName + ".");
            }
        }
    }

    public static void verifyProjectDirectory(String specName, String projectDir, String outputKind, String property, File directory) {
        Path dir = Path.of(path(directory));
        Path project = Path.of(projectDir).toAbsolutePath().normalize();
        if (project.startsWith(dir)) {
            throw new GradleException("The " + outputKind + " of the spec '" + specName + "' (" + shown(projectDir, dir) + ") "
                    + (project.equals(dir) ? "is the project directory" : "holds the project directory") + ". Set "
                    + property(specName, property) + " to a directory that only the task writes to, for example build/generated/"
                    + ("outputDirectory".equals(property) ? "sources" : "resources") + "/graphqlTools/" + specName + ".");
        }
    }

    public static void verifyOutputDoesNotOverlap(String specName, String projectDir, Map<String, String> otherOutputs,
                                                  String outputKind, String property, File directory) {
        Path output = Path.of(path(directory));
        for (Map.Entry<String, String> entry : otherOutputs.entrySet()) {
            Path other = Path.of(entry.getValue());
            if (other.startsWith(output) || output.startsWith(other)) {
                throw new GradleException("The " + outputKind + " of the spec '" + specName + "' (" + shown(projectDir, output)
                        + ") overlaps " + entry.getKey() + " (" + shown(projectDir, other) + "). Set "
                        + property(specName, property) + " to a directory that only the task writes to, for example build/generated/"
                        + ("outputDirectory".equals(property) ? "sources" : "resources") + "/graphqlTools/" + specName + ".");
            }
        }
    }

    public static void verifyOwnDirectories(String specName, String projectDir, File output, File resources) {
        Path out = Path.of(path(output));
        Path res = Path.of(path(resources));
        if (out.startsWith(res) || res.startsWith(out)) {
            throw new GradleException("The output directory of the spec '" + specName + "' (" + shown(projectDir, out) + ") and its resources directory ("
                    + shown(projectDir, res) + ") overlap. Set " + property(specName, "resourcesDirectory") + " to a separate directory.");
        }
    }

    public static String shown(String projectDir, Path dir) {
        Path base = Path.of(projectDir);
        return dir.startsWith(base) && !dir.equals(base) ? base.relativize(dir).toString().replace('\\', '/') : dir.toString();
    }

    public static String path(File file) {
        return file.toPath().toAbsolutePath().normalize().toString();
    }
}

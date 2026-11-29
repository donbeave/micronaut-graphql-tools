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

import org.gradle.api.GradleException;
import org.gradle.api.Project;
import org.gradle.api.artifacts.Configuration;
import org.gradle.api.artifacts.result.ResolvedComponentResult;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * The rule that the plugin and every GraphQL tools artifact that the build resolves (the generator, the runtime and client libraries,
 * the processor, the binding) have one version: generated code is compiled against the library of its own version.
 */
final class VersionAlignment {

    private static final String GROUP = "io.micronaut.graphql.tools";
    private static final List<String> CONFIGURATIONS = List.of(GraphQLToolsPlugin.CODEGEN_CLASSPATH_CONFIGURATION, "compileClasspath",
            "annotationProcessor", "kspKotlinProcessorClasspath", "kaptClasspath");

    private VersionAlignment() {
    }

    /**
     * The {@code name:version} of every GraphQL tools component that the configurations of the project resolve, sorted.
     *
     * @param project the project
     * @return the resolved components
     */
    static List<String> resolved(Project project) {
        Set<String> components = new TreeSet<>();
        for (String name : CONFIGURATIONS) {
            Configuration configuration = project.getConfigurations().findByName(name);
            if (configuration == null || !configuration.isCanBeResolved()) {
                continue;
            }
            for (ResolvedComponentResult component : configuration.getIncoming().getResolutionResult().getAllComponents()) {
                if (component.getModuleVersion() != null && GROUP.equals(component.getModuleVersion().getGroup())) {
                    components.add(component.getModuleVersion().getName() + ":" + component.getModuleVersion().getVersion());
                }
            }
        }
        return List.copyOf(components);
    }

    static void verify(String pluginVersion, List<String> resolved) {
        List<String> mismatched = resolved.stream().filter(artifact -> !artifact.endsWith(":" + pluginVersion)).toList();
        if (!mismatched.isEmpty()) {
            throw new GradleException("The GraphQL tools artifacts of this build do not have one version: the plugin " + GraphQLToolsPlugin.PLUGIN_ID
                    + " is " + pluginVersion + " but " + String.join(", ", mismatched.stream().map(a -> a.replace(':', ' ')).toList()) + " resolve to other versions. Import"
                    + " io.micronaut.graphql.tools:micronaut-graphql-tools-bom:" + pluginVersion + " and drop the explicit versions,"
                    + " or use the plugin of the version of the other artifacts.");
        }
    }
}

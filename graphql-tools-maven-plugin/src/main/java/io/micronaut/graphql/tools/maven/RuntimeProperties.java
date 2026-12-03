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

import org.apache.maven.execution.MavenSession;

import java.util.List;
import java.util.Properties;

/** Adds the Micronaut Maven user properties to an application runtime command. */
final class RuntimeProperties {

    private static final String PREFIX = "micronaut.";

    private RuntimeProperties() {
    }

    static void add(MavenSession session, List<String> command) {
        command.addAll(arguments(session == null ? null : session.getUserProperties()));
    }

    /**
     * Only Micronaut application properties are forwarded, so credentials and other build settings never reach application code.
     *
     * @param properties the Maven user properties, may be {@code null}
     * @return the sorted {@code -D} arguments of the {@code micronaut.} properties
     */
    static List<String> arguments(Properties properties) {
        if (properties == null) {
            return List.of();
        }
        return properties.stringPropertyNames().stream().filter(name -> name.startsWith(PREFIX)).sorted()
                .map(name -> "-D" + name + "=" + properties.getProperty(name)).toList();
    }
}

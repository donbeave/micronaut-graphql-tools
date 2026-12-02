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

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/** Captures application runtime properties while excluding properties owned by the build process. */
final class RuntimeProperties {

    private RuntimeProperties() {
    }

    static Map<String, Object> current() {
        Map<String, Object> properties = new LinkedHashMap<>();
        Properties processProperties = System.getProperties();
        processProperties.stringPropertyNames().stream().filter(name -> !buildProperty(name)).sorted()
                .forEach(name -> properties.put(name, processProperties.getProperty(name)));
        return properties;
    }

    private static boolean buildProperty(String name) {
        return name.startsWith("java.") || name.startsWith("jdk.") || name.startsWith("sun.")
                || name.startsWith("org.gradle.") || name.startsWith("gradle.") || name.equals("user.dir");
    }
}

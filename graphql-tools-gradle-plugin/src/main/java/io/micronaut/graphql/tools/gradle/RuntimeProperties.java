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

/** Captures the Micronaut application properties of the build process; no other build process property reaches the application. */
final class RuntimeProperties {

    private static final String PREFIX = "micronaut.";

    private RuntimeProperties() {
    }

    static Map<String, Object> current() {
        return from(System.getProperties());
    }

    static Map<String, Object> from(Properties processProperties) {
        Map<String, Object> properties = new LinkedHashMap<>();
        processProperties.stringPropertyNames().stream().filter(name -> name.startsWith(PREFIX)).sorted()
                .forEach(name -> properties.put(name, processProperties.getProperty(name)));
        return properties;
    }
}

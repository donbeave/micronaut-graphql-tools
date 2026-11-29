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
package example.codegen;

import io.micronaut.core.beans.BeanIntrospection;
import io.micronaut.core.beans.BeanIntrospector;
import io.micronaut.core.beans.BeanProperty;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The manifest of the generated models: each type of the two generated clients with its components, read from the introspections that
 * Micronaut Serialization builds at compile time. The three example suites compile the same generated Java sources, so they share one golden
 * file, and the text is the same on the JVM and in a native image.
 */
class GeneratedModelManifestTest {

    @Test
    void theManifestOfTheGeneratedModelsEqualsTheSharedGoldenFile() throws IOException {
        List<String> lines = BeanIntrospector.SHARED.findIntrospections(reference -> reference.getBeanType().getName().startsWith("example.codegen."))
                .stream()
                .sorted(Comparator.comparing((BeanIntrospection<?> introspection) -> introspection.getBeanType().getName()))
                .map(GeneratedModelManifestTest::line)
                .collect(Collectors.toList());
        try (InputStream golden = getClass().getResourceAsStream("/generated-model-manifest.txt")) {
            assertEquals(new String(golden.readAllBytes(), StandardCharsets.UTF_8), String.join("\n", lines) + "\n");
        }
    }

    private static String line(BeanIntrospection<?> introspection) {
        if (introspection.getBeanType().isEnum()) {
            return introspection.getBeanType().getName() + " "
                    + java.util.Arrays.stream(introspection.getBeanType().getEnumConstants()).map(Object::toString).collect(Collectors.joining(", "));
        }
        return introspection.getBeanType().getName() + "("
                + introspection.getBeanProperties().stream()
                        .map((BeanProperty<?, ?> property) -> property.getName() + ":" + property.asArgument().getTypeString(true))
                        .collect(Collectors.joining(", "))
                + ")";
    }

}

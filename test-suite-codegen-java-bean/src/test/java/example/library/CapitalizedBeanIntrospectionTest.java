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
package example.library;

import example.generated.probe.model.NameProbe;
import io.micronaut.core.beans.BeanIntrospection;
import io.micronaut.core.beans.BeanProperty;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CapitalizedBeanIntrospectionTest {

    @Test
    void introspectionKeepsCapitalizedAndAllCapitalSdlFieldNames() {
        BeanIntrospection<NameProbe> introspection = BeanIntrospection.getIntrospection(NameProbe.class);
        assertAll("BeanIntrospection looks up the SDL field names",
                () -> assertTrue(introspection.getProperty("Name", String.class).isPresent()),
                () -> assertTrue(introspection.getProperty("URL", String.class).isPresent()),
                () -> assertTrue(introspection.getProperty("ALL_CAPS", String.class).isPresent()),
                () -> assertTrue(introspection.getProperty("nAME", String.class).isPresent()),
                () -> assertTrue(introspection.getProperty("title", String.class).isPresent()));

        BeanProperty<NameProbe, String> name = introspection.getProperty("Name", String.class).orElseThrow();
        BeanProperty<NameProbe, String> url = introspection.getProperty("URL", String.class).orElseThrow();
        BeanProperty<NameProbe, String> allCaps = introspection.getProperty("ALL_CAPS", String.class).orElseThrow();
        BeanProperty<NameProbe, String> unusual = introspection.getProperty("nAME", String.class).orElseThrow();
        BeanProperty<NameProbe, String> title = introspection.getProperty("title", String.class).orElseThrow();

        Set<String> propertyNames = introspection.getBeanProperties().stream()
                .map(property -> property.getName()).collect(Collectors.toSet());
        assertAll("BeanIntrospection property names",
                () -> assertEquals(Set.of("Name", "URL", "ALL_CAPS", "nAME", "title"), propertyNames),
                () -> assertTrue(name.isAnnotationPresent(Deprecated.class)));

        NameProbe probe = new NameProbe();
        name.set(probe, "Name value");
        url.set(probe, "URL value");
        allCaps.set(probe, "all caps value");
        unusual.set(probe, "unusual value");
        title.set(probe, "title value");
        assertAll("Bean property access",
                () -> assertEquals("Name value", name.get(probe)),
                () -> assertEquals("Name value", probe.getName()),
                () -> assertEquals("URL value", url.get(probe)),
                () -> assertEquals("all caps value", allCaps.get(probe)),
                () -> assertEquals("unusual value", unusual.get(probe)),
                () -> assertEquals("title value", title.get(probe)),
                () -> assertEquals("title value", probe.getTitle()));
    }
}

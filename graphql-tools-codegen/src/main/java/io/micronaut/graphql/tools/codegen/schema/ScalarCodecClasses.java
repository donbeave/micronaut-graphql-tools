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
package io.micronaut.graphql.tools.codegen.schema;

import io.micronaut.graphql.tools.codegen.Diagnostic;
import io.micronaut.graphql.tools.codegen.Options;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Checks the classes of the option {@code scalarCodecs} that the dependencies of the generator hold: a class must extend
 * {@code ScalarCodec}, be public and neither abstract nor final (the generated bean extends it), and have a public constructor without
 * parameters. A class that the dependencies do not hold, such as one of the
 * module that is being built, cannot be checked here, and the compiler reports it on the generated code.
 */
final class ScalarCodecClasses {

    private static final String SCALAR_CODEC = "io.micronaut.graphql.tools.client.ScalarCodec";

    private ScalarCodecClasses() {
    }

    static void check(Options options, Collection<Path> dependencies, List<Diagnostic> diagnostics) {
        if (options.scalarCodecs().isEmpty() || dependencies.isEmpty()) {
            return;
        }
        List<URL> urls = new ArrayList<>();
        for (Path path : dependencies) {
            try {
                urls.add(path.toUri().toURL());
            } catch (MalformedURLException e) {
                return;
            }
        }
        try (URLClassLoader loader = new URLClassLoader(urls.toArray(URL[]::new), ClassLoader.getPlatformClassLoader())) {
            for (Map.Entry<String, String> entry : new TreeMap<>(options.scalarCodecs()).entrySet()) {
                String problem = problem(loader, entry.getValue());
                if (problem != null) {
                    diagnostics.add(Diagnostic.optionError(Diagnostic.INVALID_SCALAR_CODEC, "scalarCodecs." + entry.getKey(),
                            "The option scalarCodecs." + entry.getKey() + " names the class " + entry.getValue() + ", which " + problem
                                    + ". A codec is a public class that is not final, extends " + SCALAR_CODEC + " and has a public constructor without parameters."));
                }
            }
        } catch (IOException e) {
            // closing the loader failed: the checks have run
        }
    }

    private static String problem(ClassLoader loader, String className) {
        Class<?> type;
        try {
            type = Class.forName(className, false, loader);
        } catch (ClassNotFoundException | LinkageError e) {
            return null;
        }
        boolean codec = false;
        for (Class<?> parent = type.getSuperclass(); parent != null; parent = parent.getSuperclass()) {
            if (parent.getName().equals(SCALAR_CODEC)) {
                codec = true;
            }
        }
        if (!codec) {
            return "does not extend ScalarCodec";
        }
        if (!Modifier.isPublic(type.getModifiers()) || Modifier.isAbstract(type.getModifiers()) || Modifier.isFinal(type.getModifiers())) {
            return "is not public, or is abstract or final";
        }
        try {
            if (!Modifier.isPublic(type.getConstructor().getModifiers())) {
                return "has no public constructor without parameters";
            }
        } catch (NoSuchMethodException e) {
            return "has no public constructor without parameters";
        }
        return null;
    }
}

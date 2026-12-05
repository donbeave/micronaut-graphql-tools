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
package io.micronaut.graphql.tools.codegen.golden;

import groovy.lang.GroovyClassLoader;
import io.micronaut.graphql.tools.codegen.GeneratedFile;
import org.codehaus.groovy.tools.GroovyClass;
import org.codehaus.groovy.control.CompilationFailedException;
import org.codehaus.groovy.control.CompilationUnit;
import org.codehaus.groovy.control.CompilerConfiguration;
import org.codehaus.groovy.control.Phases;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The groovyc on the class path of the tests: all {@code .groovy} files are compiled together to classes in memory.
 */
public final class GroovyInMemoryCompiler implements InMemoryCompiler {

    @Override
    public List<String> compile(List<GeneratedFile> files) {
        try {
            compileToClasses(files);
            return List.of();
        } catch (CompilationFailedException e) {
            return List.of(e.getMessage());
        }
    }

    /**
     * Compiles all files together and returns a class loader over the classes, to check the compiled shape by reflection.
     *
     * @param files the generated sources
     * @return a class loader whose parent is the loader of the tests
     */
    public ClassLoader load(List<GeneratedFile> files) {
        Map<String, byte[]> classes;
        try {
            classes = compileToClasses(files);
        } catch (CompilationFailedException e) {
            throw new AssertionError("The generated sources do not compile:\n" + e.getMessage());
        }
        return new ClassLoader(GroovyInMemoryCompiler.class.getClassLoader()) {
            @Override
            protected Class<?> findClass(String name) throws ClassNotFoundException {
                byte[] bytes = classes.get(name);
                if (bytes == null) {
                    throw new ClassNotFoundException(name + " in " + classes.keySet());
                }
                return defineClass(name, bytes, 0, bytes.length);
            }
        };
    }

    Map<String, byte[]> compileToClasses(List<GeneratedFile> files) {
        CompilerConfiguration configuration = new CompilerConfiguration();
        configuration.setTargetBytecode(CompilerConfiguration.JDK17);
        configuration.setTargetDirectory((String) null);
        try (GroovyClassLoader loader = new GroovyClassLoader(getClass().getClassLoader(), configuration)) {
            CompilationUnit unit = new CompilationUnit(configuration, null, loader);
            for (GeneratedFile file : files) {
                if (file.path().endsWith(".groovy")) {
                    unit.addSource(file.path(), file.content());
                }
            }
            unit.compile(Phases.CLASS_GENERATION);
            Map<String, byte[]> classes = new HashMap<>();
            for (Object compiled : unit.getClasses()) {
                GroovyClass groovyClass = (GroovyClass) compiled;
                classes.put(groovyClass.getName(), groovyClass.getBytes());
            }
            return classes;
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }
}

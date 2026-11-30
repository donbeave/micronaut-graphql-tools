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
package io.micronaut.graphql.tools.codegen

import java.nio.file.Files
import java.nio.file.Path

/**
 * The legacy generator as a test oracle (#967): the compiler of the older generated-types client line, run in a class loader of its own
 * so that nothing of it reaches the class path of the tests. It is available when the build resolved it ({@code codegen.legacy.classpath}).
 */
final class LegacyOracle {

    static boolean available() {
        System.getProperty('codegen.legacy.classpath')
    }

    /**
     * Generates the Java sources of the legacy generator for a schema and some operation documents and returns the names of the types
     * that each operation nests in its request class, by operation name, in the order of the source.
     */
    static Map<String, List<String>> nestedNames(Path schema, List<Path> documents) {
        Path out = Files.createTempDirectory('legacy-oracle')
        def urls = System.getProperty('codegen.legacy.classpath').split(File.pathSeparator).collect { new File(it).toURI().toURL() } as URL[]
        def loader = new URLClassLoader(urls, ClassLoader.platformClassLoader)
        try {
            def args = arguments(loader, schema, documents, out)
            def compiler = loader.loadClass('com.apollographql.apollo.compiler.GraphQLCompiler').getConstructor().newInstance()
            compiler.write(args)
        } finally {
            loader.close()
        }
        Map<String, List<String>> names = new TreeMap<>()
        Files.walk(out).withCloseable { paths ->
            paths.filter { it.toString().endsWith('.java') }.each { file ->
                String text = file.toFile().text
                def request = file.fileName.toString() - '.java'
                if (text.contains('implements Query') || text.contains('implements Mutation') || text.contains('implements Subscription')) {
                    names[request] = declaredTypes(text)
                }
            }
        }
        out.toFile().deleteDir()
        names
    }

    /**
     * Generates the Java sources of the legacy generator for a schema and the operation documents under a root and returns the package
     * of every top-level type that it writes (request classes, inputs, enums and fragments), by simple name. The schema file and the
     * documents are under the root: the legacy generator makes the package of a request class from the directory of its document relative
     * to the root, and puts the inputs, the enums and the fragments in the packages {@code type} and {@code fragment} below the root package.
     */
    static Map<String, String> packages(Path schema, Path root, List<Path> documents) {
        Path out = Files.createTempDirectory('legacy-oracle')
        def urls = System.getProperty('codegen.legacy.classpath').split(File.pathSeparator).collect { new File(it).toURI().toURL() } as URL[]
        def loader = new URLClassLoader(urls, ClassLoader.platformClassLoader)
        try {
            def args = arguments(loader, schema, documents, out, [root.toFile()], true)
            def compiler = loader.loadClass('com.apollographql.apollo.compiler.GraphQLCompiler').getConstructor().newInstance()
            compiler.write(args)
        } finally {
            loader.close()
        }
        Map<String, String> packages = new TreeMap<>()
        Files.walk(out).withCloseable { paths ->
            paths.filter { it.toString().endsWith('.java') }.each { file ->
                def declared = (file.toFile().text =~ /(?m)^package\s+([\w.]+);/)
                packages[file.fileName.toString() - '.java'] = declared.find() ? declared.group(1) : ''
            }
        }
        out.toFile().deleteDir()
        packages
    }

    /**
     * Generates the Java sources of the legacy generator for a schema and the operation documents under a root and returns the names of the
     * types that each fragment class nests, by fragment name, in the order of the source.
     */
    static Map<String, List<String>> fragmentNames(Path schema, Path root, List<Path> documents) {
        Path out = Files.createTempDirectory('legacy-oracle')
        def urls = System.getProperty('codegen.legacy.classpath').split(File.pathSeparator).collect { new File(it).toURI().toURL() } as URL[]
        def loader = new URLClassLoader(urls, ClassLoader.platformClassLoader)
        try {
            def args = arguments(loader, schema, documents, out, [root.toFile()], true)
            def compiler = loader.loadClass('com.apollographql.apollo.compiler.GraphQLCompiler').getConstructor().newInstance()
            compiler.write(args)
        } finally {
            loader.close()
        }
        Map<String, List<String>> names = new TreeMap<>()
        Files.walk(out).withCloseable { paths ->
            paths.filter { it.toString().endsWith('.java') }.each { file ->
                String text = file.toFile().text
                if (text.contains('implements GraphqlFragment')) {
                    names[file.fileName.toString() - '.java'] = declaredTypes(text)
                }
            }
        }
        out.toFile().deleteDir()
        names
    }

    /**
     * Generates the Java sources of the legacy generator for a schema and the operation documents under a root and returns the names of the
     * types that each fragment on an abstract type nests, by fragment name, in the order of the source: the legacy generator writes such a
     * fragment as an interface with a member for each type condition.
     */
    static Map<String, List<String>> fragmentMembers(Path schema, Path root, List<Path> documents) {
        Path out = Files.createTempDirectory('legacy-oracle')
        def urls = System.getProperty('codegen.legacy.classpath').split(File.pathSeparator).collect { new File(it).toURI().toURL() } as URL[]
        def loader = new URLClassLoader(urls, ClassLoader.platformClassLoader)
        try {
            def args = arguments(loader, schema, documents, out, [root.toFile()], true)
            def compiler = loader.loadClass('com.apollographql.apollo.compiler.GraphQLCompiler').getConstructor().newInstance()
            compiler.write(args)
        } finally {
            loader.close()
        }
        Map<String, List<String>> names = new TreeMap<>()
        Files.walk(out).withCloseable { paths ->
            paths.filter { it.toString().endsWith('.java') }.each { file ->
                String text = file.toFile().text
                if (text.contains('interface ' + (file.fileName.toString() - '.java') + ' extends GraphqlFragment')) {
                    names[file.fileName.toString() - '.java'] = declaredMembers(text)
                }
            }
        }
        out.toFile().deleteDir()
        names
    }

    /** The singular that the legacy generator makes of each word. */
    static Map<String, String> singularize(List<String> words) {
        def urls = System.getProperty('codegen.legacy.classpath').split(File.pathSeparator).collect { new File(it).toURI().toURL() } as URL[]
        def loader = new URLClassLoader(urls, ClassLoader.platformClassLoader)
        try {
            def inflector = loader.loadClass('com.apollographql.apollo.compiler.InflectorKt')
            def singularize = inflector.getMethod('singularize', String)
            words.collectEntries { [(it): singularize.invoke(null, it)] }
        } finally {
            loader.close()
        }
    }

    // the members of an interface are declared without modifiers
    private static List<String> declaredMembers(String text) {
        def found = []
        def matcher = text =~ /(?m)^\s+(?:public )?(?:static )?(?:final )?(?:class|interface) (\w+)/
        while (matcher.find()) {
            found << matcher.group(1)
        }
        found
    }

    private static List<String> declaredTypes(String text) {
        def found = []
        def matcher = text =~ /(?m)^\s+public (?:static )?(?:final )?(?:class|interface) (\w+)/
        while (matcher.find()) {
            found << matcher.group(1)
        }
        found
    }

    private static Object arguments(ClassLoader loader, Path schema, List<Path> documents, Path out, List<File> roots = null, boolean byFolder = false) {
        def type = loader.loadClass('com.apollographql.apollo.compiler.GraphQLCompiler$Arguments')
        def marker = loader.loadClass('kotlin.jvm.internal.DefaultConstructorMarker')
        def constructor = type.constructors.find { it.parameterCount == 29 }
        Object[] values = new Object[29]
        values[0] = roots ?: [schema.parent.toFile()]
        values[1] = documents.collect { it.toFile() } as Set
        values[2] = schema.toFile()
        values[3] = out.toFile()
        [8, 13, 15, 16, 17, 18, 20, 23, 24, 25, 26].each { values[it] = false }
        // a package name decides the package of every request class; without one (null, not empty) the root package name and the directory of the document do
        values[byFolder ? 12 : 19] = 'com.example'
        values[byFolder ? 19 : 12] = null
        values[6] = byFolder ? roots[0] : schema.parent.toFile()
        values[7] = out.resolve('metadata.json').toFile()
        int mask = 0
        for (int i = 4; i < 27; i++) {
            if (i != 19 && i != 6 && i != 7 && !(byFolder && i == 12)) {
                mask |= 1 << i
            }
        }
        values[27] = mask
        values[28] = null
        constructor.newInstance(values)
    }
}

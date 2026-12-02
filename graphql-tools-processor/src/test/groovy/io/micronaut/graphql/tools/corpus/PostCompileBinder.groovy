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
package io.micronaut.graphql.tools.corpus

import groovy.transform.CompileStatic

import java.nio.file.Files
import java.nio.file.Path
import java.util.jar.JarEntry
import java.util.jar.JarOutputStream

/** Runs the build-tool launcher with one compiled corpus case in an isolated application class loader. */
@CompileStatic
final class PostCompileBinder {

    private static final String VERIFIER = 'io.micronaut.graphql.tools.internal.PostCompileVerifier'

    PostCompileOutcome bind(BindRequest request) {
        CorpusCase corpusCase = request.corpusCase
        List<URL> urls = ([request.unchecked.classes] + request.unchecked.more).collect { it.toUri().toURL() }
        System.getProperty('java.class.path').split(File.pathSeparator).each {
            File entry = new File(it)
            if (!corpusCase.runtimeWithout.any { String prefix -> entry.name.startsWith(prefix) }) {
                urls.add(entry.toURI().toURL())
            }
        }

        List<String> locations = ["file:${corpusCase.dir.toAbsolutePath()}/*.graphqls".toString()]
        List<Path> jarFiles = corpusCase.jarSchemaFiles()
        if (!jarFiles.empty) {
            Files.createDirectories(request.work)
            Path jar = request.work.resolve('schema-dependency.jar')
            new JarOutputStream(Files.newOutputStream(jar)).withCloseable { JarOutputStream out ->
                out.putNextEntry(new JarEntry('graphql/'))
                out.closeEntry()
                jarFiles.each {
                    out.putNextEntry(new JarEntry("graphql/${it.fileName}".toString()))
                    out.write(Files.readAllBytes(it))
                    out.closeEntry()
                }
            }
            urls.add(jar.toUri().toURL())
            locations.add('classpath*:graphql/**/*.graphqls')
        }

        URLClassLoader loader = new URLClassLoader(urls as URL[], ClassLoader.platformClassLoader)
        Thread thread = Thread.currentThread()
        ClassLoader previous = thread.contextClassLoader
        Path manifest = request.work.resolve('postcompile/binding.manifest')
        try {
            thread.contextClassLoader = loader
            Map<String, Object> properties = (Map<String, Object>) loader.loadClass(CorpusStartup.name)
                    .getMethod('properties', Map, List).invoke(null, corpusCase.config, locations)
            Object result = loader.loadClass(VERIFIER).getMethod('verify', Path, Map, String[])
                    .invoke(null, manifest, properties, corpusCase.environments as String[])
            if (result.getClass().getSimpleName() == 'Failed') {
                return new PostCompileOutcome(false, false, null, (String) result.getClass().getMethod('message').invoke(result))
            }
            if (result.getClass().getSimpleName() == 'Skipped') {
                return new PostCompileOutcome(false, true, null, (String) result.getClass().getMethod('message').invoke(result))
            }
            if (result.getClass().getSimpleName() != 'Verified') {
                throw new IllegalStateException("${VERIFIER} returned ${result.getClass().getName()}")
            }
            String rendered = (String) result.getClass().getMethod('manifest').invoke(result)
            String body = rendered.readLines().findAll { !it.startsWith('#') }.join('\n') + '\n'
            return new PostCompileOutcome(true, false, body, null)
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot call ${VERIFIER} for ${corpusCase.name}", e)
        } finally {
            thread.contextClassLoader = previous
            loader.close()
        }
    }
}

@CompileStatic
final class PostCompileOutcome {

    final boolean bound
    final boolean skipped
    final String manifest
    final String message

    PostCompileOutcome(boolean bound, boolean skipped, String manifest, String message) {
        this.bound = bound
        this.skipped = skipped
        this.manifest = manifest
        this.message = message
    }
}

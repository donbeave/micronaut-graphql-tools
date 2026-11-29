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

import io.micronaut.graphql.tools.codegen.GeneratedFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Objects;
import java.util.Properties;

/**
 * The file {@value #PATH}: it stamps the output of a module with the version of the generator that wrote it, as the property
 * {@value #VERSION_KEY}. The client runtime reads it at startup and compares the version with its own. The generator writes it with
 * every successful run, next to the other generated resources, so the Gradle and the Maven plugin share one writer.
 */
public final class CodegenVersionFile {

    /** The path of the file, relative to a resource root or to the root of a jar. */
    public static final String PATH = "META-INF/micronaut-graphql-tools/codegen.properties";

    /** The property that holds the version of the generator. */
    public static final String VERSION_KEY = "version";

    private static final String VERSION_RESOURCE = "codegen-version.properties";

    private CodegenVersionFile() {
    }

    /**
     * The file for the output of a module, stamped with the version of this generator.
     *
     * @return the file
     */
    public static GeneratedFile of() {
        return of(version());
    }

    /**
     * The file for a given generator version.
     *
     * @param version the version to stamp
     * @return the file
     */
    public static GeneratedFile of(String version) {
        Objects.requireNonNull(version, "version");
        return new GeneratedFile(PATH, "# The version of the generator that wrote the code of this module.\n" + VERSION_KEY + "=" + version + "\n");
    }

    /**
     * The version of this generator, the version of the build that produced its jar.
     *
     * @return the version
     */
    public static String version() {
        Properties properties = new Properties();
        try (InputStream in = CodegenVersionFile.class.getResourceAsStream(VERSION_RESOURCE)) {
            if (in == null) {
                throw new IllegalStateException("The generator jar has no " + VERSION_RESOURCE);
            }
            properties.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return properties.getProperty(VERSION_KEY);
    }
}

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

import java.util.Objects;

/**
 * The text of one schema file and its name.
 *
 * @param path         the path of the file relative to the schema root, with {@code /} separators; it is the origin of the
 *                     definitions in the file and decides the order of the files
 * @param text         the content
 * @param relativePath the path of the file relative to its own directory, with {@code /} separators. It differs from {@code path} for a
 *                     document of one of several operation directories, whose {@code path} starts with the label of the directory.
 *                     The directory of an operation document in it is the package of the request class with the option
 *                     {@code operationPackages} {@code SOURCE}.
 */
public record SchemaSource(String path, String text, String relativePath) {

    /**
     * Creates a source.
     */
    public SchemaSource {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(relativePath, "relativePath");
    }

    /**
     * Creates a source whose path relative to its directory is its path.
     *
     * @param path the path
     * @param text the content
     */
    public SchemaSource(String path, String text) {
        this(path, text, path);
    }
}

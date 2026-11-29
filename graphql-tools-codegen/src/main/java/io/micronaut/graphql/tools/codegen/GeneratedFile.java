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
package io.micronaut.graphql.tools.codegen;

import java.util.Objects;

/**
 * A generated file: a source file, or a resource under {@code META-INF}.
 *
 * @param path    the path relative to the output directory, with {@code /} separators
 * @param content the text of the file
 */
public record GeneratedFile(String path, String content) {

    /**
     * Creates a generated file.
     */
    public GeneratedFile {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(content, "content");
    }

    /**
     * Whether the file is a resource ({@code META-INF/...}) and not a source file. A build plugin puts it under its resource root.
     *
     * @return {@code true} for a resource
     */
    public boolean isResource() {
        return path.startsWith("META-INF/");
    }
}

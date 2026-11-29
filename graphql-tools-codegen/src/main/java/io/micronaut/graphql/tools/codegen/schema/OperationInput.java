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

import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Where the operation documents of client mode come from: the files of a directory or of several directories, files that the caller
 * chose, or text that the caller has read. The documents are read in a defined order, the order of their paths in UTF-8 byte order, so the same documents
 * in any order give the same IR.
 *
 * <p>The files of a directory are those whose path relative to the directory matches a glob of
 * {@link Options#operationIncludes()} and no glob of {@link Options#operationExcludes()}, with the rules of the schema files
 * ({@link SchemaFileSelector}). Files and text are used as given, and the globs do not apply to them. Server mode ignores the
 * input.</p>
 */
public final class OperationInput {

    private static final OperationInput NONE = new OperationInput(null, Map.of(), List.of(), List.of());

    private final Path directory;
    private final Map<String, Path> directories;
    private final List<Path> files;
    private final List<SchemaSource> sources;

    private OperationInput(Path directory, Map<String, Path> directories, List<Path> files, List<SchemaSource> sources) {
        this.directory = directory;
        this.directories = directories;
        this.files = files;
        this.sources = sources;
    }

    /**
     * No document: client mode reports that it has no operation.
     *
     * @return the input
     */
    public static OperationInput none() {
        return NONE;
    }

    /**
     * The documents under a directory, selected by the options {@code operationIncludes} and {@code operationExcludes}. The paths
     * in the IR and in the diagnostics are relative to the directory.
     *
     * @param directory the directory
     * @return the input
     */
    public static OperationInput directory(Path directory) {
        return new OperationInput(Objects.requireNonNull(directory, "directory"), Map.of(), List.of(), List.of());
    }

    /**
     * The documents under several directories, for example a directory of the module and a directory of another project, selected in
     * each by the options {@code operationIncludes} and {@code operationExcludes}. The path of a document in the IR and in the
     * diagnostics is its label, {@code /} and its path relative to its directory (just the relative path for an empty label), so the
     * two files of two operations that have one name are told apart. A file that two directories reach is read once. A directory that
     * selects no document is no problem when another one does; a directory that does not exist is an error.
     *
     * @param directories the directories by label, in any order: the documents are read in the order of their paths
     * @return the input
     */
    public static OperationInput directories(Map<String, Path> directories) {
        Map<String, Path> copy = new LinkedHashMap<>();
        directories.forEach((label, directory) -> copy.put(Objects.requireNonNull(label, "label"),
                Objects.requireNonNull(directory, "directory")));
        return new OperationInput(null, Collections.unmodifiableMap(copy), List.of(), List.of());
    }

    /**
     * Documents that are files. The paths in the IR and in the diagnostics are relative to the closest directory that holds all of
     * them.
     *
     * @param files the files, in any order
     * @return the input
     */
    public static OperationInput files(Collection<Path> files) {
        return new OperationInput(null, Map.of(), List.copyOf(files), List.of());
    }

    /**
     * Documents that the caller has read.
     *
     * @param sources the documents, in any order; the path of a source is its origin and decides the order
     * @return the input
     */
    public static OperationInput sources(Collection<SchemaSource> sources) {
        return new OperationInput(null, Map.of(), List.of(), List.copyOf(sources));
    }

    List<SchemaSource> read(Options options, List<Diagnostic> diagnostics) {
        if (directory != null) {
            return SchemaFiles.readDirectory(SchemaFiles.Kind.OPERATION, directory, options.operationIncludes(),
                    options.operationExcludes(), diagnostics);
        }
        if (!directories.isEmpty()) {
            return SchemaFiles.readDirectories(SchemaFiles.Kind.OPERATION, directories, options.operationIncludes(),
                    options.operationExcludes(), diagnostics);
        }
        if (!files.isEmpty()) {
            return SchemaFiles.readFiles(SchemaFiles.Kind.OPERATION, files, diagnostics);
        }
        return sources;
    }
}

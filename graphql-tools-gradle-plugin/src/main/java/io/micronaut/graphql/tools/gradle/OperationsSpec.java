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
package io.micronaut.graphql.tools.gradle;

import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.provider.ListProperty;

import javax.inject.Inject;
import java.util.List;

/**
 * The operation documents of client mode, in {@code codegen { client { operations { } } }}: the directories that hold them and the
 * globs that select them.
 */
public abstract class OperationsSpec {

    static final List<String> DEFAULT_INCLUDES = List.of("**/*.graphql");

    /**
     * Creates the operation documents with the default includes.
     */
    @Inject
    public OperationsSpec() {
        getIncludes().convention(DEFAULT_INCLUDES);
    }

    /**
     * The directories that hold the operation documents. A directory can be outside the project, for example a directory that several
     * clients share. The documents are the files that match {@code includes} and not {@code excludes}, relative to their directory; the
     * order of the directories and of the files does not change the generated sources. With no directory the task reads the documents
     * from {@code schemaDirs}, so a client whose schema and operations share a directory sets nothing. A directory that is set replaces
     * that default. Server mode does not read them, and a directory that is set there fails the build.
     *
     * @return the directories
     */
    public abstract ConfigurableFileCollection getDirs();

    /**
     * The globs that select the operation documents, relative to the directory that holds them. The default is {@code **}{@code /*.graphql}.
     *
     * @return the property
     */
    public abstract ListProperty<String> getIncludes();

    /**
     * The globs that remove operation documents from the selection.
     *
     * @return the property
     */
    public abstract ListProperty<String> getExcludes();
}

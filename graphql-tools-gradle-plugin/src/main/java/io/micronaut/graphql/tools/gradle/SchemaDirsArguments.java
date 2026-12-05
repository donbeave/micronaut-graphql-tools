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
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.InputFiles;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.process.CommandLineArgumentProvider;

import java.util.List;

/**
 * The options of the compile-time processor for one compiler: the schema directories and the module directory. Only the content of
 * the schema directories (by relative path) and the style of the argument are inputs of the compile task. The directories themselves are
 * absolute in the arguments, which are not inputs, so the cache key of the task is the same in every checkout directory and a schema
 * edit reruns it.
 */
public abstract class SchemaDirsArguments implements CommandLineArgumentProvider {

    public SchemaDirsArguments() {
        getStyle().convention(Style.ANNOTATION_PROCESSOR);
    }

    /** How the compiler takes an option. */
    public enum Style {
        /** {@code -Akey=value}, for javac and kapt. */
        ANNOTATION_PROCESSOR("-A"),
        /** {@code -Dkey=value}, a system property of the forked Groovy compiler. */
        SYSTEM_PROPERTY("-D"),
        /** {@code key=value} with the directories relative to the module and no module directory, for KSP, which keeps its options in the task inputs. */
        PLAIN("");

        private final String prefix;

        Style(String prefix) {
            this.prefix = prefix;
        }
    }

    /**
     * The schema directories.
     *
     * @return the directories
     */
    @InputFiles
    @PathSensitive(PathSensitivity.RELATIVE)
    public abstract ConfigurableFileCollection getDirs();

    /**
     * The project directory of the module that sets the schema directories.
     *
     * @return the directory
     */
    @Internal
    public abstract DirectoryProperty getModuleDir();

    /**
     * How the options are written.
     *
     * @return the style
     */
    @Input
    public abstract Property<Style> getStyle();

    @Override
    public Iterable<String> asArguments() {
        String prefix = getStyle().get().prefix;
        if (getStyle().get() == Style.PLAIN) {
            return List.of(CompileTimeWiring.SCHEMA_DIRS + "=" + CompileTimeWiring.joinedRelative(getDirs().getFiles(), getModuleDir().get().getAsFile()));
        }
        return List.of(
                prefix + CompileTimeWiring.SCHEMA_DIRS + "=" + CompileTimeWiring.joined(getDirs().getFiles()),
                prefix + CompileTimeWiring.MODULE_DIR + "=" + getModuleDir().get().getAsFile().getAbsolutePath());
    }
}

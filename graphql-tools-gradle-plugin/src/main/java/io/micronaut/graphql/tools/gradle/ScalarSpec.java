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

import io.micronaut.graphql.tools.gradle.options.client.ScalarWireForm;
import org.gradle.api.Named;
import org.gradle.api.provider.Property;

import javax.inject.Inject;

/**
 * The settings of one custom scalar of client mode, in {@code codegen { scalars { register("Name") { } } }}: the Java class, the
 * wire form and the codec class. A scalar may set only some of them, for example only {@code wireForm} when a dependency's mappings
 * file gives the class.
 */
public abstract class ScalarSpec implements Named {

    private final String name;

    /**
     * Creates the spec.
     *
     * @param name the SDL name of the scalar
     */
    @Inject
    public ScalarSpec(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    /**
     * The qualified name of the Java class of the scalar.
     *
     * @return the property
     */
    public abstract Property<String> getType();

    /**
     * How the scalar is read and written as JSON: {@code STRING}, {@code NUMBER}, {@code NUMBER_OR_STRING}, {@code EPOCH_MILLIS} or
     * {@code EPOCH_SECONDS}. Empty by default, plus the presets of the generator.
     *
     * @return the property
     */
    public abstract Property<ScalarWireForm> getWireForm();

    /**
     * The qualified name of a {@code ScalarCodec} subclass with a public constructor without parameters. It replaces the generated
     * wire codec.
     *
     * @return the property
     */
    public abstract Property<String> getCodec();
}

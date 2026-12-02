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
package io.micronaut.graphql.tools.client.internal;

import io.micronaut.core.annotation.Internal;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Reads each record of the result of a client in the style {@code APOLLO_LEGACY} that is a fragment at most once for one JSON object. The
 * deserializer of a record that spreads fragments reads each of them from the same object, and a fragment that spreads fragments does the
 * same, so a graph of fragments in which several fragments spread the same ones would read an object a number of times that grows with the
 * depth of the graph. A {@link Scope} is the memory of one object: a read that a spread starts finds it again and takes the value that is
 * already there. A read of another object, or a read that no spread starts, has a scope of its own.
 *
 * <p><b>Audience.</b> Internal. Not API. Called by generated code only.</p>
 */
@Internal
public final class FragmentReads {

    private static final ThreadLocal<Scope> SPREAD = new ThreadLocal<>();

    private FragmentReads() {
    }

    /**
     * One read of a record from an object.
     *
     * @param <T> the record
     */
    @FunctionalInterface
    public interface Read<T> {

        /**
         * @return the record
         * @throws IOException if the object cannot be read
         */
        T read() throws IOException;
    }

    /**
     * The reads of one object.
     */
    public static final class Scope {

        private final Object node;
        private final Map<Class<?>, Object> known = new HashMap<>();

        private Scope(Object node) {
            this.node = node;
        }

        /**
         * Reads a fragment that the object spreads and that has a deserializer with a scope of its own: the value of the first read is
         * returned without a new read, and a read that is made reaches the deserializer of the fragment, which takes this scope.
         *
         * @param type the fragment
         * @param read the read of the fragment from the object of this scope
         * @param <T>  the fragment
         * @return the fragment
         * @throws IOException if the object cannot be read
         */
        public <T> T spread(Class<T> type, Read<T> read) throws IOException {
            Object value = known.get(type);
            if (value == null) {
                SPREAD.set(this);
                try {
                    value = read.read();
                } finally {
                    SPREAD.remove();
                }
                known.put(type, value);
            }
            return type.cast(value);
        }

        /**
         * Reads a fragment that the object spreads and that is a plain record: the value of the first read is returned without a new read.
         *
         * @param type the fragment
         * @param read the read of the fragment from the object of this scope
         * @param <T>  the fragment
         * @return the fragment
         * @throws IOException if the object cannot be read
         */
        public <T> T value(Class<T> type, Read<T> read) throws IOException {
            Object value = known.get(type);
            if (value == null) {
                value = read.read();
                known.put(type, value);
            }
            return type.cast(value);
        }
    }

    /**
     * One read of a record that has a scope.
     *
     * @param <T> the record
     */
    @FunctionalInterface
    public interface Body<T> {

        /**
         * @param scope the reads of the object
         * @return the record
         * @throws IOException if the object cannot be read
         */
        T read(Scope scope) throws IOException;
    }

    /**
     * Gives a read of a record its scope: the one that a spread of the same object started, or a new one for the object.
     *
     * @param node the JSON object that is read
     * @param body the read, which gets the scope of the object
     * @param <T>  the record
     * @return the record
     * @throws IOException if the object cannot be read
     */
    public static <T> T once(Object node, Body<T> body) throws IOException {
        Scope scope = SPREAD.get();
        SPREAD.remove();
        if (scope == null || !(scope.node == node || scope.node.equals(node))) {
            scope = new Scope(node);
        }
        return body.read(scope);
    }
}

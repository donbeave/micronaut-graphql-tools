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
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Reads each record of the result of a client in the style {@code APOLLO_LEGACY} that spreads fragments at most once for one JSON object. The
 * deserializer of such a record reads each fragment that it spreads from the same object, and a fragment that spreads fragments does the
 * same, so a graph of fragments in which several fragments spread the same ones would read an object a number of times that grows with the
 * depth of the graph. The memory of a read lasts as long as the outermost read of the thread and is dropped when it ends.
 *
 * <p><b>Audience.</b> Internal. Not API. Called by generated code only.</p>
 */
@Internal
public final class FragmentReads {

    private static final ThreadLocal<Map<Object, Map<Class<?>, Object>>> READS = new ThreadLocal<>();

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
     * Reads a record of the object once: the second call for the same object and record returns the first value.
     *
     * @param node the JSON object, compared by identity
     * @param type the record
     * @param read the read that runs when the object has not been read as the record yet
     * @param <T>  the record
     * @return the record
     * @throws IOException if the object cannot be read
     */
    public static <T> T once(Object node, Class<T> type, Read<T> read) throws IOException {
        Map<Object, Map<Class<?>, Object>> reads = READS.get();
        boolean outermost = reads == null;
        if (outermost) {
            reads = new IdentityHashMap<>();
            READS.set(reads);
        }
        try {
            Map<Class<?>, Object> known = reads.computeIfAbsent(node, key -> new HashMap<>());
            Object value = known.get(type);
            if (value == null) {
                value = read.read();
                known.put(type, value);
            }
            return type.cast(value);
        } finally {
            if (outermost) {
                READS.remove();
            }
        }
    }
}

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
package io.micronaut.graphql.tools.client.internal

import spock.lang.Specification

class FragmentReadsSpec extends Specification {

    def 'a spread of the same object looks the fragment up before it reads it'() {
        given:
        def node = [id: 1]
        int reads = 0

        when:
        def values = FragmentReads.once(node, { scope ->
            [scope.spread(Integer) { reads++; 7 }, scope.spread(Integer) { reads++; 8 }]
        } as FragmentReads.Body)

        then:
        values == [7, 7]
        reads == 1
    }

    def 'a plain fragment is read once for the object as well'() {
        given:
        def node = [id: 1]
        int reads = 0

        when:
        def values = FragmentReads.once(node, { scope ->
            [scope.value(Integer) { reads++; 7 }, scope.value(Integer) { reads++; 8 }]
        } as FragmentReads.Body)

        then:
        values == [7, 7]
        reads == 1
    }

    def 'the deserializer that a spread reaches takes the scope of the spread'() {
        given:
        def node = [id: 1]
        def inner = null

        when:
        def outer = null
        FragmentReads.once(node, { scope ->
            outer = scope
            scope.spread(String) { FragmentReads.once(node, { s -> inner = s; 'x' } as FragmentReads.Body) }
        } as FragmentReads.Body)

        then:
        inner.is(outer)
    }

    def 'a read of another object has a scope of its own'() {
        given:
        def parent = [id: 1]
        def child = [id: 2]
        def inner = null

        when:
        def outer = null
        FragmentReads.once(parent, { scope ->
            outer = scope
            scope.spread(String) { FragmentReads.once(child, { s -> inner = s; 'x' } as FragmentReads.Body) }
        } as FragmentReads.Body)

        then:
        !inner.is(outer)
    }

    def 'a failed read leaves no scope behind for the next read'() {
        given:
        def node = [id: 1]
        def first = null

        when:
        FragmentReads.once(node, { scope ->
            first = scope
            scope.spread(String) { throw new IOException('boom') }
        } as FragmentReads.Body)

        then:
        thrown(IOException)

        when:
        def second = null
        FragmentReads.once(node, { scope -> second = scope; 5 } as FragmentReads.Body)

        then:
        second != null
        !second.is(first)
    }
}

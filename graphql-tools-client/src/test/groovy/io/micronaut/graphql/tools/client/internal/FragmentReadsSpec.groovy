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

    def 'a spread of the same object reads a fragment once'() {
        given:
        def node = [id: 1]
        int reads = 0

        when:
        def first = FragmentReads.once(node, String, { scope ->
            def a = scope.spread { FragmentReads.once(node, Integer, { reads++; 7 }) }
            def b = scope.spread { FragmentReads.once(node, Integer, { reads++; 8 }) }
            "${a}${b}".toString()
        })

        then:
        first == '77'
        reads == 1
    }

    def 'a read of another object has a scope of its own'() {
        given:
        def parent = [id: 1]
        def child = [id: 2]

        when:
        def values = FragmentReads.once(parent, String, { scope ->
            def inParent = scope.spread { FragmentReads.once(parent, Integer, { 1 }) }
            def inChild = scope.spread { FragmentReads.once(child, Integer, { 2 }) }
            [inParent, inChild]
        } as FragmentReads.Body)

        then:
        values == [1, 2]
    }

    def 'a failed read leaves no scope behind for the next read'() {
        given:
        def node = [id: 1]

        when:
        FragmentReads.once(node, String, { scope ->
            scope.spread { throw new IOException('boom') }
        } as FragmentReads.Body)

        then:
        thrown(IOException)

        when:
        int reads = 0
        def value = FragmentReads.once(node, Integer, { reads++; 5 } as FragmentReads.Body)

        then:
        value == 5
        reads == 1
    }
}

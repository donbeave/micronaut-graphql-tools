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
package example.client

import example.branching.model.BranchingBooksQuery
import io.micronaut.serde.ObjectMapper
import io.micronaut.test.extensions.spock.annotation.MicronautTest
import jakarta.inject.Inject
import spock.lang.Specification
import spock.lang.Timeout

@MicronautTest
class BranchingFragmentsTest extends Specification {

    @Inject
    ObjectMapper mapper

    @Timeout(20)
    def 'a branching graph of fragments is decoded once per fragment'() {
        when:
        BranchingBooksQuery.Data data = mapper.readValue('{"allBooks":[{"id":"1","title":"T"}]}', BranchingBooksQuery.Data)
        def book = data.allBooks().get(0)
        def a = book.fragments().branchA20()
        def b = book.fragments().branchA19()
        def five = a.fragments().branchA19().fragments().branchA18().fragments().branchA17().fragments().branchA16().fragments().branchA15().fragments().branchA14().fragments().branchA13().fragments().branchA12().fragments().branchA11().fragments().branchA10().fragments().branchA9().fragments().branchA8().fragments().branchA7().fragments().branchA6().fragments().branchA5()

        then:
        a.fragments().branchA19().is(b)
        five.fragments().branchA3().is(five.fragments().branchA4().fragments().branchA3())
        five.fragments().branchA3().fragments().branchA1().is(five.fragments().branchA4().fragments().branchA2().fragments().branchA1())
        five.fragments().branchA3().fragments().branchA2().fragments().branchA1().is(five.fragments().branchA4().fragments().branchA2().fragments().branchA1())
        a.fragments().branchA18().is(b.fragments().branchA18())
        a.fragments().branchA18().is(a.fragments().branchA19().fragments().branchA18())
        a.fragments().branchA19().fragments().branchA18().fragments().branchA17().fragments().branchA16().fragments().branchA15().fragments().branchA14().fragments().branchA13().fragments().branchA12().fragments().branchA11().fragments().branchA10().fragments().branchA9().fragments().branchA8().fragments().branchA7().fragments().branchA6().fragments().branchA5().fragments().branchA4().fragments().branchA3().fragments().branchA2().fragments().branchA0().id() == '1'
    }
}

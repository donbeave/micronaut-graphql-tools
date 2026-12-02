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
        def a = data.allBooks().get(0).fragments().branchA20()
        def b = data.allBooks().get(0).fragments().branchB20()

        then:
        a.fragments().branchA19().is(b.fragments().branchA19())
        a.fragments().branchB19().is(b.fragments().branchB19())
        a.fragments().branchA19().fragments().branchA18().is(a.fragments().branchB19().fragments().branchA18())
    }
}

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
package example.client;

import example.branching.model.BranchA19;
import example.branching.model.BranchA20;
import example.branching.model.BranchA5;
import example.branching.model.BranchingBooksQuery;
import io.micronaut.serde.ObjectMapper;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

/**
 * A graph of fragments of depth 20 in which every fragment spreads the two fragments below it (a Fibonacci-shaped graph, which stays under the field limit of the validator) decodes each fragment once for an object.
 */
@MicronautTest
class BranchingFragmentsTest {

    @Inject
    ObjectMapper mapper;

    @Test
    void aBranchingGraphOfFragmentsIsDecodedOncePerFragment() {
        BranchingBooksQuery.Data data = assertTimeoutPreemptively(Duration.ofSeconds(20), () -> mapper.readValue(
                "{\"allBooks\":[{\"id\":\"1\",\"title\":\"T\"}]}", BranchingBooksQuery.Data.class));

        BranchingBooksQuery.AllBook book = data.allBooks().get(0);
        BranchA20 a = book.fragments().branchA20();
        BranchA19 b = book.fragments().branchA19();
        assertSame(b, a.fragments().branchA19());
        assertSame(b.fragments().branchA18(), a.fragments().branchA18());
        assertSame(a.fragments().branchA18(), a.fragments().branchA19().fragments().branchA18());
        BranchA5 five = book.fragments().branchA20().fragments().branchA19().fragments().branchA18().fragments().branchA17().fragments()
                .branchA16().fragments().branchA15().fragments().branchA14().fragments().branchA13().fragments().branchA12().fragments()
                .branchA11().fragments().branchA10().fragments().branchA9().fragments().branchA8().fragments().branchA7().fragments()
                .branchA6().fragments().branchA5();
        assertSame(five.fragments().branchA3(), five.fragments().branchA4().fragments().branchA3());
        assertSame(five.fragments().branchA3().fragments().branchA1(), five.fragments().branchA4().fragments().branchA2().fragments().branchA1());
        assertSame(five.fragments().branchA3().fragments().branchA2().fragments().branchA1(), five.fragments().branchA4().fragments().branchA2().fragments().branchA1());
        assertEquals("1", a.fragments().branchA19().fragments().branchA18().fragments().branchA17().fragments().branchA16().fragments().branchA15().fragments().branchA14().fragments().branchA13().fragments().branchA12().fragments().branchA11().fragments().branchA10().fragments().branchA9().fragments().branchA8().fragments().branchA7().fragments().branchA6().fragments().branchA5().fragments().branchA4().fragments().branchA3().fragments().branchA2().fragments().branchA0().id());
    }
}

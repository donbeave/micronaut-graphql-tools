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

import example.branching.model.BranchA15;
import example.branching.model.BranchB15;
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
 * A graph of fragments of depth 15 in which every fragment spreads the two fragments below it decodes each fragment once for an object.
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
        BranchA15 a = book.fragments().branchA15();
        BranchB15 b = book.fragments().branchB15();
        assertSame(a.fragments().branchA14(), b.fragments().branchA14());
        assertSame(a.fragments().branchB14(), b.fragments().branchB14());
        assertSame(a.fragments().branchA14().fragments().branchA13(), a.fragments().branchB14().fragments().branchA13());
        assertEquals("1", a.fragments().branchA14().fragments().branchA13().fragments().branchA12().fragments().branchA11().fragments().branchA10().fragments().branchA9().fragments().branchA8().fragments().branchA7().fragments().branchA6().fragments().branchA5().fragments().branchA4().fragments().branchA3().fragments().branchA2().fragments().branchA1().fragments().branchA0().id());
    }
}

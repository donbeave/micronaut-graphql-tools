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

import example.wallclock.WallClockReading;
import io.micronaut.serde.ObjectMapper;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A scalar mapped to {@code LocalDateTime} keeps the wall clock of an offset date-time with a codec of the build.
 */
@MicronautTest
class WallClockScalarTest {

    @Inject
    ObjectMapper mapper;

    @Test
    void aCodecOfTheBuildKeepsTheWallClockOfAnOffsetDateTime() throws IOException {
        // tag::wall-clock[]
        LocalDateTime expected = LocalDateTime.parse("2020-01-02T03:04:05");

        for (String text : new String[] {"2020-01-02T03:04:05+02:00", "2020-01-02T03:04:05Z", "2020-01-02T03:04:05-05:00", "2020-01-02T03:04:05"}) {
            WallClockReading reading = mapper.readValue("{\"moment\":\"" + text + "\"}", WallClockReading.class);

            assertEquals(expected, reading.moment());
        }
        assertEquals("{\"moment\":\"2020-01-02T03:04:05\"}", mapper.writeValueAsString(new WallClockReading(expected)));
        // end::wall-clock[]
    }
}

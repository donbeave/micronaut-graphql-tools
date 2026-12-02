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
package example.wallclock;

import example.codegen.WallClockCodec;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.inject.Singleton;

import java.time.LocalDateTime;

/**
 * A record that names {@link WallClockCodec} the way the generated records name a codec of {@code scalarCodecs}.
 */
@Serdeable
public record WallClockReading(
        @Serdeable.Serializable(using = Wire.class) @Serdeable.Deserializable(using = Wire.class) LocalDateTime moment) {

    /** The bean that stands for the generated {@code <Scalar>Wire} class. */
    @Singleton
    public static final class Wire extends WallClockCodec {
    }
}

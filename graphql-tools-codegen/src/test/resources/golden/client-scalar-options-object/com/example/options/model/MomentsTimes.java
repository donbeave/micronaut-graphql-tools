package com.example.options.model;

import io.micronaut.serde.annotation.Serdeable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import javax.annotation.processing.Generated;

@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
public record MomentsTimes(
        @Serdeable.Serializable(using = StampWire.class) @Serdeable.Deserializable(using = StampWire.class) OffsetDateTime stamp,
        @Serdeable.Serializable(using = LocalWire.class) @Serdeable.Deserializable(using = LocalWire.class) LocalDateTime local,
        @Serdeable.Serializable(using = MomentWire.class) @Serdeable.Deserializable(using = MomentWire.class) Instant moment,
        @Serdeable.Serializable(using = ZonedWire.class) @Serdeable.Deserializable(using = ZonedWire.class) ZonedDateTime zoned
) {
}

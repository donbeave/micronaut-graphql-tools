package com.example.first.model;

import io.micronaut.serde.annotation.Serdeable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jspecify.annotations.Nullable;

@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
public record EchoEcho(
        @Serdeable.Serializable(using = YearMonthWire.class) @Serdeable.Deserializable(using = YearMonthWire.class) YearMonth month,
        @Serdeable.Serializable(using = DecimalWire.class) @Serdeable.Deserializable(using = DecimalWire.class) BigDecimal amount,
        @Serdeable.Serializable(using = BigWire.class) @Serdeable.Deserializable(using = BigWire.class) Long big,
        Instant moment,
        @Serdeable.Serializable(using = YearMonthWire.class) @Serdeable.Deserializable(using = YearMonthWire.class) @Nullable List<YearMonth> months
) {
}

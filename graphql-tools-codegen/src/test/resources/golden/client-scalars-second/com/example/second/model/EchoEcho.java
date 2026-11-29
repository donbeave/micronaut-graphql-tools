package com.example.second.model;

import io.micronaut.serde.annotation.Serdeable;
import java.math.BigDecimal;
import java.math.BigInteger;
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
        @Serdeable.Serializable(using = BigWire.class) @Serdeable.Deserializable(using = BigWire.class) BigInteger big,
        @Serdeable.Serializable(using = MomentWire.class) @Serdeable.Deserializable(using = MomentWire.class) Instant moment,
        @Serdeable.Serializable(using = YearMonthWire.class) @Serdeable.Deserializable(using = YearMonthWire.class) @Nullable List<YearMonth> months
) {
}

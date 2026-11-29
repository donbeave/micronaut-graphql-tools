package com.example.second.model;

import io.micronaut.serde.annotation.Serdeable;
import java.math.BigInteger;
import java.time.YearMonth;
import javax.annotation.processing.Generated;

@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
public record StoreStore(
        @Serdeable.Serializable(using = YearMonthWire.class) @Serdeable.Deserializable(using = YearMonthWire.class) YearMonth month,
        @Serdeable.Serializable(using = BigWire.class) @Serdeable.Deserializable(using = BigWire.class) BigInteger big
) {
}

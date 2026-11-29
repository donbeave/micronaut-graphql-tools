package com.example.first.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.micronaut.graphql.tools.client.InputValue;
import io.micronaut.serde.annotation.Serdeable;
import java.time.YearMonth;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
@JsonInclude(JsonInclude.Include.NON_ABSENT)
public record ReadingInput(
        @Serdeable.Serializable(using = YearMonthWire.class) @Serdeable.Deserializable(using = YearMonthWire.class) InputValue<YearMonth> month,
        @Serdeable.Serializable(using = BigWire.class) @Serdeable.Deserializable(using = BigWire.class) InputValue<Long> big,
        @Serdeable.Serializable(using = YearMonthWire.class) @Serdeable.Deserializable(using = YearMonthWire.class) InputValue<List<YearMonth>> months
) {
}

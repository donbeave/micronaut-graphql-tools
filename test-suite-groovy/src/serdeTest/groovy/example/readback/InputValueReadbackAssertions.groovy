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
package example.readback

import example.readback.standard.model.InputValueReadbackInput
import example.readback.standard.model.ReadbackChoice
import example.readback.standard.model.ReadbackChildInput
import example.readback.standard.model.ReadInputValuesVariables
import groovy.transform.CompileStatic
import io.micronaut.core.type.Argument
import io.micronaut.graphql.tools.client.InputValue
import io.micronaut.serde.ObjectMapper

import java.time.YearMonth
import java.util.Objects

/** The generated-record assertions used by the Groovy Serde tests and native client smoke test. */
@CompileStatic
final class InputValueReadbackAssertions {

    private static final String VALUES_JSON = '{"text":"readback","clear":null,"choice":"FIRST","nested":{"text":"nested"},' +
            '"texts":["one",null,"two"],"choices":["FIRST",null,"SECOND"],' +
            '"nestedList":[{"text":"child"},null,{}],"month":"2024-03","months":["2024-04",null],"defaulted":8}'
    private static final String NULLS_JSON = '{"text":null,"clear":null,"missing":null,"choice":null,"nested":null,"texts":null,' +
            '"choices":null,"nestedList":null,"month":null,"months":null,"defaulted":null}'

    static int verify(ObjectMapper mapper) {
        verifyStandardInput(mapper)
        verifyLegacyInput(mapper)
        verifyVariables(mapper)
        verifyMalformedMonth(mapper)
        4
    }

    private static void verifyStandardInput(ObjectMapper mapper) {
        InputValueReadbackInput omitted = read(mapper, '{}', InputValueReadbackInput)
        assertDefaultStates(omitted)
        assert mapper.writeValueAsString(omitted) == '{}'
        InputValueReadbackInput explicitNulls = read(mapper, NULLS_JSON, InputValueReadbackInput)
        assertNullStates(explicitNulls)
        assert mapper.writeValueAsString(explicitNulls) == NULLS_JSON
        InputValueReadbackInput values = read(mapper, VALUES_JSON, InputValueReadbackInput)
        assertValueStates(values)
        InputValueReadbackInput expected = expectedStandard()
        assert Objects.equals(values, expected)
        assert mapper.writeValueAsString(values) == VALUES_JSON
        assert Objects.equals(read(mapper, mapper.writeValueAsString(expected), InputValueReadbackInput), expected)
    }

    private static void verifyLegacyInput(ObjectMapper mapper) {
        example.readback.legacy.model.InputValueReadbackInput omitted = read(mapper, '{}',
                example.readback.legacy.model.InputValueReadbackInput)
        assertDefaultStates(omitted)
        assert mapper.writeValueAsString(omitted) == '{}'
        example.readback.legacy.model.InputValueReadbackInput explicitNulls = read(mapper, NULLS_JSON,
                example.readback.legacy.model.InputValueReadbackInput)
        assertNullStates(explicitNulls)
        assert mapper.writeValueAsString(explicitNulls) == NULLS_JSON
        example.readback.legacy.model.InputValueReadbackInput values = read(mapper, VALUES_JSON,
                example.readback.legacy.model.InputValueReadbackInput)
        assertValueStates(values)
        example.readback.legacy.model.InputValueReadbackInput expected = expectedLegacy()
        assert Objects.equals(values, expected)
        assert mapper.writeValueAsString(values) == VALUES_JSON
        assert Objects.equals(read(mapper, mapper.writeValueAsString(expected),
                example.readback.legacy.model.InputValueReadbackInput), expected)
    }

    private static void verifyVariables(ObjectMapper mapper) {
        ReadInputValuesVariables omitted = read(mapper, '{}', ReadInputValuesVariables)
        assert Objects.equals(omitted.input(), InputValue.omitted())
        assert Objects.equals(omitted.limit(), InputValue.omitted())
        assert mapper.writeValueAsString(omitted) == '{}'
        ReadInputValuesVariables explicitNulls = read(mapper, '{"input":null,"limit":null}', ReadInputValuesVariables)
        assert Objects.equals(explicitNulls.input(), InputValue.nullValue())
        assert Objects.equals(explicitNulls.limit(), InputValue.nullValue())
        assert mapper.writeValueAsString(explicitNulls) == '{"input":null,"limit":null}'
        String variablesJson = '{"input":' + VALUES_JSON + ',"limit":9}'
        ReadInputValuesVariables values = read(mapper, variablesJson, ReadInputValuesVariables)
        assert Objects.equals(values.input(), InputValue.of(expectedStandard()))
        assert Objects.equals(values.limit(), InputValue.of(9))
        assert mapper.writeValueAsString(values) == variablesJson
        assert Objects.equals(read(mapper, mapper.writeValueAsString(values), ReadInputValuesVariables), values)

        example.readback.legacy.model.ReadInputValuesQuery.Variables legacyOmitted = read(mapper, '{}',
                example.readback.legacy.model.ReadInputValuesQuery.Variables)
        assert Objects.equals(legacyOmitted.input(), InputValue.omitted())
        assert Objects.equals(legacyOmitted.limit(), InputValue.omitted())
        assert mapper.writeValueAsString(legacyOmitted) == '{}'
        example.readback.legacy.model.ReadInputValuesQuery.Variables legacyNulls = read(mapper,
                '{"input":null,"limit":null}', example.readback.legacy.model.ReadInputValuesQuery.Variables)
        assert Objects.equals(legacyNulls.input(), InputValue.nullValue())
        assert Objects.equals(legacyNulls.limit(), InputValue.nullValue())
        assert mapper.writeValueAsString(legacyNulls) == '{"input":null,"limit":null}'
        example.readback.legacy.model.ReadInputValuesQuery.Variables legacyValues = read(mapper, variablesJson,
                example.readback.legacy.model.ReadInputValuesQuery.Variables)
        assert Objects.equals(legacyValues.input(), InputValue.of(expectedLegacy()))
        assert Objects.equals(legacyValues.limit(), InputValue.of(9))
        assert mapper.writeValueAsString(legacyValues) == variablesJson
        assert Objects.equals(read(mapper, mapper.writeValueAsString(legacyValues),
                example.readback.legacy.model.ReadInputValuesQuery.Variables), legacyValues)
    }

    private static void verifyMalformedMonth(ObjectMapper mapper) {
        InputValueReadbackInput valid = read(mapper, '{"month":"2024-03"}', InputValueReadbackInput)
        assert Objects.equals(valid.month(), InputValue.of(YearMonth.of(2024, 3)))
        try {
            read(mapper, '{"month":"March"}', InputValueReadbackInput)
        } catch (Exception expected) {
            return
        }
        throw new AssertionError('A malformed wire month should fail to decode')
    }

    private static <T> T read(ObjectMapper mapper, String json, Class<T> type) {
        mapper.readValue(json, Argument.of(type))
    }

    private static void assertDefaultStates(InputValueReadbackInput input) {
        assert Objects.equals(input.text(), InputValue.omitted())
        assert Objects.equals(input.clear(), InputValue.omitted())
        assert Objects.equals(input.missing(), InputValue.omitted())
        assert Objects.equals(input.choice(), InputValue.omitted())
        assert Objects.equals(input.nested(), InputValue.omitted())
        assert Objects.equals(input.texts(), InputValue.omitted())
        assert Objects.equals(input.choices(), InputValue.omitted())
        assert Objects.equals(input.nestedList(), InputValue.omitted())
        assert Objects.equals(input.month(), InputValue.omitted())
        assert Objects.equals(input.months(), InputValue.omitted())
        assert Objects.equals(input.defaulted(), InputValue.omitted())
    }

    private static void assertNullStates(InputValueReadbackInput input) {
        assert Objects.equals(input.text(), InputValue.nullValue())
        assert Objects.equals(input.clear(), InputValue.nullValue())
        assert Objects.equals(input.missing(), InputValue.nullValue())
        assert Objects.equals(input.choice(), InputValue.nullValue())
        assert Objects.equals(input.nested(), InputValue.nullValue())
        assert Objects.equals(input.texts(), InputValue.nullValue())
        assert Objects.equals(input.choices(), InputValue.nullValue())
        assert Objects.equals(input.nestedList(), InputValue.nullValue())
        assert Objects.equals(input.month(), InputValue.nullValue())
        assert Objects.equals(input.months(), InputValue.nullValue())
        assert Objects.equals(input.defaulted(), InputValue.nullValue())
    }

    private static void assertValueStates(InputValueReadbackInput input) {
        assert Objects.equals(input.text(), InputValue.of('readback'))
        assert Objects.equals(input.clear(), InputValue.nullValue())
        assert Objects.equals(input.missing(), InputValue.omitted())
        assert Objects.equals(input.choice(), InputValue.of(ReadbackChoice.FIRST))
        assert Objects.equals(input.nested(), InputValue.of(new ReadbackChildInput(InputValue.of('nested'))))
        assert Objects.equals(input.texts(), InputValue.of(Arrays.asList('one', null, 'two')))
        assert Objects.equals(input.choices(), InputValue.of(Arrays.asList(ReadbackChoice.FIRST, null, ReadbackChoice.SECOND)))
        assert Objects.equals(input.nestedList(), InputValue.of(Arrays.asList(new ReadbackChildInput(InputValue.of('child')), null,
                new ReadbackChildInput(InputValue.omitted()))))
        assert Objects.equals(input.month(), InputValue.of(YearMonth.of(2024, 3)))
        assert Objects.equals(input.months(), InputValue.of(Arrays.asList(YearMonth.of(2024, 4), null)))
        assert Objects.equals(input.defaulted(), InputValue.of(8))
        assert input.nestedList().getRequired()[2].text() == InputValue.omitted()
    }

    private static InputValueReadbackInput expectedStandard() {
        new InputValueReadbackInput(InputValue.of('readback'), InputValue.nullValue(), InputValue.omitted(),
                InputValue.of(ReadbackChoice.FIRST),
                InputValue.of(new ReadbackChildInput(InputValue.of('nested'))), InputValue.of(Arrays.asList('one', null, 'two')),
                InputValue.of(Arrays.asList(ReadbackChoice.FIRST, null, ReadbackChoice.SECOND)),
                InputValue.of(Arrays.asList(new ReadbackChildInput(InputValue.of('child')), null,
                        new ReadbackChildInput(InputValue.omitted()))), InputValue.of(YearMonth.of(2024, 3)),
                InputValue.of(Arrays.asList(YearMonth.of(2024, 4), null)), InputValue.of(8))
    }

    private static example.readback.legacy.model.InputValueReadbackInput expectedLegacy() {
        new example.readback.legacy.model.InputValueReadbackInput(InputValue.of('readback'), InputValue.nullValue(), InputValue.omitted(),
                InputValue.of(example.readback.legacy.model.ReadbackChoice.FIRST),
                InputValue.of(new example.readback.legacy.model.ReadbackChildInput(InputValue.of('nested'))),
                InputValue.of(Arrays.asList('one', null, 'two')),
                InputValue.of(Arrays.asList(example.readback.legacy.model.ReadbackChoice.FIRST, null,
                        example.readback.legacy.model.ReadbackChoice.SECOND)),
                InputValue.of(Arrays.asList(new example.readback.legacy.model.ReadbackChildInput(InputValue.of('child')), null,
                        new example.readback.legacy.model.ReadbackChildInput(InputValue.omitted()))),
                InputValue.of(YearMonth.of(2024, 3)), InputValue.of(Arrays.asList(YearMonth.of(2024, 4), null)), InputValue.of(8))
    }

    private static void assertDefaultStates(example.readback.legacy.model.InputValueReadbackInput input) {
        assert Objects.equals(input.text(), InputValue.omitted())
        assert Objects.equals(input.clear(), InputValue.omitted())
        assert Objects.equals(input.missing(), InputValue.omitted())
        assert Objects.equals(input.choice(), InputValue.omitted())
        assert Objects.equals(input.nested(), InputValue.omitted())
        assert Objects.equals(input.texts(), InputValue.omitted())
        assert Objects.equals(input.choices(), InputValue.omitted())
        assert Objects.equals(input.nestedList(), InputValue.omitted())
        assert Objects.equals(input.month(), InputValue.omitted())
        assert Objects.equals(input.months(), InputValue.omitted())
        assert Objects.equals(input.defaulted(), InputValue.omitted())
    }

    private static void assertNullStates(example.readback.legacy.model.InputValueReadbackInput input) {
        assert Objects.equals(input.text(), InputValue.nullValue())
        assert Objects.equals(input.clear(), InputValue.nullValue())
        assert Objects.equals(input.missing(), InputValue.nullValue())
        assert Objects.equals(input.choice(), InputValue.nullValue())
        assert Objects.equals(input.nested(), InputValue.nullValue())
        assert Objects.equals(input.texts(), InputValue.nullValue())
        assert Objects.equals(input.choices(), InputValue.nullValue())
        assert Objects.equals(input.nestedList(), InputValue.nullValue())
        assert Objects.equals(input.month(), InputValue.nullValue())
        assert Objects.equals(input.months(), InputValue.nullValue())
        assert Objects.equals(input.defaulted(), InputValue.nullValue())
    }

    private static void assertValueStates(example.readback.legacy.model.InputValueReadbackInput input) {
        assert Objects.equals(input.text(), InputValue.of('readback'))
        assert Objects.equals(input.clear(), InputValue.nullValue())
        assert Objects.equals(input.missing(), InputValue.omitted())
        assert Objects.equals(input.choice(), InputValue.of(example.readback.legacy.model.ReadbackChoice.FIRST))
        assert Objects.equals(input.nested(), InputValue.of(new example.readback.legacy.model.ReadbackChildInput(InputValue.of('nested'))))
        assert Objects.equals(input.texts(), InputValue.of(Arrays.asList('one', null, 'two')))
        assert Objects.equals(input.choices(), InputValue.of(Arrays.asList(example.readback.legacy.model.ReadbackChoice.FIRST, null,
                example.readback.legacy.model.ReadbackChoice.SECOND)))
        assert Objects.equals(input.nestedList(), InputValue.of(Arrays.asList(
                new example.readback.legacy.model.ReadbackChildInput(InputValue.of('child')), null,
                new example.readback.legacy.model.ReadbackChildInput(InputValue.omitted()))))
        assert Objects.equals(input.month(), InputValue.of(YearMonth.of(2024, 3)))
        assert Objects.equals(input.months(), InputValue.of(Arrays.asList(YearMonth.of(2024, 4), null)))
        assert Objects.equals(input.defaulted(), InputValue.of(8))
        assert input.nestedList().getRequired()[2].text() == InputValue.omitted()
    }
}

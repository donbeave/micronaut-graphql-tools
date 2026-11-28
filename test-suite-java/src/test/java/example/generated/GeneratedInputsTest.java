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
package example.generated;

import io.micronaut.graphql.tools.testing.GraphQLTester;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// The tester is test-time code, so this test runs on the JVM only.
@DisabledInNativeImage
@MicronautTest(environments = GeneratedInputsFixtures.GENERATED_INPUTS)
class GeneratedInputsTest {

    @Inject
    GraphQLTester tester;

    @Test
    void aPlainInputRecordBindsAndConverts() {
        tester.request("query($input: Contact!) { describeContact(input: $input) }")
                .variable("input", Map.of("name", "Ada", "nickname", "A", "age", 36, "priority", "HIGH", "count", 3,
                        "tags", List.of("x", "y"), "address", Map.of("street", "Main", "city", "Town")))
                .execute()
                .assertNoErrors()
                .assertPath("describeContact",
                        "name=Ada nickname=A age=36 priority=HIGH count=3 tags=[x, y] address=Main/Town");
    }

    @Test
    void aLeftOutFieldTakesItsDefaultAndAPlainNullableFieldIsNull() {
        tester.request("query($input: Contact!) { describeContact(input: $input) }")
                .variable("input", Map.of("name", "Ada", "address", Map.of("street", "Main")))
                .execute()
                .assertNoErrors()
                .assertPath("describeContact",
                        "name=Ada nickname=null age=null priority=LOW count=1 tags=null address=Main/omitted");
    }

    @Test
    void aPlainNullableFieldDoesNotTellAnExplicitNullFromALeftOutField() {
        Map<String, Object> input = new LinkedHashMap<>();
        input.put("name", "Ada");
        input.put("nickname", null);
        tester.request("query($input: Contact!) { describeContact(input: $input) }").variable("input", input).execute()
                .assertNoErrors()
                .assertPath("describeContact", "name=Ada nickname=null age=null priority=LOW count=1 tags=null address=null");
    }

    @Test
    void anOmissionTrackingInputTellsAnAbsentFieldFromAnExplicitNullInAMutation() {
        Map<String, Object> patch = new LinkedHashMap<>();
        patch.put("name", null);
        patch.put("tags", List.of("a"));
        patch.put("rank", 2);
        tester.request("mutation($patch: ContactPatch!) { patchContact(patch: $patch) }").variable("patch", patch).execute()
                .assertNoErrors()
                .assertPath("patchContact", "name=null nickname=omitted tags=[a] address=omitted rank=2");
    }

    @Test
    void anOmissionTrackingInputInAnInlineLiteralTellsAnAbsentFieldFromAnExplicitNull() {
        tester.execute("mutation { patchContact(patch: {nickname: null, rank: 1}) }").assertNoErrors()
                .assertPath("patchContact", "name=omitted nickname=null tags=omitted address=omitted rank=1");
    }

    @Test
    void aNestedOmissionTrackingFieldTellsAnAbsentFieldFromAnExplicitNull() {
        Map<String, Object> left = new HashMap<>();
        left.put("street", "Main");
        Map<String, Object> explicit = new HashMap<>();
        explicit.put("street", "Main");
        explicit.put("city", null);
        tester.request("mutation($patch: ContactPatch!) { patchContact(patch: $patch) }")
                .variable("patch", Map.of("address", left, "rank", 1)).execute().assertNoErrors()
                .assertPath("patchContact", "name=omitted nickname=omitted tags=omitted address=Main/omitted rank=1");
        tester.request("mutation($patch: ContactPatch!) { patchContact(patch: $patch) }")
                .variable("patch", Map.of("address", explicit, "rank", 1)).execute().assertNoErrors()
                .assertPath("patchContact", "name=omitted nickname=omitted tags=omitted address=Main/null rank=1");
    }

    @Test
    void twoEqualInputsAreEqualAndHaveTheSameHashCode() {
        tester.request("query($first: Contact!, $second: Contact!) { same: sameContact(first: $first, second: $second) }")
                .variable("first", Map.of("name", "Ada", "tags", List.of("x"), "address", Map.of("street", "Main")))
                .variable("second", Map.of("name", "Ada", "tags", List.of("x"), "address", Map.of("street", "Main")))
                .execute().assertNoErrors().assertPath("same", true);
        tester.request("query($first: Contact!, $second: Contact!) { same: sameContact(first: $first, second: $second) }")
                .variable("first", Map.of("name", "Ada"))
                .variable("second", Map.of("name", "Bob"))
                .execute().assertNoErrors().assertPath("same", false);
    }

}

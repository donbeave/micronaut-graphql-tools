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
package io.micronaut.graphql.tools.corpus

import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import groovy.transform.CompileStatic

/** The query and JSON result expected from one successfully started corpus case. */
@CompileStatic
final class ExecutionExpectation {

    final String query
    final Map<String, Object> expectedResult

    private ExecutionExpectation(String query, Map<String, Object> expectedResult) {
        this.query = query
        this.expectedResult = Collections.unmodifiableMap(new LinkedHashMap<>(expectedResult))
    }

    static ExecutionExpectation parse(String query, String json) {
        Object parsed
        try {
            parsed = new JsonSlurper().parseText(json)
        } catch (RuntimeException e) {
            throw new IllegalArgumentException('is not valid JSON', e)
        }
        if (!(parsed instanceof Map)) {
            throw new IllegalArgumentException('must be a JSON object')
        }
        return new ExecutionExpectation(query, (Map<String, Object>) parsed)
    }

    boolean matches(Map<String, Object> result) {
        if (result == null) {
            return false
        }
        Object actual = new JsonSlurper().parseText(JsonOutput.toJson(result))
        return expectedResult == actual
    }

}

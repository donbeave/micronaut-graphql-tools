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
import groovy.transform.CompileStatic

import java.math.BigDecimal

/** The query and JSON result expected from one successfully started corpus case. */
@CompileStatic
final class ExecutionExpectation {

    static final int MAX_NESTING_DEPTH = 128

    final String query
    final Map<String, Object> expectedResult

    static final class SerializedResult {
        final String json
        final Map<String, Object> value

        private SerializedResult(String json, Map<String, Object> value) {
            this.json = json
            this.value = value
        }
    }

    private ExecutionExpectation(String query, Map<String, Object> expectedResult) {
        this.query = query
        this.expectedResult = Collections.unmodifiableMap(new LinkedHashMap<>(expectedResult))
    }

    static ExecutionExpectation parse(String query, String json) {
        Map<String, Object> parsed = parseObject(json)
        return new ExecutionExpectation(query, parsed)
    }

    /** Compares JSON objects without relying on source formatting or losing integer precision. */
    static boolean sameJsonObject(String left, String right) {
        if (left == null || right == null) {
            return false
        }
        try {
            return sameJsonValue(parseObject(left), parseObject(right))
        } catch (IllegalArgumentException ignored) {
            return false
        }
    }

    /** Serializes once, then validates the exact JSON text and retains its parsed value for comparison. */
    static SerializedResult serialize(Map<String, Object> result) {
        if (result == null) {
            return null
        }
        String json
        try {
            json = JsonOutput.toJson(result)
        } catch (StackOverflowError e) {
            throw new IllegalArgumentException('could not serialize result as JSON: cyclic or excessively nested value', e)
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("could not serialize result as JSON: ${e.message}".toString(), e)
        }
        try {
            return new SerializedResult(json, parseObject(json))
        } catch (IllegalArgumentException e) {
            throw e
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("could not serialize result as JSON: ${e.message}".toString(), e)
        }
    }

    boolean matches(Map<String, Object> result) {
        try {
            return matches(serialize(result))
        } catch (IllegalArgumentException ignored) {
            return false
        }
    }

    boolean matches(SerializedResult result) {
        return result != null && sameJsonValue(expectedResult, result.value)
    }

    private static Map<String, Object> parseObject(String json) {
        if (json == null) {
            throw new IllegalArgumentException('is not valid JSON')
        }
        Object parsed
        try {
            parsed = new JsonReader(json).parseDocument()
        } catch (IllegalArgumentException e) {
            if (e.message != null && e.message.startsWith('maximum JSON nesting depth')) {
                throw e
            }
            throw new IllegalArgumentException('is not valid JSON', e)
        }
        if (!(parsed instanceof Map)) {
            throw new IllegalArgumentException('must be a JSON object')
        }
        return (Map<String, Object>) parsed
    }

    private static boolean sameJsonValue(Object left, Object right) {
        if (left == null || right == null) {
            return left == right
        }
        if (left instanceof BigDecimal && right instanceof BigDecimal) {
            return ((BigDecimal) left).compareTo((BigDecimal) right) == 0
        }
        if (left instanceof Map && right instanceof Map) {
            Map<?, ?> leftMap = (Map<?, ?>) left
            Map<?, ?> rightMap = (Map<?, ?>) right
            if (leftMap.size() != rightMap.size()) {
                return false
            }
            for (Object key : leftMap.keySet()) {
                if (!rightMap.containsKey(key) || !sameJsonValue(leftMap.get(key), rightMap.get(key))) {
                    return false
                }
            }
            return true
        }
        if (left instanceof List && right instanceof List) {
            List<?> leftList = (List<?>) left
            List<?> rightList = (List<?>) right
            if (leftList.size() != rightList.size()) {
                return false
            }
            for (int index = 0; index < leftList.size(); index++) {
                if (!sameJsonValue(leftList.get(index), rightList.get(index))) {
                    return false
                }
            }
            return true
        }
        return left.equals(right)
    }

    /**
     * JsonSlurper returns after one value and overflows some integer tokens. The corpus needs one complete JSON document
     * and exact numbers so a malformed or large-number golden cannot pass by coincidence.
     */
    @CompileStatic
    private static final class JsonReader {

        private final String source
        private int index

        JsonReader(String source) {
            this.source = source
        }

        Object parseDocument() {
            skipWhitespace()
            Object value = parseValue(0)
            skipWhitespace()
            if (index != source.length()) {
                throw invalidJson()
            }
            return value
        }

        private Object parseValue(int parentDepth) {
            if (index >= source.length()) {
                throw invalidJson()
            }
            char current = source.charAt(index)
            if (current == ('"' as char)) {
                return parseString()
            }
            if (current == ('{' as char)) {
                return parseObjectValue(parentDepth)
            }
            if (current == ('[' as char)) {
                return parseArray(parentDepth)
            }
            if (current == ('t' as char)) {
                return parseLiteral('true', Boolean.TRUE)
            }
            if (current == ('f' as char)) {
                return parseLiteral('false', Boolean.FALSE)
            }
            if (current == ('n' as char)) {
                return parseLiteral('null', null)
            }
            if (current == ('-' as char) || isDigit(current)) {
                return parseNumber()
            }
            throw invalidJson()
        }

        private Map<String, Object> parseObjectValue(int parentDepth) {
            int depth = parentDepth + 1
            if (depth > ExecutionExpectation.MAX_NESTING_DEPTH) {
                throw excessiveNesting()
            }
            index++
            skipWhitespace()
            Map<String, Object> result = new LinkedHashMap<>()
            if (consume('}' as char)) {
                return result
            }
            while (true) {
                if (index >= source.length() || source.charAt(index) != ('"' as char)) {
                    throw invalidJson()
                }
                String key = parseString()
                skipWhitespace()
                require(':' as char)
                skipWhitespace()
                if (result.containsKey(key)) {
                    throw invalidJson()
                }
                result.put(key, parseValue(depth))
                skipWhitespace()
                if (consume('}' as char)) {
                    return result
                }
                require(',' as char)
                skipWhitespace()
            }
        }

        private List<Object> parseArray(int parentDepth) {
            int depth = parentDepth + 1
            if (depth > ExecutionExpectation.MAX_NESTING_DEPTH) {
                throw excessiveNesting()
            }
            index++
            skipWhitespace()
            List<Object> result = new ArrayList<>()
            if (consume(']' as char)) {
                return result
            }
            while (true) {
                result.add(parseValue(depth))
                skipWhitespace()
                if (consume(']' as char)) {
                    return result
                }
                require(',' as char)
                skipWhitespace()
            }
        }

        private String parseString() {
            require('"' as char)
            StringBuilder result = new StringBuilder()
            while (index < source.length()) {
                char current = source.charAt(index++)
                if (current == ('"' as char)) {
                    return result.toString()
                }
                if (current == ('\\' as char)) {
                    if (index >= source.length()) {
                        throw invalidJson()
                    }
                    char escaped = source.charAt(index++)
                    switch (escaped) {
                        case ('"' as char): result.append('"' as char); break
                        case ('\\' as char): result.append('\\' as char); break
                        case ('/' as char): result.append('/' as char); break
                        case ('b' as char): result.append('\b' as char); break
                        case ('f' as char): result.append('\f' as char); break
                        case ('n' as char): result.append('\n' as char); break
                        case ('r' as char): result.append('\r' as char); break
                        case ('t' as char): result.append('\t' as char); break
                        case ('u' as char): result.append(parseUnicodeEscape()); break
                        default: throw invalidJson()
                    }
                } else {
                    if (current < (' ' as char)) {
                        throw invalidJson()
                    }
                    result.append(current)
                }
            }
            throw invalidJson()
        }

        private char parseUnicodeEscape() {
            if (source.length() - index < 4) {
                throw invalidJson()
            }
            int value = 0
            for (int count = 0; count < 4; count++) {
                char digit = source.charAt(index++)
                int codePoint = (int) digit
                int hex
                if (codePoint >= 48 && codePoint <= 57) {
                    hex = codePoint - 48
                } else if (codePoint >= 97 && codePoint <= 102) {
                    hex = codePoint - 97 + 10
                } else if (codePoint >= 65 && codePoint <= 70) {
                    hex = codePoint - 65 + 10
                } else {
                    throw invalidJson()
                }
                value = value * 16 + hex
            }
            return (char) value
        }

        private BigDecimal parseNumber() {
            int start = index
            if (consume('-' as char) && index >= source.length()) {
                throw invalidJson()
            }
            if (consume('0' as char)) {
                if (index < source.length() && isDigit(source.charAt(index))) {
                    throw invalidJson()
                }
            } else {
                requireDigit()
                while (index < source.length() && isDigit(source.charAt(index))) {
                    index++
                }
            }
            if (consume('.' as char)) {
                requireDigit()
                while (index < source.length() && isDigit(source.charAt(index))) {
                    index++
                }
            }
            if (consume('e' as char) || consume('E' as char)) {
                consume('+' as char) || consume('-' as char)
                requireDigit()
                while (index < source.length() && isDigit(source.charAt(index))) {
                    index++
                }
            }
            try {
                return new BigDecimal(source.substring(start, index))
            } catch (NumberFormatException e) {
                throw invalidJson()
            }
        }

        private Object parseLiteral(String literal, Object value) {
            if (!source.startsWith(literal, index)) {
                throw invalidJson()
            }
            index += literal.length()
            return value
        }

        private void requireDigit() {
            if (index >= source.length() || !isDigit(source.charAt(index))) {
                throw invalidJson()
            }
            index++
        }

        private void skipWhitespace() {
            while (index < source.length()) {
                char current = source.charAt(index)
                if (current == (' ' as char) || current == ('\t' as char) || current == ('\r' as char) || current == ('\n' as char)) {
                    index++
                } else {
                    return
                }
            }
        }

        private boolean consume(char expected) {
            if (index < source.length() && source.charAt(index) == expected) {
                index++
                return true
            }
            return false
        }

        private void require(char expected) {
            if (!consume(expected)) {
                throw invalidJson()
            }
        }

        private static boolean isDigit(char value) {
            return value >= ('0' as char) && value <= ('9' as char)
        }

        private static IllegalArgumentException invalidJson() {
            return new IllegalArgumentException('invalid JSON')
        }

        private static IllegalArgumentException excessiveNesting() {
            return new IllegalArgumentException("maximum JSON nesting depth of ${ExecutionExpectation.MAX_NESTING_DEPTH} exceeded".toString())
        }

    }

}

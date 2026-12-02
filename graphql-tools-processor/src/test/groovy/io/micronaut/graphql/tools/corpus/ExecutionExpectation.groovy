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

    final String query
    final Map<String, Object> expectedResult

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
        try {
            return sameJsonValue(parseObject(left), parseObject(right))
        } catch (IllegalArgumentException ignored) {
            return false
        }
    }

    boolean matches(Map<String, Object> result) {
        if (result == null) {
            return false
        }
        try {
            Object actual = new JsonReader(JsonOutput.toJson(result)).parseDocument()
            return sameJsonValue(expectedResult, actual)
        } catch (IllegalArgumentException ignored) {
            return false
        }
    }

    private static Map<String, Object> parseObject(String json) {
        Object parsed
        try {
            parsed = new JsonReader(json).parseDocument()
        } catch (IllegalArgumentException e) {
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
            Object value = parseValue()
            skipWhitespace()
            if (index != source.length()) {
                throw invalidJson()
            }
            return value
        }

        private Object parseValue() {
            if (index >= source.length()) {
                throw invalidJson()
            }
            char current = source.charAt(index)
            if (current == ('"' as char)) {
                return parseString()
            }
            if (current == ('{' as char)) {
                return parseObjectValue()
            }
            if (current == ('[' as char)) {
                return parseArray()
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

        private Map<String, Object> parseObjectValue() {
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
                result.put(key, parseValue())
                skipWhitespace()
                if (consume('}' as char)) {
                    return result
                }
                require(',' as char)
                skipWhitespace()
            }
        }

        private List<Object> parseArray() {
            index++
            skipWhitespace()
            List<Object> result = new ArrayList<>()
            if (consume(']' as char)) {
                return result
            }
            while (true) {
                result.add(parseValue())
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
                int hex
                if (digit >= ('0' as char) && digit <= ('9' as char)) {
                    hex = digit - ('0' as char)
                } else if (digit >= ('a' as char) && digit <= ('f' as char)) {
                    hex = digit - ('a' as char) + 10
                } else if (digit >= ('A' as char) && digit <= ('F' as char)) {
                    hex = digit - ('A' as char) + 10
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

    }

}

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
package example.tck

import groovy.transform.CompileStatic
import io.micronaut.context.annotation.Requires
import io.micronaut.core.annotation.Introspected
import io.micronaut.core.annotation.Order
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.customizer.GraphQLSchemaMappingDictionaryCustomizer
import io.micronaut.graphql.tools.mapping.SchemaMappingDictionary
import jakarta.inject.Singleton

import java.util.concurrent.CopyOnWriteArrayList

@CompileStatic
@Singleton
@Requires(property = 'tck.scenario', value = 'dictionary-customizers')
class DictionaryCustomizerCalls {
    private final List<String> calls = new CopyOnWriteArrayList<String>()

    void add(String call) {
        calls.add(call)
    }

    List<String> snapshot() {
        return List.copyOf(calls)
    }
}

@CompileStatic
@Singleton
@Order(1)
@Requires(property = 'tck.scenario', value = 'dictionary-customizers')
class DictionaryCustomizersFirstCustomizer implements GraphQLSchemaMappingDictionaryCustomizer {
    private final DictionaryCustomizerCalls calls

    DictionaryCustomizersFirstCustomizer(DictionaryCustomizerCalls calls) {
        this.calls = calls
    }

    @Override
    void customize(SchemaMappingDictionary dictionary) {
        calls.add('FirstTypes')
        dictionary.registerType('First', DictionaryCustomizerFirst)
    }
}

@CompileStatic
@Singleton
@Order(2)
@Requires(property = 'tck.scenario', value = 'dictionary-customizers')
class DictionaryCustomizersSecondCustomizer implements GraphQLSchemaMappingDictionaryCustomizer {
    private final DictionaryCustomizerCalls calls

    DictionaryCustomizersSecondCustomizer(DictionaryCustomizerCalls calls) {
        this.calls = calls
    }

    @Override
    void customize(SchemaMappingDictionary dictionary) {
        calls.add('SecondTypes')
        dictionary.registerType('Second', DictionaryCustomizerSecond)
    }
}

@CompileStatic
interface CustomizerResult {
}

@CompileStatic
@Introspected
class DictionaryCustomizerFirst implements CustomizerResult {
    final String name = 'one'
}

@CompileStatic
@Introspected
class DictionaryCustomizerSecond implements CustomizerResult {
    final String name = 'two'
}

@CompileStatic
@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'dictionary-customizers')
class DictionaryCustomizersQueries {
    private final DictionaryCustomizerCalls calls

    DictionaryCustomizersQueries(DictionaryCustomizerCalls calls) {
        this.calls = calls
    }

    CustomizerResult customizerFind(boolean first) {
        return first ? new DictionaryCustomizerFirst() : new DictionaryCustomizerSecond()
    }

    List<String> dictionaryCustomizerOrder() {
        return calls.snapshot()
    }
}

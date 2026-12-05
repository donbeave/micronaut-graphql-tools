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

import io.micronaut.context.annotation.Requires
import io.micronaut.core.annotation.Introspected
import io.micronaut.core.annotation.Order
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.customizer.GraphQLSchemaMappingDictionaryCustomizer
import io.micronaut.graphql.tools.mapping.SchemaMappingDictionary
import jakarta.inject.Singleton
import java.util.concurrent.CopyOnWriteArrayList

@Singleton
@Requires(property = "tck.scenario", value = "dictionary-customizers")
class DictionaryCustomizerCalls {
    private val calls = CopyOnWriteArrayList<String>()

    fun add(call: String) {
        calls.add(call)
    }

    fun snapshot(): List<String> = calls.toList()
}

@Singleton
@Order(1)
@Requires(property = "tck.scenario", value = "dictionary-customizers")
class DictionaryCustomizersFirstCustomizer(
    private val calls: DictionaryCustomizerCalls,
) : GraphQLSchemaMappingDictionaryCustomizer {
    override fun customize(dictionary: SchemaMappingDictionary) {
        calls.add("FirstTypes")
        dictionary.registerType("First", DictionaryCustomizerFirst::class.java)
    }
}

@Singleton
@Order(2)
@Requires(property = "tck.scenario", value = "dictionary-customizers")
class DictionaryCustomizersSecondCustomizer(
    private val calls: DictionaryCustomizerCalls,
) : GraphQLSchemaMappingDictionaryCustomizer {
    override fun customize(dictionary: SchemaMappingDictionary) {
        calls.add("SecondTypes")
        dictionary.registerType("Second", DictionaryCustomizerSecond::class.java)
    }
}

interface CustomizerResult

@Introspected
class DictionaryCustomizerFirst : CustomizerResult {
    val name: String = "one"
}

@Introspected
class DictionaryCustomizerSecond : CustomizerResult {
    val name: String = "two"
}

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "dictionary-customizers")
class DictionaryCustomizersQueries(private val calls: DictionaryCustomizerCalls) {
    fun customizerFind(first: Boolean): CustomizerResult =
        if (first) DictionaryCustomizerFirst() else DictionaryCustomizerSecond()

    fun dictionaryCustomizerOrder(): List<String> = calls.snapshot()
}

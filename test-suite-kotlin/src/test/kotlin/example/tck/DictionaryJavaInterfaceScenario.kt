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
import io.micronaut.graphql.tools.annotation.GraphQLArgument
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType
import io.micronaut.graphql.tools.mapping.SchemaMappingDictionary
import jakarta.inject.Singleton

interface DictionaryMappingSearchResult

interface DictionaryMappingUnionBookGraph : DictionaryMappingSearchResult {
    val title: String
}

@GraphQLType(DictionaryMappingUnionBookGraph::class)
class DictionaryMappingUnionBook : DictionaryMappingUnionBookGraph {
    override val title: String = "Dune"
}

@GraphQLType
class DictionaryMappingUnionAuthor : DictionaryMappingSearchResult {
    val name: String = "Herbert"
}

interface DictionaryMappingEntryGraph {
    val title: String
}

interface DictionaryMappingPoemGraph : DictionaryMappingEntryGraph

@GraphQLType(DictionaryMappingPoemGraph::class)
class DictionaryMappingPoem : DictionaryMappingPoemGraph {
    override val title: String = "Ozymandias"
}

@GraphQLType
class DictionaryMappingLetter : DictionaryMappingEntryGraph {
    override val title: String = "To a friend"
}

interface DictionaryMappingBookFromImplementationGraph {
    val title: String
}

@GraphQLType(DictionaryMappingBookFromImplementationGraph::class)
class DictionaryMappingBookFromImplementation : DictionaryMappingBookFromImplementationGraph {
    override val title: String = "Dune"
}

interface DictionaryMappingBookFromInterfaceGraph {
    val title: String
}

@GraphQLType(DictionaryMappingBookFromInterfaceGraph::class)
class DictionaryMappingBookFromInterface : DictionaryMappingBookFromInterfaceGraph {
    override val title: String = "Dune"
}

interface DictionaryMappingBothFieldsGraph {
    val title: String
}

@GraphQLType(DictionaryMappingBothFieldsGraph::class)
class DictionaryMappingBothFieldsBook(override val title: String) : DictionaryMappingBothFieldsGraph

interface DictionaryMappingEssayResult

@Introspected
open class DictionaryMappingEssay(val title: String) : DictionaryMappingEssayResult

@Introspected
class DictionaryMappingLongEssay(title: String) : DictionaryMappingEssay(title)

@Singleton
@Requires(property = "tck.scenario", value = "dictionary-java-interface")
class DictionaryJavaInterfaceMappings : TckTypeMappings {
    override fun register(dictionary: SchemaMappingDictionary) {
        dictionary
            .registerType("DictionaryMappingBook", DictionaryMappingUnionBookGraph::class.java)
            .registerType("DictionaryMappingAuthor", DictionaryMappingUnionAuthor::class.java)
            .registerType("DictionaryMappingEntry", DictionaryMappingEntryGraph::class.java)
            .registerType("DictionaryMappingPoem", DictionaryMappingPoemGraph::class.java)
            .registerType("DictionaryMappingLetter", DictionaryMappingLetter::class.java)
            .registerType(
                "DictionaryMappingBookFromImplementation",
                DictionaryMappingBookFromImplementationGraph::class.java
            )
            .registerType("DictionaryMappingBookFromInterface", DictionaryMappingBookFromInterface::class.java)
            .registerType("DictionaryMappingEssay", DictionaryMappingEssay::class.java)
            .registerType("DictionaryMappingLongEssay", DictionaryMappingLongEssay::class.java)
    }
}

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "dictionary-java-interface")
class DictionaryJavaInterfaceQueries {
    fun dictionaryMappingSearch(book: Boolean): DictionaryMappingSearchResult =
        if (book) DictionaryMappingUnionBook() else DictionaryMappingUnionAuthor()

    fun dictionaryMappingShelf(): List<DictionaryMappingEntryGraph> =
        listOf(DictionaryMappingPoem(), DictionaryMappingLetter())

    fun dictionaryMappingBookFromImplementation(): DictionaryMappingBookFromImplementation =
        DictionaryMappingBookFromImplementation()

    fun dictionaryMappingBookFromInterface(): DictionaryMappingBookFromInterfaceGraph =
        DictionaryMappingBookFromInterface()

    fun dictionaryMappingFirstBook(): DictionaryMappingBothFieldsGraph =
        DictionaryMappingBothFieldsBook("Dune")

    fun dictionaryMappingLatestBook(): DictionaryMappingBothFieldsBook =
        DictionaryMappingBothFieldsBook("Children of Dune")

    fun dictionaryMappingEssay(@GraphQLArgument("long") longer: Boolean): DictionaryMappingEssayResult =
        if (longer) DictionaryMappingLongEssay("On Method") else DictionaryMappingEssay("On Style")
}

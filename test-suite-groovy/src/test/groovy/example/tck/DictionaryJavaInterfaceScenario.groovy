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
import io.micronaut.graphql.tools.annotation.GraphQLArgument
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType
import io.micronaut.graphql.tools.mapping.SchemaMappingDictionary
import jakarta.inject.Singleton

@CompileStatic
interface DictionaryMappingSearchResult {
}

@CompileStatic
interface DictionaryMappingUnionBookGraph extends DictionaryMappingSearchResult {
    String getTitle()
}

@CompileStatic
@GraphQLType(DictionaryMappingUnionBookGraph)
class DictionaryMappingUnionBook implements DictionaryMappingUnionBookGraph {
    String getTitle() {
        return 'Dune'
    }
}

@CompileStatic
@GraphQLType
class DictionaryMappingUnionAuthor implements DictionaryMappingSearchResult {
    String getName() {
        return 'Herbert'
    }
}

@CompileStatic
interface DictionaryMappingEntryGraph {
    String getTitle()
}

@CompileStatic
interface DictionaryMappingPoemGraph extends DictionaryMappingEntryGraph {
}

@CompileStatic
@GraphQLType(DictionaryMappingPoemGraph)
class DictionaryMappingPoem implements DictionaryMappingPoemGraph {
    String getTitle() {
        return 'Ozymandias'
    }
}

@CompileStatic
@GraphQLType
class DictionaryMappingLetter implements DictionaryMappingEntryGraph {
    String getTitle() {
        return 'To a friend'
    }
}

@CompileStatic
interface DictionaryMappingBookFromImplementationGraph {
    String getTitle()
}

@CompileStatic
@GraphQLType(DictionaryMappingBookFromImplementationGraph)
class DictionaryMappingBookFromImplementation implements DictionaryMappingBookFromImplementationGraph {
    String getTitle() {
        return 'Dune'
    }
}

@CompileStatic
interface DictionaryMappingBookFromInterfaceGraph {
    String getTitle()
}

@CompileStatic
@Introspected
class DictionaryMappingBookFromInterface implements DictionaryMappingBookFromInterfaceGraph {
    String getTitle() {
        return 'Dune'
    }
}

@CompileStatic
interface DictionaryMappingBothFieldsGraph {
    String getTitle()
}

@CompileStatic
@Introspected
class DictionaryMappingBothFieldsBook implements DictionaryMappingBothFieldsGraph {
    final String title

    DictionaryMappingBothFieldsBook(String title) {
        this.title = title
    }
}

@CompileStatic
interface DictionaryMappingEssayResult {
}

@CompileStatic
@Introspected
class DictionaryMappingEssay implements DictionaryMappingEssayResult {
    final String title

    DictionaryMappingEssay(String title) {
        this.title = title
    }
}

@CompileStatic
@Introspected
class DictionaryMappingLongEssay extends DictionaryMappingEssay {
    DictionaryMappingLongEssay(String title) {
        super(title)
    }
}

@CompileStatic
@Singleton
@Requires(property = 'tck.scenario', value = 'dictionary-java-interface')
class DictionaryJavaInterfaceMappings implements TckTypeMappings {
    @Override
    void register(SchemaMappingDictionary dictionary) {
        dictionary
                .registerType('DictionaryMappingBook', DictionaryMappingUnionBookGraph)
                .registerType('DictionaryMappingAuthor', DictionaryMappingUnionAuthor)
                .registerType('DictionaryMappingEntry', DictionaryMappingEntryGraph)
                .registerType('DictionaryMappingPoem', DictionaryMappingPoemGraph)
                .registerType('DictionaryMappingLetter', DictionaryMappingLetter)
                .registerType('DictionaryMappingBookFromImplementation', DictionaryMappingBookFromImplementationGraph)
                .registerType('DictionaryMappingBookFromInterface', DictionaryMappingBookFromInterface)
                .registerType('DictionaryMappingBothFields', DictionaryMappingBothFieldsBook)
                .registerType('DictionaryMappingEssay', DictionaryMappingEssay)
                .registerType('DictionaryMappingLongEssay', DictionaryMappingLongEssay)
    }
}

@CompileStatic
@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'dictionary-java-interface')
class DictionaryJavaInterfaceQueries {
    DictionaryMappingSearchResult dictionaryMappingSearch(boolean book) {
        return book ? new DictionaryMappingUnionBook() : new DictionaryMappingUnionAuthor()
    }

    List<DictionaryMappingEntryGraph> dictionaryMappingShelf() {
        return [new DictionaryMappingPoem(), new DictionaryMappingLetter()]
    }

    DictionaryMappingBookFromImplementation dictionaryMappingBookFromImplementation() {
        return new DictionaryMappingBookFromImplementation()
    }

    DictionaryMappingBookFromInterfaceGraph dictionaryMappingBookFromInterface() {
        return new DictionaryMappingBookFromInterface()
    }

    DictionaryMappingBothFieldsGraph dictionaryMappingFirstBook() {
        return new DictionaryMappingBothFieldsBook('Dune')
    }

    DictionaryMappingBothFieldsBook dictionaryMappingLatestBook() {
        return new DictionaryMappingBothFieldsBook('Children of Dune')
    }

    DictionaryMappingEssayResult dictionaryMappingEssay(@GraphQLArgument('long') boolean longer) {
        return longer ? new DictionaryMappingLongEssay('On Method') : new DictionaryMappingEssay('On Style')
    }
}

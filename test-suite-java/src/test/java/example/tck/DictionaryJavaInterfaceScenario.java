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
package example.tck;

import io.micronaut.context.annotation.Requires;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.graphql.tools.annotation.GraphQLArgument;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLType;
import io.micronaut.graphql.tools.mapping.SchemaMappingDictionary;
import jakarta.inject.Singleton;

import java.util.List;

/** Fixtures for the TCK scenario {@code dictionary-java-interface}. */
public final class DictionaryJavaInterfaceScenario {

    private static final String SCENARIO = "dictionary-java-interface";

    private DictionaryJavaInterfaceScenario() {
    }

    public interface DictionaryMappingSearchResult {
    }

    public interface UnionBookGraph extends DictionaryMappingSearchResult {
        String getTitle();
    }

    @GraphQLType(UnionBookGraph.class)
    public static final class UnionBook implements UnionBookGraph {
        @Override
        public String getTitle() {
            return "Dune";
        }
    }

    @GraphQLType
    public static final class UnionAuthor implements DictionaryMappingSearchResult {
        public String getName() {
            return "Herbert";
        }
    }

    public interface EntryGraph {
        String getTitle();
    }

    public interface PoemGraph extends EntryGraph {
    }

    @GraphQLType(PoemGraph.class)
    public static final class Poem implements PoemGraph {
        @Override
        public String getTitle() {
            return "Ozymandias";
        }
    }

    @GraphQLType
    public static final class Letter implements EntryGraph {
        public String getTitle() {
            return "To a friend";
        }
    }

    public interface BookFromImplementationGraph {
        String getTitle();
    }

    @GraphQLType(BookFromImplementationGraph.class)
    public static final class BookFromImplementation implements BookFromImplementationGraph {
        @Override
        public String getTitle() {
            return "Dune";
        }
    }

    public interface BookFromInterfaceGraph {
        String getTitle();
    }

    @Introspected
    public static final class BookFromInterface implements BookFromInterfaceGraph {
        public String getTitle() {
            return "Dune";
        }
    }

    public interface BothFieldsGraph {
        String getTitle();
    }

    @Introspected
    public static final class BothFieldsBook implements BothFieldsGraph {
        private final String title;

        public BothFieldsBook(String title) {
            this.title = title;
        }

        public String getTitle() {
            return title;
        }
    }

    public interface DictionaryMappingEssayResult {
    }

    @Introspected
    public static class Essay implements DictionaryMappingEssayResult {
        private final String title;

        public Essay(String title) {
            this.title = title;
        }

        public String getTitle() {
            return title;
        }
    }

    @Introspected
    public static final class LongEssay extends Essay {
        public LongEssay(String title) {
            super(title);
        }
    }

    @Singleton
    @Requires(property = "tck.scenario", value = SCENARIO)
    public static class Mappings implements TckTypeMappings {
        @Override
        public void register(SchemaMappingDictionary dictionary) {
            dictionary
                    .registerType("DictionaryMappingBook", UnionBookGraph.class)
                    .registerType("DictionaryMappingAuthor", UnionAuthor.class)
                    .registerType("DictionaryMappingEntry", EntryGraph.class)
                    .registerType("DictionaryMappingPoem", PoemGraph.class)
                    .registerType("DictionaryMappingLetter", Letter.class)
                    .registerType("DictionaryMappingBookFromImplementation", BookFromImplementationGraph.class)
                    .registerType("DictionaryMappingBookFromInterface", BookFromInterface.class)
                    .registerType("DictionaryMappingBothFields", BothFieldsBook.class)
                    .registerType("DictionaryMappingEssay", Essay.class)
                    .registerType("DictionaryMappingLongEssay", LongEssay.class);
        }
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = SCENARIO)
    public static class Queries {
        public DictionaryMappingSearchResult dictionaryMappingSearch(boolean book) {
            return book ? new UnionBook() : new UnionAuthor();
        }

        public List<EntryGraph> dictionaryMappingShelf() {
            return List.of(new Poem(), new Letter());
        }

        public BookFromImplementation dictionaryMappingBookFromImplementation() {
            return new BookFromImplementation();
        }

        public BookFromInterfaceGraph dictionaryMappingBookFromInterface() {
            return new BookFromInterface();
        }

        public BothFieldsGraph dictionaryMappingFirstBook() {
            return new BothFieldsBook("Dune");
        }

        public BothFieldsBook dictionaryMappingLatestBook() {
            return new BothFieldsBook("Children of Dune");
        }

        public DictionaryMappingEssayResult dictionaryMappingEssay(@GraphQLArgument("long") boolean longer) {
            return longer ? new LongEssay("On Method") : new Essay("On Style");
        }
    }
}

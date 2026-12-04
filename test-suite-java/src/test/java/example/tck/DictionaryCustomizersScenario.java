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
import io.micronaut.core.annotation.Order;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.customizer.GraphQLSchemaMappingDictionaryCustomizer;
import io.micronaut.graphql.tools.mapping.SchemaMappingDictionary;
import jakarta.inject.Singleton;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Fixtures for the TCK scenario {@code dictionary-customizers}. */
public final class DictionaryCustomizersScenario {

    static final String SCENARIO = "dictionary-customizers";

    private DictionaryCustomizersScenario() {
    }

    @Singleton
    @Requires(property = "tck.scenario", value = SCENARIO)
    public static class Calls {
        private final List<String> calls = new CopyOnWriteArrayList<>();

        void add(String call) {
            calls.add(call);
        }

        List<String> snapshot() {
            return List.copyOf(calls);
        }
    }

    @Singleton
    @Order(1)
    @Requires(property = "tck.scenario", value = SCENARIO)
    public static class FirstTypes implements GraphQLSchemaMappingDictionaryCustomizer {
        private final Calls calls;

        public FirstTypes(Calls calls) {
            this.calls = calls;
        }

        @Override
        public void customize(SchemaMappingDictionary dictionary) {
            calls.add("FirstTypes");
            dictionary.registerType("First", DictionaryCustomizerFirst.class);
        }
    }

    @Singleton
    @Order(2)
    @Requires(property = "tck.scenario", value = SCENARIO)
    public static class SecondTypes implements GraphQLSchemaMappingDictionaryCustomizer {
        private final Calls calls;

        public SecondTypes(Calls calls) {
            this.calls = calls;
        }

        @Override
        public void customize(SchemaMappingDictionary dictionary) {
            calls.add("SecondTypes");
            dictionary.registerType("Second", DictionaryCustomizerSecond.class);
        }
    }

    public interface CustomizerResult {
    }

    @Introspected
    public static class DictionaryCustomizerFirst implements CustomizerResult {
        public String getName() {
            return "one";
        }
    }

    @Introspected
    public static class DictionaryCustomizerSecond implements CustomizerResult {
        public String getName() {
            return "two";
        }
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = SCENARIO)
    public static class Queries {
        private final Calls calls;

        public Queries(Calls calls) {
            this.calls = calls;
        }

        public CustomizerResult customizerFind(boolean first) {
            return first ? new DictionaryCustomizerFirst() : new DictionaryCustomizerSecond();
        }

        public List<String> dictionaryCustomizerOrder() {
            return calls.snapshot();
        }
    }

}

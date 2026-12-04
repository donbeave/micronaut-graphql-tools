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

import io.micronaut.context.annotation.Bean;
import io.micronaut.context.annotation.Factory;
import io.micronaut.context.annotation.Requires;
import io.micronaut.core.annotation.AccessorsStyle;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.graphql.tools.annotation.GraphQLInput;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLType;
import io.micronaut.graphql.tools.customizer.GraphQLSchemaMappingDictionaryCustomizer;
import jakarta.inject.Singleton;

import java.util.List;

/** The fixtures of the TCK scenario {@code model-shapes}. */
public final class ModelShapesScenario {

    private ModelShapesScenario() {
    }

    @Introspected
    public record ModelShapeAuthor(String name) { }

    @Introspected
    public record ModelShapeBook(String title, int pages, ModelShapeAuthor author, List<String> tags) { }

    @GraphQLInput
    public record ModelShapeBookFilter(String title, Integer minPages, List<String> tags) { }

    public sealed interface Payload permits Receipt, Failure { }

    @Introspected
    @GraphQLType
    public record Receipt(String code) implements Payload { }

    @Introspected
    @AccessorsStyle(readPrefixes = "")
    public sealed interface Failure extends Payload permits Timeout, Denied {
        String reason();
    }

    @Introspected
    public record Timeout(String reason, int seconds) implements Failure { }

    @Introspected
    public record Denied(String reason) implements Failure { }

    @Introspected
    @AccessorsStyle(readPrefixes = "")
    public sealed interface Shape permits Circle, Square {
        String name();
    }

    @Introspected
    public record Circle(String name, double radius) implements Shape { }

    @Introspected
    public record Square(String name, double side) implements Shape { }

    public sealed interface Labelled permits Named { }

    @Introspected
    @AccessorsStyle(readPrefixes = "")
    public non-sealed interface Named extends Labelled {
        String name();
    }

    @Introspected
    public record RecordNamed(String name, int rank) implements Named { }

    @Introspected
    public static final class ClassNamed implements Named {
        private final String name;

        public ClassNamed(String name) {
            this.name = name;
        }

        @Override
        public String name() {
            return name;
        }

        public String extra() {
            return "extra-" + name;
        }
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "model-shapes")
    public static class Queries {

        public List<ModelShapeBook> books(ModelShapeBookFilter filter) {
            List<ModelShapeBook> all = List.of(
                    new ModelShapeBook("First", 50, new ModelShapeAuthor("Ann"), List.of("a")),
                    new ModelShapeBook("Second", 150, new ModelShapeAuthor("Bob"), List.of("a", "b")));
            return all.stream()
                    .filter(book -> filter == null ||
                            (filter.title() == null || book.title().equals(filter.title())) &&
                            (filter.minPages() == null || book.pages() >= filter.minPages()) &&
                            (filter.tags() == null || book.tags().containsAll(filter.tags())))
                    .toList();
        }

        public List<Payload> payloads() {
            return List.of(new Receipt("r-1"), new Timeout("slow", 3), new Denied("no"));
        }

        public List<Shape> shapes() {
            return List.of(new Circle("c", 1.5d), new Square("s", 2.0d));
        }

        public List<Labelled> labelled() {
            return List.of(new RecordNamed("rec", 7), new ClassNamed("cls"));
        }
    }

    @Factory
    @Requires(property = "tck.scenario", value = "model-shapes")
    public static class PayloadMappings {
        @Bean
        @Singleton
        GraphQLSchemaMappingDictionaryCustomizer dictionary() {
            return mappings -> mappings.registerType("Failure", Failure.class);
        }
    }
}

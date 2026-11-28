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
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLType;
import jakarta.inject.Singleton;

import java.util.List;

/**
 * The fixtures of the TCK scenario {@code suffixed-models}: classes with a suffix that name their type with
 * {@code @GraphQLType(name)}, a union and an interface over them, and no dictionary entry.
 */
public final class SuffixedModelsScenario {

    private SuffixedModelsScenario() {
    }

    public interface SuffixedResult {
    }

    public interface SuffixedPet {
    }

    // tag::suffixed-models[]
    @GraphQLType(name = "SuffixedBook")
    public static class SuffixedBookModel implements SuffixedResult {
        public String getTitle() {
            return "suffixed";
        }
    }

    @GraphQLType(name = "SuffixedMagazine")
    public static class SuffixedMagazineModel implements SuffixedResult {
        public int getIssue() {
            return 9;
        }
    }

    @GraphQLType(name = "SuffixedDog")
    public static class SuffixedDogModel implements SuffixedPet {
        public String getName() {
            return "Rex";
        }

        public boolean getBarks() {
            return true;
        }
    }

    @GraphQLType(name = "SuffixedCat")
    public static class SuffixedCatModel implements SuffixedPet {
        public String getName() {
            return "Tom";
        }

        public int getLives() {
            return 9;
        }
    }
    // end::suffixed-models[]

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "suffixed-models")
    public static class Queries {

        public List<SuffixedResult> suffixedResults() {
            return List.of(new SuffixedBookModel(), new SuffixedMagazineModel());
        }

        public List<SuffixedPet> suffixedPets() {
            return List.of(new SuffixedDogModel(), new SuffixedCatModel());
        }
    }

}

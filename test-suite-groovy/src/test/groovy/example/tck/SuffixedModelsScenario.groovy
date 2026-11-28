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
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType
import jakarta.inject.Singleton

// The fixtures of the TCK scenario `suffixed-models`: classes with a suffix that name their type with
// @GraphQLType(name), a union and an interface over them, and no dictionary entry.

interface SuffixedResult {
}

interface SuffixedPet {
}

// tag::suffixed-models[]
@CompileStatic
@GraphQLType(name = 'SuffixedBook')
class SuffixedBookModel implements SuffixedResult {
    final String title = 'suffixed'
}

@CompileStatic
@GraphQLType(name = 'SuffixedMagazine')
class SuffixedMagazineModel implements SuffixedResult {
    final int issue = 9
}

@CompileStatic
@GraphQLType(name = 'SuffixedDog')
class SuffixedDogModel implements SuffixedPet {
    final String name = 'Rex'
    final boolean barks = true
}

@CompileStatic
@GraphQLType(name = 'SuffixedCat')
class SuffixedCatModel implements SuffixedPet {
    final String name = 'Tom'
    final int lives = 9
}
// end::suffixed-models[]

@CompileStatic
@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'suffixed-models')
class SuffixedModelsQueries {

    List<SuffixedResult> suffixedResults() {
        return [new SuffixedBookModel(), new SuffixedMagazineModel()] as List<SuffixedResult>
    }

    List<SuffixedPet> suffixedPets() {
        return [new SuffixedDogModel(), new SuffixedCatModel()] as List<SuffixedPet>
    }
}

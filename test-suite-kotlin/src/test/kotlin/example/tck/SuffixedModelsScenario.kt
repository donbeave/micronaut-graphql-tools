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
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType
import jakarta.inject.Singleton

// The fixtures of the TCK scenario `suffixed-models`: classes with a suffix that name their type with
// @GraphQLType(name), a union and an interface over them, and no dictionary entry.

interface SuffixedResult

interface SuffixedPet

// tag::suffixed-models[]
@GraphQLType(name = "SuffixedBook")
class SuffixedBookModel : SuffixedResult {
    val title: String = "suffixed"
}

@GraphQLType(name = "SuffixedMagazine")
class SuffixedMagazineModel : SuffixedResult {
    val issue: Int = 9
}

@GraphQLType(name = "SuffixedDog")
class SuffixedDogModel : SuffixedPet {
    val name: String = "Rex"
    val barks: Boolean = true
}

@GraphQLType(name = "SuffixedCat")
class SuffixedCatModel : SuffixedPet {
    val name: String = "Tom"
    val lives: Int = 9
}
// end::suffixed-models[]

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "suffixed-models")
class SuffixedModelsQueries {

    fun suffixedResults(): List<SuffixedResult> = listOf(SuffixedBookModel(), SuffixedMagazineModel())

    fun suffixedPets(): List<SuffixedPet> = listOf(SuffixedDogModel(), SuffixedCatModel())
}

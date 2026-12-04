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
import io.micronaut.graphql.tools.mapping.SchemaMappingDictionary
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType
import jakarta.inject.Singleton

// The fixtures of the TCK scenario `abstract-types`: an interface and a union of the same classes.

interface Media {
    val title: String
    val seconds: Int
}

interface Lookup

@GraphQLType
open class Song(override val title: String, override val seconds: Int, val artist: String) : Media, Lookup {
    val code: String get() = "song-$title"
}

@GraphQLType
open class Podcast(override val title: String, override val seconds: Int, open val host: String) : Media, Lookup {
    val code: Int get() = seconds
}

class AbstractTypesNamedSong(title: String, seconds: Int, artist: String) : Song(title, seconds, artist)

@GraphQLType
class Missing(val reason: String) : Lookup

interface AbstractTypesAuthorError

@Introspected
enum class AbstractTypesServerErrorCode {
    INTERNAL,
}

@Introspected
enum class AbstractTypesAccessErrorCode {
    DENIED,
}

@Introspected
data class AbstractTypesServerError(
    val message: String = "boom",
    val code: AbstractTypesServerErrorCode = AbstractTypesServerErrorCode.INTERNAL,
) : AbstractTypesAuthorError

@Introspected
data class AbstractTypesAccessError(
    val message: String = "login required",
    val code: AbstractTypesAccessErrorCode = AbstractTypesAccessErrorCode.DENIED,
) : AbstractTypesAuthorError

interface AbstractTypesShelfError

interface AbstractTypesPlainAuthorError

@Introspected
data class AbstractTypesPlainServerError(
    val code: AbstractTypesServerErrorCode = AbstractTypesServerErrorCode.INTERNAL,
    val message: String = "boom",
) : AbstractTypesShelfError, AbstractTypesPlainAuthorError

@Introspected
data class AbstractTypesPlainAccessError(
    val code: AbstractTypesAccessErrorCode = AbstractTypesAccessErrorCode.DENIED,
    val message: String = "login required",
) : AbstractTypesPlainAuthorError

@Introspected
data class AbstractTypesPlainUnknownError(val message: String = "unknown") : AbstractTypesShelfError

@Introspected
data class AbstractTypesShelfPayload(val error: AbstractTypesShelfError)

interface AbstractTypesWrapper {
    val label: String
}

@GraphQLType
interface AbstractTypesMarked : AbstractTypesWrapper

@GraphQLType
interface AbstractTypesStamped : AbstractTypesWrapper

@Introspected
@GraphQLType(AbstractTypesMarked::class)
data class AbstractTypesMarkedAndStamped(
    override val label: String = "exact",
) : AbstractTypesMarked, AbstractTypesStamped

// tag::mappings[]
@Singleton
@Requires(property = "tck.scenario", value = "abstract-types")
class AbstractTypesMappings : TckTypeMappings {
    override fun register(dictionary: SchemaMappingDictionary) {
        dictionary
            .registerType("Song", Song::class.java)
            .registerType("Podcast", Podcast::class.java)
            .registerType("Missing", Missing::class.java)
            .registerType("AbstractTypesServerError", AbstractTypesServerError::class.java)
            .registerType("AbstractTypesAccessError", AbstractTypesAccessError::class.java)
            .registerType("AbstractTypesPlainServerError", AbstractTypesPlainServerError::class.java)
            .registerType("AbstractTypesPlainAccessError", AbstractTypesPlainAccessError::class.java)
            .registerType("AbstractTypesShelfPayload", AbstractTypesShelfPayload::class.java)
            .registerType("AbstractTypesMarked", AbstractTypesMarked::class.java)
            .registerType("AbstractTypesStamped", AbstractTypesStamped::class.java)
    }
}
// end::mappings[]

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "abstract-types")
class AbstractTypesQueries {

    private val library: List<Media> = listOf(
        Song("Aria", 245, "Ada"),
        Podcast("Weekly", 1800, "Grace"),
        Song("Nocturne", 180, "Lin"),
    )

    fun library(): List<Media> = library

    fun find(title: String): Lookup =
        library.firstOrNull { it.title == title } as Lookup? ?: Missing("no media titled $title")

    fun abstractTypesAuthorError(access: Boolean): AbstractTypesAuthorError =
        if (access) AbstractTypesAccessError() else AbstractTypesServerError()

    fun abstractTypesPlainAuthorError(access: Boolean): AbstractTypesPlainAuthorError =
        if (access) AbstractTypesPlainAccessError() else AbstractTypesPlainServerError()

    fun abstractTypesShelfPayload(unknown: Boolean): AbstractTypesShelfPayload =
        AbstractTypesShelfPayload(if (unknown) AbstractTypesPlainUnknownError() else AbstractTypesPlainServerError())

    fun abstractTypesChoice(): AbstractTypesWrapper = AbstractTypesMarkedAndStamped()

    fun abstractTypesSubclassedLookup(kind: String): Lookup =
        when (kind) {
            "named" -> AbstractTypesNamedSong("Aria (live)", 245, "Ada")
            "anonymous" -> object : Podcast("Weekly (proxy)", 1800, "Grace") {
                override val host: String = "Grace (proxy)"
            }
            else -> Podcast("Weekly", 1800, "Grace")
        }
}

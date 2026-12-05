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
import io.micronaut.graphql.tools.mapping.SchemaMappingDictionary
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType
import jakarta.inject.Singleton

// The fixtures of the TCK scenario `abstract-types`: an interface and a union of the same classes.

interface Media {
    String getTitle()

    int getSeconds()
}

interface Lookup {
}

@CompileStatic
@GraphQLType
class Song implements Media, Lookup {
    final String title
    final int seconds
    final String artist

    Song(String title, int seconds, String artist) {
        this.title = title
        this.seconds = seconds
        this.artist = artist
    }

    String getCode() {
        "song-$title".toString()
    }
}

@CompileStatic
@GraphQLType
class Podcast implements Media, Lookup {
    final String title
    final int seconds
    final String host

    Podcast(String title, int seconds, String host) {
        this.title = title
        this.seconds = seconds
        this.host = host
    }

    int getCode() {
        seconds
    }
}

@CompileStatic
class AbstractTypesNamedSong extends Song {
    AbstractTypesNamedSong(String title, int seconds, String artist) {
        super(title, seconds, artist)
    }
}

@CompileStatic
@GraphQLType
class Missing implements Lookup {
    final String reason

    Missing(String reason) {
        this.reason = reason
    }
}

@CompileStatic
interface AbstractTypesAuthorError {
}

@Introspected
enum AbstractTypesServerErrorCode {
    INTERNAL
}

@Introspected
enum AbstractTypesAccessErrorCode {
    DENIED
}

@CompileStatic
@Introspected
class AbstractTypesServerError implements AbstractTypesAuthorError {
    AbstractTypesServerErrorCode getCode() { AbstractTypesServerErrorCode.INTERNAL }
    String getMessage() { 'boom' }
}

@CompileStatic
@Introspected
class AbstractTypesAccessError implements AbstractTypesAuthorError {
    AbstractTypesAccessErrorCode getCode() { AbstractTypesAccessErrorCode.DENIED }
    String getMessage() { 'login required' }
}

@CompileStatic
interface AbstractTypesShelfError {
}

@CompileStatic
interface AbstractTypesPlainAuthorError {
}

@CompileStatic
@Introspected
class AbstractTypesPlainServerError implements AbstractTypesShelfError, AbstractTypesPlainAuthorError {
    AbstractTypesServerErrorCode getCode() { AbstractTypesServerErrorCode.INTERNAL }
    String getMessage() { 'boom' }
}

@CompileStatic
@Introspected
class AbstractTypesPlainAccessError implements AbstractTypesPlainAuthorError {
    AbstractTypesAccessErrorCode getCode() { AbstractTypesAccessErrorCode.DENIED }
    String getMessage() { 'login required' }
}

@CompileStatic
@Introspected
class AbstractTypesPlainUnknownError implements AbstractTypesShelfError {
    String getMessage() { 'unknown' }
}

@CompileStatic
@Introspected
class AbstractTypesShelfPayload {
    final AbstractTypesShelfError error

    AbstractTypesShelfPayload(AbstractTypesShelfError error) {
        this.error = error
    }
}

@CompileStatic
interface AbstractTypesWrapper {
    String getLabel()
}

@CompileStatic
@GraphQLType
interface AbstractTypesMarked extends AbstractTypesWrapper {}

@CompileStatic
@GraphQLType
interface AbstractTypesStamped extends AbstractTypesWrapper {}

@CompileStatic
@Introspected
@GraphQLType(AbstractTypesMarked)
class AbstractTypesMarkedAndStamped implements AbstractTypesMarked, AbstractTypesStamped {
    String getLabel() { 'exact' }
}

// tag::mappings[]
@CompileStatic
@Singleton
@Requires(property = 'tck.scenario', value = 'abstract-types')
class AbstractTypesMappings implements TckTypeMappings {
    @Override
    void register(SchemaMappingDictionary dictionary) {
        dictionary
                .registerType('Song', Song)
                .registerType('Podcast', Podcast)
                .registerType('Missing', Missing)
                .registerType('AbstractTypesServerError', AbstractTypesServerError)
                .registerType('AbstractTypesAccessError', AbstractTypesAccessError)
                .registerType('AbstractTypesPlainServerError', AbstractTypesPlainServerError)
                .registerType('AbstractTypesPlainAccessError', AbstractTypesPlainAccessError)
                .registerType('AbstractTypesShelfPayload', AbstractTypesShelfPayload)
                .registerType('AbstractTypesMarked', AbstractTypesMarked)
                .registerType('AbstractTypesStamped', AbstractTypesStamped)
    }
}
// end::mappings[]

@CompileStatic
@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'abstract-types')
class AbstractTypesQueries {

    private final List<Media> library = [
            new Song('Aria', 245, 'Ada'),
            new Podcast('Weekly', 1800, 'Grace'),
            new Song('Nocturne', 180, 'Lin'),
    ] as List<Media>

    List<Media> library() {
        return library
    }

    Lookup find(String title) {
        Media found = library.find { it.title == title }
        return found != null ? (Lookup) found : new Missing("no media titled $title".toString())
    }

    AbstractTypesAuthorError abstractTypesAuthorError(boolean access) {
        return access ? new AbstractTypesAccessError() : new AbstractTypesServerError()
    }

    AbstractTypesPlainAuthorError abstractTypesPlainAuthorError(boolean access) {
        return access ? new AbstractTypesPlainAccessError() : new AbstractTypesPlainServerError()
    }

    AbstractTypesShelfPayload abstractTypesShelfPayload(boolean unknown) {
        return new AbstractTypesShelfPayload(
                unknown ? new AbstractTypesPlainUnknownError() : new AbstractTypesPlainServerError())
    }

    AbstractTypesWrapper abstractTypesChoice() {
        return new AbstractTypesMarkedAndStamped()
    }

    Lookup abstractTypesSubclassedLookup(String kind) {
        if (kind == 'named') {
            return new AbstractTypesNamedSong('Aria (live)', 245, 'Ada')
        }
        if (kind == 'anonymous') {
            return new Podcast('Weekly (proxy)', 1800, 'Grace') {
                @Override
                String getHost() {
                    return 'Grace (proxy)'
                }
            }
        }
        return new Podcast('Weekly', 1800, 'Grace')
    }
}

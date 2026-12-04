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
import io.micronaut.graphql.tools.mapping.SchemaMappingDictionary;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLType;

import jakarta.inject.Singleton;

import java.util.List;

/**
 * The fixtures of the TCK scenario {@code abstract-types}: an interface and a union of the same classes.
 */
public final class AbstractTypesScenario {

    private AbstractTypesScenario() {
    }

    public interface Media {
        String getTitle();

        int getSeconds();
    }

    public interface Lookup {
    }

    @GraphQLType
    public static class Song implements Media, Lookup {
        private final String title;
        private final int seconds;
        private final String artist;

        public Song(String title, int seconds, String artist) {
            this.title = title;
            this.seconds = seconds;
            this.artist = artist;
        }

        @Override
        public String getTitle() {
            return title;
        }

        @Override
        public int getSeconds() {
            return seconds;
        }

        public String getArtist() {
            return artist;
        }

        public String getCode() {
            return "song-" + title;
        }
    }

    @GraphQLType
    public static class Podcast implements Media, Lookup {
        private final String title;
        private final int seconds;
        private final String host;

        public Podcast(String title, int seconds, String host) {
            this.title = title;
            this.seconds = seconds;
            this.host = host;
        }

        @Override
        public String getTitle() {
            return title;
        }

        @Override
        public int getSeconds() {
            return seconds;
        }

        public String getHost() {
            return host;
        }

        public int getCode() {
            return seconds;
        }
    }

    public static final class AbstractTypesNamedSong extends Song {
        public AbstractTypesNamedSong(String title, int seconds, String artist) {
            super(title, seconds, artist);
        }
    }

    @GraphQLType
    public static class Missing implements Lookup {
        private final String reason;

        public Missing(String reason) {
            this.reason = reason;
        }

        public String getReason() {
            return reason;
        }
    }

    public interface AbstractTypesAuthorError {
    }

    @Introspected
    public enum AbstractTypesServerErrorCode {
        INTERNAL
    }

    @Introspected
    public enum AbstractTypesAccessErrorCode {
        DENIED
    }

    @Introspected
    public static final class AbstractTypesServerError implements AbstractTypesAuthorError {
        public AbstractTypesServerErrorCode getCode() {
            return AbstractTypesServerErrorCode.INTERNAL;
        }

        public String getMessage() {
            return "boom";
        }
    }

    @Introspected
    public static final class AbstractTypesAccessError implements AbstractTypesAuthorError {
        public AbstractTypesAccessErrorCode getCode() {
            return AbstractTypesAccessErrorCode.DENIED;
        }

        public String getMessage() {
            return "login required";
        }
    }

    public interface AbstractTypesShelfError {
    }

    public interface AbstractTypesPlainAuthorError {
    }

    @Introspected
    public static final class AbstractTypesPlainServerError
            implements AbstractTypesShelfError, AbstractTypesPlainAuthorError {
        public AbstractTypesServerErrorCode getCode() {
            return AbstractTypesServerErrorCode.INTERNAL;
        }

        public String getMessage() {
            return "boom";
        }
    }

    @Introspected
    public static final class AbstractTypesPlainAccessError implements AbstractTypesPlainAuthorError {
        public AbstractTypesAccessErrorCode getCode() {
            return AbstractTypesAccessErrorCode.DENIED;
        }

        public String getMessage() {
            return "login required";
        }
    }

    @Introspected
    public static final class AbstractTypesPlainUnknownError implements AbstractTypesShelfError {
        public String getMessage() {
            return "unknown";
        }
    }

    @Introspected
    public static final class AbstractTypesShelfPayload {
        private final AbstractTypesShelfError error;

        public AbstractTypesShelfPayload(AbstractTypesShelfError error) {
            this.error = error;
        }

        public AbstractTypesShelfError getError() {
            return error;
        }
    }

    public interface AbstractTypesWrapper {
        String getLabel();
    }

    @GraphQLType
    public interface AbstractTypesMarked extends AbstractTypesWrapper {}

    @GraphQLType
    public interface AbstractTypesStamped extends AbstractTypesWrapper {}

    @GraphQLType(AbstractTypesMarked.class)
    @Introspected
    public static final class AbstractTypesMarkedAndStamped
            implements AbstractTypesMarked, AbstractTypesStamped {
        public String getLabel() {
            return "exact";
        }
    }

// tag::mappings[]
    @Singleton
    @Requires(property = "tck.scenario", value = "abstract-types")
    public static class Mappings implements TckTypeMappings {
        @Override
        public void register(SchemaMappingDictionary dictionary) {
            dictionary
                    .registerType("Song", Song.class)
                    .registerType("Podcast", Podcast.class)
                    .registerType("Missing", Missing.class)
                    .registerType("AbstractTypesServerError", AbstractTypesServerError.class)
                    .registerType("AbstractTypesAccessError", AbstractTypesAccessError.class)
                    .registerType("AbstractTypesPlainServerError", AbstractTypesPlainServerError.class)
                    .registerType("AbstractTypesPlainAccessError", AbstractTypesPlainAccessError.class)
                    .registerType("AbstractTypesShelfPayload", AbstractTypesShelfPayload.class)
                    .registerType("AbstractTypesMarked", AbstractTypesMarked.class)
                    .registerType("AbstractTypesStamped", AbstractTypesStamped.class);
        }
    }
// end::mappings[]

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "abstract-types")
    public static class Queries {

        private final List<Media> library = List.of(
                new Song("Aria", 245, "Ada"),
                new Podcast("Weekly", 1800, "Grace"),
                new Song("Nocturne", 180, "Lin"));

        public List<Media> library() {
            return library;
        }

        public Lookup find(String title) {
            return library.stream()
                    .filter(media -> media.getTitle().equals(title))
                    .map(Lookup.class::cast)
                    .findFirst()
                    .orElseGet(() -> new Missing("no media titled " + title));
        }

        public AbstractTypesAuthorError abstractTypesAuthorError(boolean access) {
            return access ? new AbstractTypesAccessError() : new AbstractTypesServerError();
        }

        public AbstractTypesPlainAuthorError abstractTypesPlainAuthorError(boolean access) {
            return access ? new AbstractTypesPlainAccessError() : new AbstractTypesPlainServerError();
        }

        public AbstractTypesShelfPayload abstractTypesShelfPayload(boolean unknown) {
            return new AbstractTypesShelfPayload(unknown
                    ? new AbstractTypesPlainUnknownError()
                    : new AbstractTypesPlainServerError());
        }

        public AbstractTypesWrapper abstractTypesChoice() {
            return new AbstractTypesMarkedAndStamped();
        }

        public Lookup abstractTypesSubclassedLookup(String kind) {
            if ("named".equals(kind)) {
                return new AbstractTypesNamedSong("Aria (live)", 245, "Ada");
            }
            if ("anonymous".equals(kind)) {
                return new Podcast("Weekly (proxy)", 1800, "Grace") {
                    @Override
                    public String getHost() {
                        return "Grace (proxy)";
                    }
                };
            }
            return new Podcast("Weekly", 1800, "Grace");
        }
    }

}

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

/** Fixtures for the TCK scenario {@code interface-inheritance}. */
public final class InterfaceInheritanceScenario {

    private InterfaceInheritanceScenario() {
    }

    public interface BaseNode {
        String getId();
    }

    public interface InheritedMedia extends BaseNode {
        String getTitle();
    }

    @GraphQLType(name = "InheritanceVideo")
    public static final class InheritanceVideo implements InheritedMedia {
        private final String id;
        private final String title;
        private final int duration;

        InheritanceVideo(String id, String title, int duration) {
            this.id = id;
            this.title = title;
            this.duration = duration;
        }

        @Override
        public String getId() {
            return id;
        }

        @Override
        public String getTitle() {
            return title;
        }

        public int getDuration() {
            return duration;
        }
    }

    @GraphQLType(name = "InheritancePodcast")
    public static final class InheritancePodcast implements InheritedMedia {
        private final String id;
        private final String title;
        private final String host;

        InheritancePodcast(String id, String title, String host) {
            this.id = id;
            this.title = title;
            this.host = host;
        }

        @Override
        public String getId() {
            return id;
        }

        @Override
        public String getTitle() {
            return title;
        }

        public String getHost() {
            return host;
        }
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "interface-inheritance")
    public static class Queries {

        private final List<InheritedMedia> media = List.of(
                new InheritanceVideo("v1", "Intro", 90),
                new InheritancePodcast("p1", "Talk", "Ann"));

        public List<InheritedMedia> inheritanceMedia() {
            return media;
        }

        public BaseNode inheritanceNode(String id) {
            return media.stream().filter(item -> item.getId().equals(id)).findFirst().orElse(null);
        }
    }

}

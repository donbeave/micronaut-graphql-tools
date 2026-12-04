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

interface BaseNode {
    String getId()
}

interface InheritedMedia extends BaseNode {
    String getTitle()
}

@CompileStatic
@GraphQLType(name = 'InheritanceVideo')
class InheritanceVideo implements InheritedMedia {
    final String id
    final String title
    final int duration

    InheritanceVideo(String id, String title, int duration) {
        this.id = id
        this.title = title
        this.duration = duration
    }
}

@CompileStatic
@GraphQLType(name = 'InheritancePodcast')
class InheritancePodcast implements InheritedMedia {
    final String id
    final String title
    final String host

    InheritancePodcast(String id, String title, String host) {
        this.id = id
        this.title = title
        this.host = host
    }
}

@CompileStatic
@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'interface-inheritance')
class InterfaceInheritanceQueries {

    private final List<InheritedMedia> media = [
            new InheritanceVideo('v1', 'Intro', 90),
            new InheritancePodcast('p1', 'Talk', 'Ann'),
    ] as List<InheritedMedia>

    List<InheritedMedia> inheritanceMedia() {
        return media
    }

    BaseNode inheritanceNode(String id) {
        return media.find { it.id == id }
    }
}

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

import graphql.execution.DataFetcherResult
import graphql.schema.DataFetchingEnvironment
import groovy.transform.CompileStatic
import io.micronaut.context.annotation.Requires
import io.micronaut.core.annotation.Introspected
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import io.micronaut.graphql.tools.mapping.SchemaMappingDictionary
import jakarta.inject.Singleton

import java.nio.charset.StandardCharsets
import java.util.Base64

@CompileStatic
interface FieldResolverBeforeSection {
    String getId()
    String getTitle()
}

@CompileStatic
interface FieldResolverAfterSection {
    String getId()
    String getTitle()
}

@CompileStatic
@Introspected
class FieldResolverBeforeText implements FieldResolverBeforeSection {
    final String id = 'notes'
    final String title = 'Notes'
    final String text = 'Some text'
}

@CompileStatic
@Introspected
class FieldResolverBeforeMedia implements FieldResolverBeforeSection {
    final String id = 'cover'
    final String title = 'Cover'
    final String url = 'https://example.com/c.png'
}

@CompileStatic
@Introspected
class FieldResolverAfterText implements FieldResolverAfterSection {
    final String id = 'notes'
    final String title = 'Notes'
    final String text = 'Some text'
}

@CompileStatic
@Introspected
class FieldResolverAfterMedia implements FieldResolverAfterSection {
    final String id = 'cover'
    final String title = 'Cover'
    final String url = 'https://example.com/c.png'
}

@CompileStatic
@Singleton
@GraphQLTypeResolver(FieldResolverBeforeSection)
@Requires(property = 'tck.scenario', value = 'interface-field-resolver')
class FieldResolverBeforeSectionResolver {
    String summary(FieldResolverBeforeSection section) {
        return "Summary of ${section.title}"
    }
}

@CompileStatic
@Singleton
@GraphQLTypeResolver(FieldResolverAfterSection)
@Requires(property = 'tck.scenario', value = 'interface-field-resolver')
class FieldResolverAfterSectionResolver {
    String summary(FieldResolverAfterSection section) {
        return "Summary of ${section.title}"
    }
}

@CompileStatic
interface FieldResolverBaseNode {
    String getId()
}

@CompileStatic
interface FieldResolverInheritedMedia extends FieldResolverBaseNode {
    String getTitle()
}

@CompileStatic
@Introspected
class FieldResolverVideo implements FieldResolverInheritedMedia {
    final String id = 'v1'
    final String title = 'Intro'
    final int duration = 90
}

@CompileStatic
@Introspected
class FieldResolverPodcast implements FieldResolverInheritedMedia {
    final String id = 'p1'
    final String title = 'Talk'
    final String host = 'Ann'
}

@CompileStatic
@Singleton
@GraphQLTypeResolver(FieldResolverBaseNode)
@Requires(property = 'tck.scenario', value = 'interface-field-resolver')
class FieldResolverBaseNodeResolver {
    String label(FieldResolverBaseNode node) {
        return "Node ${node.id}"
    }
}

@CompileStatic
@Singleton
@GraphQLTypeResolver(FieldResolverBaseNode)
@Requires(property = 'tck.scenario', value = 'interface-field-resolver')
class FieldResolverBaseNodeIdResolver {
    @GraphQLSchemaCoordinate('InterfaceResolverBaseNode.id')
    String id(FieldResolverBaseNode node) {
        String typeName = node instanceof FieldResolverPodcast ? 'InterfaceResolverPodcast' : 'InterfaceResolverVideo'
        return Base64.getEncoder().encodeToString("${typeName}:${node.id}".getBytes(StandardCharsets.UTF_8))
    }
}

@CompileStatic
interface FieldResolverCoordinateSection {
    String getTitle()
}

@CompileStatic
@Introspected
class FieldResolverCoordinateText implements FieldResolverCoordinateSection {
    final String title = 'Notes'
    final String text = 'Some text'
}

@CompileStatic
@Introspected
class FieldResolverCoordinateMedia implements FieldResolverCoordinateSection {
    final String title = 'Cover'
}

@CompileStatic
@Introspected
class FieldResolverBookPage {
    final String id

    FieldResolverBookPage(String id) {
        this.id = id
    }
}

@CompileStatic
@Singleton
@GraphQLTypeResolver(FieldResolverBookPage.class)
@Requires(property = 'tck.scenario', value = 'interface-field-resolver')
class FieldResolverBookPageResolver {
    List<FieldResolverBeforeSection> sections(FieldResolverBookPage book) {
        if (book.id == 'unknown') {
            return [new FieldResolverBeforeText(), new FieldResolverUnknownSection()]
        }
        return [new FieldResolverBeforeText(), new FieldResolverBeforeMedia()]
    }
}

@CompileStatic
@Singleton
@GraphQLTypeResolver(FieldResolverCoordinateSection)
@Requires(property = 'tck.scenario', value = 'interface-field-resolver')
class FieldResolverCoordinateSectionResolver {
    @GraphQLSchemaCoordinate('InterfaceResolverCoordinateSection.summary')
    String summary(FieldResolverCoordinateSection section) {
        return "Coordinate summary of ${section.title}"
    }
}

@CompileStatic
interface FieldResolverBlock {
    String getId()
    FieldResolverBlockKind getKind()
}

@Introspected
enum FieldResolverBlockKind {
    BOOKS,
    BANNER
}

@CompileStatic
@Introspected
class FieldResolverBook {
    final String id = '1'
    final String title = 'One'
}

@CompileStatic
@Introspected
class FieldResolverBookListBlock implements FieldResolverBlock {
    final String id = 'bestsellers'
    final FieldResolverBlockKind kind = FieldResolverBlockKind.BOOKS
    final String title = 'Bestsellers'
    final List<FieldResolverBook> books = [new FieldResolverBook()]
}

@CompileStatic
@Introspected
class FieldResolverBannerBlock implements FieldResolverBlock {
    final String id = 'banner'
    final FieldResolverBlockKind kind = FieldResolverBlockKind.BANNER
    final String imageUrl = 'https://example.com/b.png'
}

@CompileStatic
@Introspected
class FieldResolverShelf {
    final boolean hasNext = false
    final List<DataFetcherResult<FieldResolverBlock>> blocks = [
            DataFetcherResult.<FieldResolverBlock> newResult()
                    .data(new FieldResolverBookListBlock())
                    .localContext('from-bestsellers')
                    .build(),
            DataFetcherResult.<FieldResolverBlock> newResult()
                    .data(new FieldResolverBannerBlock())
                    .build()
    ]
}

@CompileStatic
@Singleton
@GraphQLTypeResolver(FieldResolverBookListBlock)
@Requires(property = 'tck.scenario', value = 'interface-field-resolver')
class FieldResolverBookListBlockResolver {
    String subtitle(FieldResolverBookListBlock block, DataFetchingEnvironment environment) {
        return "localContext=${environment.localContext}"
    }
}

@CompileStatic
@Introspected
class FieldResolverUnknownSection implements FieldResolverBeforeSection {
    String getId() { 'unknown' }
    String getTitle() { 'Unknown' }
}

@CompileStatic
@Singleton
@Requires(property = 'tck.scenario', value = 'interface-field-resolver')
class InterfaceFieldResolverMappings implements TckTypeMappings {
    @Override
    void register(SchemaMappingDictionary dictionary) {
        dictionary
                .registerType('InterfaceResolverBefore', FieldResolverBeforeSection)
                .registerType('InterfaceResolverAfter', FieldResolverAfterSection)
                .registerType('InterfaceResolverBaseNode', FieldResolverBaseNode)
                .registerType('InterfaceResolverMedia', FieldResolverInheritedMedia)
                .registerType('InterfaceResolverCoordinateSection', FieldResolverCoordinateSection)
                .registerType('InterfaceResolverBookPage', FieldResolverBookPage)
                .registerType('InterfaceResolverBlock', FieldResolverBlock)
                .registerType('InterfaceResolverShelf', FieldResolverShelf)
                .registerType('InterfaceResolverBook', FieldResolverBook)
                .registerType('InterfaceResolverBeforeText', FieldResolverBeforeText)
                .registerType('InterfaceResolverBeforeMedia', FieldResolverBeforeMedia)
                .registerType('InterfaceResolverAfterText', FieldResolverAfterText)
                .registerType('InterfaceResolverAfterMedia', FieldResolverAfterMedia)
                .registerType('InterfaceResolverVideo', FieldResolverVideo)
                .registerType('InterfaceResolverPodcast', FieldResolverPodcast)
                .registerType('InterfaceResolverCoordinateText', FieldResolverCoordinateText)
                .registerType('InterfaceResolverCoordinateMedia', FieldResolverCoordinateMedia)
                .registerType('InterfaceResolverBookListBlock', FieldResolverBookListBlock)
                .registerType('InterfaceResolverBannerBlock', FieldResolverBannerBlock)
    }
}

@CompileStatic
@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'interface-field-resolver')
class InterfaceFieldResolverQueries {
    List<FieldResolverBeforeSection> interfaceResolverSectionsBefore() {
        return [new FieldResolverBeforeText(), new FieldResolverBeforeMedia()]
    }

    FieldResolverBeforeText interfaceResolverTextBefore() {
        return new FieldResolverBeforeText()
    }

    FieldResolverAfterText interfaceResolverTextAfter() {
        return new FieldResolverAfterText()
    }

    List<FieldResolverAfterSection> interfaceResolverSectionsAfter() {
        return [new FieldResolverAfterText(), new FieldResolverAfterMedia()]
    }

    List<FieldResolverInheritedMedia> interfaceResolverMedia() {
        return [new FieldResolverVideo(), new FieldResolverPodcast()]
    }

    FieldResolverBaseNode interfaceResolverNode(String id) {
        return id == 'p1' ? new FieldResolverPodcast() : new FieldResolverVideo()
    }

    List<FieldResolverCoordinateSection> interfaceResolverCoordinateSections() {
        return [new FieldResolverCoordinateText(), new FieldResolverCoordinateMedia()]
    }

    FieldResolverBookPage interfaceResolverBook(String id) {
        return new FieldResolverBookPage(id)
    }

    FieldResolverShelf interfaceResolverShelf() {
        return new FieldResolverShelf()
    }

}

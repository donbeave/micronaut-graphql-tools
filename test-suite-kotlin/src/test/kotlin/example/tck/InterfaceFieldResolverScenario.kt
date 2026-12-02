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
import io.micronaut.context.annotation.Requires
import io.micronaut.core.annotation.Introspected
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import io.micronaut.graphql.tools.mapping.SchemaMappingDictionary
import jakarta.inject.Singleton
import java.nio.charset.StandardCharsets
import java.util.Base64

private const val SCENARIO = "interface-field-resolver"

interface FieldResolverBeforeSection {
    val id: String
    val title: String
}

interface FieldResolverAfterSection {
    val id: String
    val title: String
}

@Introspected
data class FieldResolverBeforeText(
    override val id: String = "notes",
    override val title: String = "Notes",
    val text: String = "Some text",
) : FieldResolverBeforeSection

@Introspected
data class FieldResolverBeforeMedia(
    override val id: String = "cover",
    override val title: String = "Cover",
    val url: String = "https://example.com/c.png",
) : FieldResolverBeforeSection

@Introspected
data class FieldResolverAfterText(
    override val id: String = "notes",
    override val title: String = "Notes",
    val text: String = "Some text",
) : FieldResolverAfterSection

@Introspected
data class FieldResolverAfterMedia(
    override val id: String = "cover",
    override val title: String = "Cover",
    val url: String = "https://example.com/c.png",
) : FieldResolverAfterSection

@Singleton
@GraphQLTypeResolver(FieldResolverBeforeSection::class)
@Requires(property = "tck.scenario", value = SCENARIO)
class FieldResolverBeforeSectionResolver {
    fun summary(section: FieldResolverBeforeSection): String = "Summary of ${section.title}"
}

@Singleton
@GraphQLTypeResolver(FieldResolverAfterSection::class)
@Requires(property = "tck.scenario", value = SCENARIO)
class FieldResolverAfterSectionResolver {
    fun summary(section: FieldResolverAfterSection): String = "Summary of ${section.title}"
}

interface FieldResolverBaseNode {
    val id: String
}

interface FieldResolverInheritedMedia : FieldResolverBaseNode {
    val title: String
}

@Introspected
data class FieldResolverVideo(
    override val id: String = "v1",
    override val title: String = "Intro",
    val duration: Int = 90,
) : FieldResolverInheritedMedia

@Introspected
data class FieldResolverPodcast(
    override val id: String = "p1",
    override val title: String = "Talk",
    val host: String = "Ann",
) : FieldResolverInheritedMedia

@Singleton
@GraphQLTypeResolver(FieldResolverBaseNode::class)
@Requires(property = "tck.scenario", value = SCENARIO)
class FieldResolverBaseNodeResolver {
    fun label(node: FieldResolverBaseNode): String = "Node ${node.id}"
}

@Singleton
@GraphQLTypeResolver(FieldResolverBaseNode::class)
@Requires(property = "tck.scenario", value = SCENARIO)
class FieldResolverBaseNodeIdResolver {
    @GraphQLSchemaCoordinate("InterfaceResolverBaseNode.id")
    fun id(node: FieldResolverBaseNode): String {
        val typeName = if (node is FieldResolverPodcast) "InterfaceResolverPodcast" else "InterfaceResolverVideo"
        val rawId = "$typeName:${node.id}".toByteArray(StandardCharsets.UTF_8)
        return Base64.getEncoder().encodeToString(rawId)
    }
}

interface FieldResolverCoordinateSection {
    val title: String
}

@Introspected
data class FieldResolverCoordinateText(
    override val title: String = "Notes",
    val text: String = "Some text",
) : FieldResolverCoordinateSection

@Introspected
data class FieldResolverCoordinateMedia(override val title: String = "Cover") : FieldResolverCoordinateSection

@Introspected
data class FieldResolverBookPage(val id: String)

@Singleton
@GraphQLTypeResolver(FieldResolverBookPage::class)
@Requires(property = "tck.scenario", value = SCENARIO)
class FieldResolverBookPageResolver {
    fun sections(book: FieldResolverBookPage): List<FieldResolverBeforeSection> =
        if (book.id == "unknown") {
            listOf(FieldResolverBeforeText(), FieldResolverUnknownSection())
        } else {
            listOf(FieldResolverBeforeText(), FieldResolverBeforeMedia())
        }
}

@Singleton
@GraphQLTypeResolver(FieldResolverCoordinateSection::class)
@Requires(property = "tck.scenario", value = SCENARIO)
class FieldResolverCoordinateSectionResolver {
    @GraphQLSchemaCoordinate("InterfaceResolverCoordinateSection.summary")
    fun summary(section: FieldResolverCoordinateSection): String = "Coordinate summary of ${section.title}"
}

interface FieldResolverBlock {
    val id: String
    val kind: FieldResolverBlockKind
}

@Introspected
enum class FieldResolverBlockKind {
    BOOKS,
    BANNER,
}

@Introspected
data class FieldResolverBook(val id: String = "1", val title: String = "One")

@Introspected
data class FieldResolverBookListBlock(
    override val id: String = "bestsellers",
    override val kind: FieldResolverBlockKind = FieldResolverBlockKind.BOOKS,
    val title: String = "Bestsellers",
    val books: List<FieldResolverBook> = listOf(FieldResolverBook()),
) : FieldResolverBlock

@Introspected
data class FieldResolverBannerBlock(
    override val id: String = "banner",
    override val kind: FieldResolverBlockKind = FieldResolverBlockKind.BANNER,
    val imageUrl: String = "https://example.com/b.png",
) : FieldResolverBlock

@Introspected
data class FieldResolverShelf(
    val hasNext: Boolean = false,
    val blocks: List<DataFetcherResult<FieldResolverBlock>> = listOf(
        DataFetcherResult.newResult<FieldResolverBlock>()
            .data(FieldResolverBookListBlock())
            .localContext("from-bestsellers")
            .build(),
        DataFetcherResult.newResult<FieldResolverBlock>()
            .data(FieldResolverBannerBlock())
            .build(),
    ),
)

@Singleton
@GraphQLTypeResolver(FieldResolverBookListBlock::class)
@Requires(property = "tck.scenario", value = SCENARIO)
class FieldResolverBookListBlockResolver {
    fun subtitle(block: FieldResolverBookListBlock, environment: DataFetchingEnvironment): String =
        "localContext=${environment.getLocalContext<String>()}"
}

@Introspected
class FieldResolverUnknownSection : FieldResolverBeforeSection {
    override val id: String = "unknown"
    override val title: String = "Unknown"
}

@Singleton
@Requires(property = "tck.scenario", value = SCENARIO)
class InterfaceFieldResolverMappings : TckTypeMappings {
    override fun register(dictionary: SchemaMappingDictionary) {
        dictionary
            .registerType("InterfaceResolverBefore", FieldResolverBeforeSection::class.java)
            .registerType("InterfaceResolverAfter", FieldResolverAfterSection::class.java)
            .registerType("InterfaceResolverBaseNode", FieldResolverBaseNode::class.java)
            .registerType("InterfaceResolverMedia", FieldResolverInheritedMedia::class.java)
            .registerType("InterfaceResolverCoordinateSection", FieldResolverCoordinateSection::class.java)
            .registerType("InterfaceResolverBookPage", FieldResolverBookPage::class.java)
            .registerType("InterfaceResolverBlock", FieldResolverBlock::class.java)
            .registerType("InterfaceResolverShelf", FieldResolverShelf::class.java)
            .registerType("InterfaceResolverBook", FieldResolverBook::class.java)
            .registerType("InterfaceResolverBeforeText", FieldResolverBeforeText::class.java)
            .registerType("InterfaceResolverBeforeMedia", FieldResolverBeforeMedia::class.java)
            .registerType("InterfaceResolverAfterText", FieldResolverAfterText::class.java)
            .registerType("InterfaceResolverAfterMedia", FieldResolverAfterMedia::class.java)
            .registerType("InterfaceResolverVideo", FieldResolverVideo::class.java)
            .registerType("InterfaceResolverPodcast", FieldResolverPodcast::class.java)
            .registerType("InterfaceResolverCoordinateText", FieldResolverCoordinateText::class.java)
            .registerType("InterfaceResolverCoordinateMedia", FieldResolverCoordinateMedia::class.java)
            .registerType("InterfaceResolverBookListBlock", FieldResolverBookListBlock::class.java)
            .registerType("InterfaceResolverBannerBlock", FieldResolverBannerBlock::class.java)
    }
}

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = SCENARIO)
class InterfaceFieldResolverQueries {
    fun interfaceResolverSectionsBefore(): List<FieldResolverBeforeSection> =
        listOf(FieldResolverBeforeText(), FieldResolverBeforeMedia())

    fun interfaceResolverTextBefore(): FieldResolverBeforeText = FieldResolverBeforeText()

    fun interfaceResolverTextAfter(): FieldResolverAfterText = FieldResolverAfterText()

    fun interfaceResolverSectionsAfter(): List<FieldResolverAfterSection> =
        listOf(FieldResolverAfterText(), FieldResolverAfterMedia())

    fun interfaceResolverMedia(): List<FieldResolverInheritedMedia> =
        listOf(FieldResolverVideo(), FieldResolverPodcast())

    fun interfaceResolverNode(id: String): FieldResolverBaseNode =
        if (id == "p1") FieldResolverPodcast() else FieldResolverVideo()

    fun interfaceResolverCoordinateSections(): List<FieldResolverCoordinateSection> =
        listOf(FieldResolverCoordinateText(), FieldResolverCoordinateMedia())

    fun interfaceResolverBook(id: String): FieldResolverBookPage = FieldResolverBookPage(id)

    fun interfaceResolverShelf(): FieldResolverShelf = FieldResolverShelf()

}

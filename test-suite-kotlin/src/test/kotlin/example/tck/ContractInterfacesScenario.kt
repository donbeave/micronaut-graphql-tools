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
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import io.micronaut.graphql.tools.mapping.SchemaMappingDictionary
import jakarta.inject.Singleton

@GraphQLType
interface ReviewGraph {
    val text: String
    val rating: Int
}

class ReviewModel(override val text: String, override val rating: Int) : ReviewGraph

class FeaturedReviewModel(override val text: String, override val rating: Int, val badge: String) : ReviewGraph

@GraphQLType
interface LineItemGraph {
    val name: String
    val amount: Int
}

@GraphQLType(LineItemGraph::class)
class LineItemModel(override val name: String, override val amount: Int) : LineItemGraph

@GraphQLType(LineItemGraph::class)
class DetailedLineItemModel(override val name: String, override val amount: Int, val description: String) : LineItemGraph

@Introspected
interface TagGraph {
    val label: String
}

class TagModel(override val label: String) : TagGraph

class SystemTagModel : TagGraph {
    override val label: String get() = "poetry"
}

interface FaceGraph {
    val label: String
}

@GraphQLType
interface CardGraph : FaceGraph

@GraphQLType(CardGraph::class)
class CardModel(override val label: String) : CardGraph

@GraphQLType(CardGraph::class)
class FoilCardModel(override val label: String) : CardGraph

interface BoardPieceGraph {
    val label: String
}

@GraphQLType
interface TileGraph : BoardPieceGraph

@GraphQLType(TileGraph::class)
class TileModel(override val label: String) : TileGraph

@GraphQLType(TileGraph::class)
class GlazedTileModel(override val label: String) : TileGraph

interface ChapterGraph {
    val title: String
}

@GraphQLType(ChapterGraph::class)
class ChapterModel(override val title: String, val wordCount: Int) : ChapterGraph

@Singleton
@Requires(property = "tck.scenario", value = "contract-interfaces")
class ContractInterfacesMappings : TckTypeMappings {
    override fun register(dictionary: SchemaMappingDictionary) {
        dictionary.registerType("Card", CardGraph::class.java)
        dictionary.registerType("Tile", TileGraph::class.java)
    }
}

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "contract-interfaces")
class ContractInterfacesQueries {
    fun reviews(): List<ReviewGraph> = listOf(ReviewModel("Solid", 4), FeaturedReviewModel("A classic", 5, "editor"))

    fun item(): LineItemModel = LineItemModel("Paper", 3)

    fun items(): List<LineItemGraph> = listOf(item(), DetailedLineItemModel("Ink", 7, "black"))

    fun tags(): List<TagGraph> = listOf(TagModel("fiction"), SystemTagModel())

    fun chapter(): ChapterGraph = ChapterModel("Openings", 1200)

    fun featuredCard(): CardModel = CardModel("Ace")

    fun deck(): List<FaceGraph> = listOf(featuredCard(), FoilCardModel("Ace (foil)"))

    fun board(): List<BoardPieceGraph> = listOf(featuredTile(), GlazedTileModel("Square (glazed)"))

    fun featuredTile(): TileModel = TileModel("Square")
}

@Singleton
@GraphQLTypeResolver(ReviewGraph::class)
@Requires(property = "tck.scenario", value = "contract-interfaces")
class ReviewResolver {
    fun summary(review: ReviewGraph): String = "${review.text} (${review.rating})"
}

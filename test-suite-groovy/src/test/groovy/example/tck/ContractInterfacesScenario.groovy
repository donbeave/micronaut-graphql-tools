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
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import io.micronaut.graphql.tools.mapping.SchemaMappingDictionary
import jakarta.inject.Singleton

@GraphQLType
interface ReviewGraph {
    String getText()
    int getRating()
}

class ReviewModel implements ReviewGraph {
    String text
    int rating
}

class FeaturedReviewModel implements ReviewGraph {
    String text
    int rating
    String badge
}

@GraphQLType
interface LineItemGraph {
    String getName()
    int getAmount()
}

@GraphQLType(LineItemGraph)
class LineItemModel implements LineItemGraph {
    String name
    int amount
}

@GraphQLType(LineItemGraph)
class DetailedLineItemModel implements LineItemGraph {
    String name
    int amount
    String description
}

@Introspected
interface TagGraph {
    String getLabel()
}

class TagModel implements TagGraph {
    String label
}

class SystemTagModel implements TagGraph {
    @Override
    String getLabel() {
        return 'poetry'
    }
}

interface FaceGraph {
    String getLabel()
}

@GraphQLType
interface CardGraph extends FaceGraph {
}

@GraphQLType(CardGraph)
class CardModel implements CardGraph {
    String label
}

@GraphQLType(CardGraph)
class FoilCardModel implements CardGraph {
    String label
}

interface BoardPieceGraph {
    String getLabel()
}

@GraphQLType
interface TileGraph extends BoardPieceGraph {
}

@GraphQLType(TileGraph)
class TileModel implements TileGraph {
    String label
}

@GraphQLType(TileGraph)
class GlazedTileModel implements TileGraph {
    String label
}

interface ChapterGraph {
    String getTitle()
}

@GraphQLType(ChapterGraph)
class ChapterModel implements ChapterGraph {
    String title
    int wordCount
}

@CompileStatic
@Singleton
@Requires(property = 'tck.scenario', value = 'contract-interfaces')
class ContractInterfacesMappings implements TckTypeMappings {
    @Override
    void register(SchemaMappingDictionary dictionary) {
        dictionary.registerType('Card', CardGraph)
        dictionary.registerType('Tile', TileGraph)
    }
}

@CompileStatic
@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'contract-interfaces')
class ContractInterfacesQueries {

    List<ReviewGraph> reviews() {
        return [
                new ReviewModel(text: 'Solid', rating: 4),
                new FeaturedReviewModel(text: 'A classic', rating: 5, badge: 'editor'),
        ]
    }

    LineItemModel item() {
        return new LineItemModel(name: 'Paper', amount: 3)
    }

    List<LineItemGraph> items() {
        return [item(), new DetailedLineItemModel(name: 'Ink', amount: 7, description: 'black')]
    }

    List<TagGraph> tags() {
        return [new TagModel(label: 'fiction'), new SystemTagModel()]
    }

    ChapterGraph chapter() {
        return new ChapterModel(title: 'Openings', wordCount: 1200)
    }

    CardModel featuredCard() {
        return new CardModel(label: 'Ace')
    }

    List<FaceGraph> deck() {
        return [featuredCard(), new FoilCardModel(label: 'Ace (foil)')]
    }

    List<BoardPieceGraph> board() {
        return [featuredTile(), new GlazedTileModel(label: 'Square (glazed)')]
    }

    TileModel featuredTile() {
        return new TileModel(label: 'Square')
    }
}

@CompileStatic
@Singleton
@GraphQLTypeResolver(ReviewGraph)
@Requires(property = 'tck.scenario', value = 'contract-interfaces')
class ReviewResolver {

    String summary(ReviewGraph review) {
        return review.text + ' (' + review.rating + ')'
    }
}

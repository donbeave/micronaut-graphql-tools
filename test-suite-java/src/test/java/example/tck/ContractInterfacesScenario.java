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
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLType;
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import io.micronaut.graphql.tools.mapping.SchemaMappingDictionary;
import jakarta.inject.Singleton;

import java.util.List;

/** Fixtures for the TCK contract-interfaces scenario. */
public final class ContractInterfacesScenario {

    private ContractInterfacesScenario() {
    }

    @GraphQLType
    public interface ReviewGraph {
        String getText();

        int getRating();
    }

    public record ReviewModel(String text, int rating) implements ReviewGraph {
        @Override
        public String getText() {
            return text;
        }

        @Override
        public int getRating() {
            return rating;
        }
    }

    public record FeaturedReviewModel(String text, int rating, String badge) implements ReviewGraph {
        @Override
        public String getText() {
            return text;
        }

        @Override
        public int getRating() {
            return rating;
        }
    }

    @GraphQLType
    public interface LineItemGraph {
        String getName();

        int getAmount();
    }

    @GraphQLType(LineItemGraph.class)
    public record LineItemModel(String name, int amount) implements LineItemGraph {
        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getAmount() {
            return amount;
        }
    }

    @GraphQLType(LineItemGraph.class)
    public record DetailedLineItemModel(String name, int amount, String description) implements LineItemGraph {
        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getAmount() {
            return amount;
        }
    }

    @Introspected
    public interface TagGraph {
        String getLabel();
    }

    public record TagModel(String label) implements TagGraph {
        @Override
        public String getLabel() {
            return label;
        }
    }

    public static final class SystemTagModel implements TagGraph {
        @Override
        public String getLabel() {
            return "poetry";
        }
    }

    public interface FaceGraph {
        String getLabel();
    }

    @GraphQLType
    public interface CardGraph extends FaceGraph {
    }

    @GraphQLType(CardGraph.class)
    public record CardModel(String label) implements CardGraph {
        @Override
        public String getLabel() {
            return label;
        }
    }

    @GraphQLType(CardGraph.class)
    public record FoilCardModel(String label) implements CardGraph {
        @Override
        public String getLabel() {
            return label;
        }
    }

    public interface BoardPieceGraph {
        String getLabel();
    }

    @GraphQLType
    public interface TileGraph extends BoardPieceGraph {
    }

    @GraphQLType(TileGraph.class)
    public record TileModel(String label) implements TileGraph {
        @Override
        public String getLabel() {
            return label;
        }
    }

    @GraphQLType(TileGraph.class)
    public record GlazedTileModel(String label) implements TileGraph {
        @Override
        public String getLabel() {
            return label;
        }
    }

    public interface ChapterGraph {
        String getTitle();
    }

    @GraphQLType(ChapterGraph.class)
    public record ChapterModel(String title, int wordCount) implements ChapterGraph {
        @Override
        public String getTitle() {
            return title;
        }
    }

    @Singleton
    @Requires(property = "tck.scenario", value = "contract-interfaces")
    public static class Mappings implements TckTypeMappings {
        @Override
        public void register(SchemaMappingDictionary dictionary) {
            dictionary.registerType("Card", CardGraph.class);
            dictionary.registerType("Tile", TileGraph.class);
        }
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "contract-interfaces")
    public static class Queries {

        public List<ReviewGraph> reviews() {
            return List.of(new ReviewModel("Solid", 4), new FeaturedReviewModel("A classic", 5, "editor"));
        }

        public LineItemModel item() {
            return new LineItemModel("Paper", 3);
        }

        public List<LineItemGraph> items() {
            return List.of(item(), new DetailedLineItemModel("Ink", 7, "black"));
        }

        public List<TagGraph> tags() {
            return List.of(new TagModel("fiction"), new SystemTagModel());
        }

        public ChapterGraph chapter() {
            return new ChapterModel("Openings", 1200);
        }

        public CardModel featuredCard() {
            return new CardModel("Ace");
        }

        public List<FaceGraph> deck() {
            return List.of(featuredCard(), new FoilCardModel("Ace (foil)"));
        }

        public List<BoardPieceGraph> board() {
            return List.of(featuredTile(), new GlazedTileModel("Square (glazed)"));
        }

        public TileModel featuredTile() {
            return new TileModel("Square");
        }
    }

    @Singleton
    @GraphQLTypeResolver(ReviewGraph.class)
    @Requires(property = "tck.scenario", value = "contract-interfaces")
    public static class ReviewResolver {

        public String summary(ReviewGraph review) {
            return review.getText() + " (" + review.getRating() + ")";
        }
    }
}

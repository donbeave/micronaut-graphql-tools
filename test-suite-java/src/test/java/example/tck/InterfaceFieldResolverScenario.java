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

import graphql.execution.DataFetcherResult;
import graphql.schema.DataFetchingEnvironment;
import io.micronaut.context.annotation.Requires;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate;
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import io.micronaut.graphql.tools.mapping.SchemaMappingDictionary;
import jakarta.inject.Singleton;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

/** Fixtures for the TCK scenario {@code interface-field-resolver}. */
public final class InterfaceFieldResolverScenario {

    private static final String SCENARIO = "interface-field-resolver";

    private InterfaceFieldResolverScenario() {
    }

    public interface BeforeSection {
        String getId();

        String getTitle();
    }

    public interface AfterSection {
        String getId();

        String getTitle();
    }

    @Introspected
    public static final class BeforeText implements BeforeSection {
        private final String id = "notes";
        private final String title = "Notes";
        private final String text = "Some text";

        @Override
        public String getId() {
            return id;
        }

        @Override
        public String getTitle() {
            return title;
        }

        public String getText() {
            return text;
        }
    }

    @Introspected
    public static final class BeforeMedia implements BeforeSection {
        private final String id = "cover";
        private final String title = "Cover";
        private final String url = "https://example.com/c.png";

        @Override
        public String getId() {
            return id;
        }

        @Override
        public String getTitle() {
            return title;
        }

        public String getUrl() {
            return url;
        }
    }

    @Introspected
    public static final class AfterText implements AfterSection {
        private final String id = "notes";
        private final String title = "Notes";
        private final String text = "Some text";

        @Override
        public String getId() {
            return id;
        }

        @Override
        public String getTitle() {
            return title;
        }

        public String getText() {
            return text;
        }
    }

    @Introspected
    public static final class AfterMedia implements AfterSection {
        private final String id = "cover";
        private final String title = "Cover";
        private final String url = "https://example.com/c.png";

        @Override
        public String getId() {
            return id;
        }

        @Override
        public String getTitle() {
            return title;
        }

        public String getUrl() {
            return url;
        }
    }

    @Singleton
    @GraphQLTypeResolver(BeforeSection.class)
    @Requires(property = "tck.scenario", value = SCENARIO)
    public static class BeforeSectionResolver {
        public String summary(BeforeSection section) {
            return "Summary of " + section.getTitle();
        }
    }

    @Singleton
    @GraphQLTypeResolver(AfterSection.class)
    @Requires(property = "tck.scenario", value = SCENARIO)
    public static class AfterSectionResolver {
        public String summary(AfterSection section) {
            return "Summary of " + section.getTitle();
        }
    }

    public interface BaseNode {
        String getId();
    }

    public interface InheritedMedia extends BaseNode {
        String getTitle();
    }

    @Introspected
    public static final class Video implements InheritedMedia {
        private final String id = "v1";
        private final String title = "Intro";
        private final int duration = 90;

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

    @Introspected
    public static final class Podcast implements InheritedMedia {
        private final String id = "p1";
        private final String title = "Talk";
        private final String host = "Ann";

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
    @GraphQLTypeResolver(BaseNode.class)
    @Requires(property = "tck.scenario", value = SCENARIO)
    public static class BaseNodeResolver {
        public String label(BaseNode node) {
            return "Node " + node.getId();
        }
    }

    @Singleton
    @GraphQLTypeResolver(BaseNode.class)
    @Requires(property = "tck.scenario", value = SCENARIO)
    public static class BaseNodeIdResolver {
        @GraphQLSchemaCoordinate("InterfaceResolverBaseNode.id")
        public String id(BaseNode node) {
            String typeName = node instanceof Podcast ? "InterfaceResolverPodcast" : "InterfaceResolverVideo";
            return Base64.getEncoder().encodeToString((typeName + ":" + node.getId()).getBytes(StandardCharsets.UTF_8));
        }
    }

    public interface CoordinateSection {
        String getTitle();
    }

    @Introspected
    public static final class CoordinateText implements CoordinateSection {
        private final String title = "Notes";
        private final String text = "Some text";

        @Override
        public String getTitle() {
            return title;
        }

        public String getText() {
            return text;
        }
    }

    @Introspected
    public static final class CoordinateMedia implements CoordinateSection {
        private final String title = "Cover";

        @Override
        public String getTitle() {
            return title;
        }
    }

    @Introspected
    public static final class BookPage {
        private final String id;

        public BookPage(String id) {
            this.id = id;
        }

        public String getId() {
            return id;
        }
    }

    @Singleton
    @GraphQLTypeResolver(BookPage.class)
    @Requires(property = "tck.scenario", value = SCENARIO)
    public static class BookPageResolver {
        public List<BeforeSection> sections(BookPage book) {
            if ("unknown".equals(book.getId())) {
                return List.of(new BeforeText(), new UnknownSection());
            }
            return List.of(new BeforeText(), new BeforeMedia());
        }
    }

    @Singleton
    @GraphQLTypeResolver(CoordinateSection.class)
    @Requires(property = "tck.scenario", value = SCENARIO)
    public static class CoordinateSectionResolver {
        @GraphQLSchemaCoordinate("InterfaceResolverCoordinateSection.summary")
        public String summary(CoordinateSection section) {
            return "Coordinate summary of " + section.getTitle();
        }
    }

    public interface Block {
        String getId();

        BlockKind getKind();
    }

    @Introspected
    public enum BlockKind {
        BOOKS, BANNER
    }

    @Introspected
    public static final class Book {
        private final String id = "1";
        private final String title = "One";

        public String getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }
    }

    @Introspected
    public static final class BookListBlock implements Block {
        private final String id = "bestsellers";
        private final BlockKind kind = BlockKind.BOOKS;
        private final String title = "Bestsellers";
        private final List<Book> books = List.of(new Book());

        @Override
        public String getId() {
            return id;
        }

        @Override
        public BlockKind getKind() {
            return kind;
        }

        public String getTitle() {
            return title;
        }

        public List<Book> getBooks() {
            return books;
        }
    }

    @Introspected
    public static final class BannerBlock implements Block {
        private final String id = "banner";
        private final BlockKind kind = BlockKind.BANNER;
        private final String imageUrl = "https://example.com/b.png";

        @Override
        public String getId() {
            return id;
        }

        @Override
        public BlockKind getKind() {
            return kind;
        }

        public String getImageUrl() {
            return imageUrl;
        }
    }

    @Introspected
    public static final class Shelf {
        private final boolean hasNext = false;
        private final List<DataFetcherResult<Block>> blocks = List.of(
                DataFetcherResult.<Block>newResult()
                        .data(new BookListBlock())
                        .localContext("from-bestsellers")
                        .build(),
                DataFetcherResult.<Block>newResult()
                        .data(new BannerBlock())
                        .build());

        public boolean isHasNext() {
            return hasNext;
        }

        public List<DataFetcherResult<Block>> getBlocks() {
            return blocks;
        }
    }

    @Singleton
    @GraphQLTypeResolver(BookListBlock.class)
    @Requires(property = "tck.scenario", value = SCENARIO)
    public static class BookListBlockResolver {
        public String subtitle(BookListBlock block, DataFetchingEnvironment environment) {
            return "localContext=" + environment.getLocalContext();
        }
    }

    @Introspected
    public static final class UnknownSection implements BeforeSection {
        @Override
        public String getId() {
            return "unknown";
        }

        @Override
        public String getTitle() {
            return "Unknown";
        }
    }

    @Singleton
    @Requires(property = "tck.scenario", value = SCENARIO)
    public static class Mappings implements TckTypeMappings {
        @Override
        public void register(SchemaMappingDictionary dictionary) {
            dictionary
                    .registerType("InterfaceResolverBefore", BeforeSection.class)
                    .registerType("InterfaceResolverAfter", AfterSection.class)
                    .registerType("InterfaceResolverBaseNode", BaseNode.class)
                    .registerType("InterfaceResolverMedia", InheritedMedia.class)
                    .registerType("InterfaceResolverCoordinateSection", CoordinateSection.class)
                    .registerType("InterfaceResolverBookPage", BookPage.class)
                    .registerType("InterfaceResolverBlock", Block.class)
                    .registerType("InterfaceResolverShelf", Shelf.class)
                    .registerType("InterfaceResolverBook", Book.class)
                    .registerType("InterfaceResolverBeforeText", BeforeText.class)
                    .registerType("InterfaceResolverBeforeMedia", BeforeMedia.class)
                    .registerType("InterfaceResolverAfterText", AfterText.class)
                    .registerType("InterfaceResolverAfterMedia", AfterMedia.class)
                    .registerType("InterfaceResolverVideo", Video.class)
                    .registerType("InterfaceResolverPodcast", Podcast.class)
                    .registerType("InterfaceResolverCoordinateText", CoordinateText.class)
                    .registerType("InterfaceResolverCoordinateMedia", CoordinateMedia.class)
                    .registerType("InterfaceResolverBookListBlock", BookListBlock.class)
                    .registerType("InterfaceResolverBannerBlock", BannerBlock.class);
        }
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = SCENARIO)
    public static class Queries {
        public List<BeforeSection> interfaceResolverSectionsBefore() {
            return List.of(new BeforeText(), new BeforeMedia());
        }

        public BeforeText interfaceResolverTextBefore() {
            return new BeforeText();
        }

        public AfterText interfaceResolverTextAfter() {
            return new AfterText();
        }

        public List<AfterSection> interfaceResolverSectionsAfter() {
            return List.of(new AfterText(), new AfterMedia());
        }

        public List<InheritedMedia> interfaceResolverMedia() {
            return List.of(new Video(), new Podcast());
        }

        public BaseNode interfaceResolverNode(String id) {
            return "p1".equals(id) ? new Podcast() : new Video();
        }

        public List<CoordinateSection> interfaceResolverCoordinateSections() {
            return List.of(new CoordinateText(), new CoordinateMedia());
        }

        public BookPage interfaceResolverBook(String id) {
            return new BookPage(id);
        }

        public Shelf interfaceResolverShelf() {
            return new Shelf();
        }

    }

}

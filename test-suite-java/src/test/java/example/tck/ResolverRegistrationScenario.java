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

import io.micronaut.aop.Around;
import io.micronaut.aop.InterceptorBean;
import io.micronaut.aop.Introduction;
import io.micronaut.aop.MethodInterceptor;
import io.micronaut.aop.MethodInvocationContext;
import io.micronaut.context.annotation.Requires;
import io.micronaut.context.annotation.Replaces;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate;
import io.micronaut.graphql.tools.annotation.GraphQLType;
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import io.micronaut.graphql.tools.resolver.MutationResolver;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import io.micronaut.graphql.tools.resolver.TypeResolver;
import jakarta.inject.Singleton;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.concurrent.atomic.AtomicInteger;

/** The fixtures of the TCK scenario {@code resolver-registration}. */
public final class ResolverRegistrationScenario {

    private ResolverRegistrationScenario() {
    }

    @GraphQLType(name = "ResolverContractNovel")
    public static final class ContractNovel {
        private final String title;
        private final ContractWriter author;

        public ContractNovel(String title, ContractWriter author) {
            this.title = title;
            this.author = author;
        }

        public String getTitle() {
            return title;
        }

        public ContractWriter getAuthor() {
            return author;
        }
    }

    @GraphQLType(name = "ResolverContractWriter")
    public static final class ContractWriter {
        private final String name;

        public ContractWriter(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    @GraphQLType(name = "ResolverInheritedBook")
    public static final class InheritedBook {
        private final String title;

        public InheritedBook(String title) {
            this.title = title;
        }

        public String getTitle() {
            return title;
        }
    }

    @GraphQLType(name = "ResolverReplacementBook")
    public static final class ReplacementBook {
        private final String title;

        public ReplacementBook(String title) {
            this.title = title;
        }

        public String getTitle() {
            return title;
        }
    }

    @GraphQLType(name = "ResolverMarkerBook")
    public static final class MarkerBook {
        private final String title;

        public MarkerBook(String title) {
            this.title = title;
        }

        public String getTitle() {
            return title;
        }
    }

    @GraphQLType(name = "ResolverCoordinateBook")
    public static final class CoordinateBook {
        private final String title;

        public CoordinateBook(String title) {
            this.title = title;
        }

        public String getTitle() {
            return title;
        }
    }

    @GraphQLRootResolver
    public interface ContractQuery {
        @GraphQLSchemaCoordinate("Query.contractNovel")
        ContractNovel contractNovel();

        @GraphQLSchemaCoordinate("Query.inheritedBook")
        InheritedBook inheritedBook();

        @GraphQLSchemaCoordinate("Query.replacedBook")
        ReplacementBook replacedBook();

        @GraphQLSchemaCoordinate("Query.coordinateBook")
        CoordinateBook coordinateBook();

        @GraphQLSchemaCoordinate("Query.coordinateNovel")
        CoordinateBook coordinateNovel();
    }

    @GraphQLRootResolver
    public abstract static class AbstractGreetingContract {
        public abstract String abstractGreeting();
    }

    @Singleton
    @Requires(property = "tck.scenario", value = "resolver-registration")
    public static final class AbstractGreetingResolver extends AbstractGreetingContract {
        @Override
        public String abstractGreeting() {
            return "hello";
        }
    }

    @Singleton
    @Requires(property = "tck.scenario", value = "resolver-registration")
    public static class ContractQueries implements ContractQuery {
        private final ResolverCallCounts callCounts;

        public ContractQueries(ResolverCallCounts callCounts) {
            this.callCounts = callCounts;
        }

        @Override
        @Counted
        public ContractNovel contractNovel() {
            return new ContractNovel("T-" + callCounts.rootCalls.get(), new ContractWriter("N"));
        }

        public InheritedBook inheritedBook() {
            return new InheritedBook("inherited");
        }

        public ReplacementBook replacedBook() {
            return new ReplacementBook("replaced");
        }

        public CoordinateBook coordinateBook() {
            return new CoordinateBook("Dune");
        }

        public CoordinateBook coordinateNovel() {
            return new CoordinateBook("Emma");
        }
    }

    @GraphQLTypeResolver(ContractNovel.class)
    public interface NovelContract {
        @GraphQLSchemaCoordinate("ResolverContractNovel.bookExtra")
        String bookExtra(ContractNovel novel);
    }

    @GraphQLTypeResolver(ContractWriter.class)
    public interface WriterContract {
        @GraphQLSchemaCoordinate("ResolverContractWriter.authorExtra")
        String authorExtra(ContractWriter writer);
    }

    @Singleton
    @Requires(property = "tck.scenario", value = "resolver-registration")
    public static class ContractResolvers implements NovelContract, WriterContract {
        private final ResolverCallCounts callCounts;

        public ContractResolvers(ResolverCallCounts callCounts) {
            this.callCounts = callCounts;
        }

        @Override
        @Counted
        public String bookExtra(ContractNovel novel) {
            return "b-" + novel.getTitle() + "-" + callCounts.typeCalls.get();
        }

        @Override
        public String authorExtra(ContractWriter writer) {
            return "a-" + writer.getName();
        }

        public String format(String text) {
            return text;
        }
    }

    @GraphQLRootResolver
    public static class ConcreteGreetingBase {
        public String overriddenGreeting() {
            return "from parent";
        }
    }

    @Singleton
    @Requires(property = "tck.scenario", value = "resolver-registration")
    public static final class OverridingGreetingResolver extends ConcreteGreetingBase {
        @Override
        public String overriddenGreeting() {
            return "hello from the bean";
        }
    }

    @GraphQLRootResolver
    public static class InheritedGreetingBase {
    }

    @Singleton
    @Requires(property = "tck.scenario", value = "resolver-registration")
    public static final class InheritedGreetingResolver extends InheritedGreetingBase {
        public String inheritedGreeting() {
            return "hello from the bean";
        }
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "resolver-registration")
    public static class OriginalGreetingResolver {
        public String replacedGreeting() {
            return getClass().getSimpleName();
        }
    }

    @Singleton
    @Replaces(OriginalGreetingResolver.class)
    @Requires(property = "tck.scenario", value = "resolver-registration")
    public static final class ReplacementGreetingResolver extends OriginalGreetingResolver {
    }

    @GraphQLTypeResolver(InheritedBook.class)
    public static class InheritedBookResolverBase {
    }

    @Singleton
    @Requires(property = "tck.scenario", value = "resolver-registration")
    public static final class InheritedBookResolver extends InheritedBookResolverBase {
        public String inheritedLabel(InheritedBook book) {
            return "label " + book.getTitle();
        }
    }

    @Singleton
    @GraphQLTypeResolver(ReplacementBook.class)
    @Requires(property = "tck.scenario", value = "resolver-registration")
    public static class OriginalBookResolver {
        public String summary(ReplacementBook book) {
            return "original summary";
        }
    }

    @Singleton
    @Replaces(OriginalBookResolver.class)
    @Requires(property = "tck.scenario", value = "resolver-registration")
    public static final class ReplacementBookResolver extends OriginalBookResolver {
        @Override
        public String summary(ReplacementBook book) {
            return "replacement summary";
        }
    }

    public interface MarkerQueryContract extends QueryResolver {
        MarkerBook markerBook();

        String stock();
    }

    @Singleton
    @Requires(property = "tck.scenario", value = "resolver-registration")
    public static final class MarkerQueries implements MarkerQueryContract {
        public MarkerBook markerBook() {
            return new MarkerBook("marker");
        }

        public String stock() {
            return "queried";
        }

        public String helper() {
            return "not a field";
        }
    }

    @Singleton
    @Requires(property = "tck.scenario", value = "resolver-registration")
    public static final class MarkerMutations implements MutationResolver {
        public String stock() {
            return "mutated";
        }
    }

    public interface MarkerBookContract extends TypeResolver<MarkerBook> {
        String summary(MarkerBook book);
    }

    @Singleton
    @Requires(property = "tck.scenario", value = "resolver-registration")
    public static final class MarkerBookResolver implements MarkerBookContract {
        public String summary(MarkerBook book) {
            return "marker summary";
        }

        public String helper(MarkerBook book) {
            return "not a field";
        }
    }

    @Singleton
    @GraphQLTypeResolver(CoordinateBook.class)
    @Requires(property = "tck.scenario", value = "resolver-registration")
    public static final class CoordinateBookResolver {
        @GraphQLSchemaCoordinate("ResolverCoordinateBook.summary")
        public String summary(CoordinateBook book) {
            return "Book " + book.getTitle();
        }
    }

    @Singleton
    @GraphQLTypeResolver(CoordinateBook.class)
    @Requires(property = "tck.scenario", value = "resolver-registration")
    public static final class CoordinateNovelResolver {
        @GraphQLSchemaCoordinate("ResolverCoordinateNovel.summary")
        public String summary(CoordinateBook book) {
            return "Novel " + book.getTitle();
        }
    }

    @Introduction
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface Answering {
    }

    @Around
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface Counted {
    }

    @Singleton
    @Requires(property = "tck.scenario", value = "resolver-registration")
    public static final class ResolverCallCounts {
        final AtomicInteger rootCalls = new AtomicInteger();
        final AtomicInteger typeCalls = new AtomicInteger();
    }

    @GraphQLType(name = "ResolverCallCountsSnapshot")
    public record ResolverCallCountsSnapshot(int rootCalls, int typeCalls) {
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "resolver-registration")
    public static final class ResolverCallCountsQueries {
        private final ResolverCallCounts callCounts;

        public ResolverCallCountsQueries(ResolverCallCounts callCounts) {
            this.callCounts = callCounts;
        }

        public ResolverCallCountsSnapshot resolverCallCounts() {
            return new ResolverCallCountsSnapshot(callCounts.rootCalls.get(), callCounts.typeCalls.get());
        }
    }

    @InterceptorBean(Counted.class)
    @Requires(property = "tck.scenario", value = "resolver-registration")
    public static final class CountedInterceptor implements MethodInterceptor<Object, Object> {
        private final ResolverCallCounts callCounts;

        public CountedInterceptor(ResolverCallCounts callCounts) {
            this.callCounts = callCounts;
        }

        @Override
        public Object intercept(MethodInvocationContext<Object, Object> context) {
            if (context.getMethodName().equals("contractNovel")) {
                callCounts.rootCalls.incrementAndGet();
            } else if (context.getMethodName().equals("bookExtra")) {
                callCounts.typeCalls.incrementAndGet();
            }
            return context.proceed();
        }
    }

    @InterceptorBean(Answering.class)
    @Requires(property = "tck.scenario", value = "resolver-registration")
    public static final class AnsweringInterceptor implements MethodInterceptor<Object, Object> {
        @Override
        public Object intercept(MethodInvocationContext<Object, Object> context) {
            return "introduced " + context.getMethodName();
        }
    }

    @Singleton
    @Answering
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "resolver-registration")
    public interface IntroductionResolver {
        String hello();

        String goodbye();
    }
}

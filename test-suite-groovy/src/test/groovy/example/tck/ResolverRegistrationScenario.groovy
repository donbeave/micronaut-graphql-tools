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

import io.micronaut.aop.InterceptorBean
import io.micronaut.aop.Around
import io.micronaut.aop.Introduction
import io.micronaut.aop.MethodInterceptor
import io.micronaut.aop.MethodInvocationContext
import io.micronaut.context.annotation.Requires
import io.micronaut.context.annotation.Replaces
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate
import io.micronaut.graphql.tools.annotation.GraphQLType
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import io.micronaut.graphql.tools.resolver.MutationResolver
import io.micronaut.graphql.tools.resolver.QueryResolver
import io.micronaut.graphql.tools.resolver.TypeResolver
import jakarta.inject.Singleton

import java.lang.annotation.ElementType
import java.lang.annotation.Retention
import java.lang.annotation.RetentionPolicy
import java.lang.annotation.Target
import java.util.concurrent.atomic.AtomicInteger

/** The fixtures of the TCK scenario `resolver-registration`. */
@GraphQLType(name = 'ResolverContractNovel')
class ContractNovel {
    final String title
    final ContractWriter author

    ContractNovel(String title, ContractWriter author) {
        this.title = title
        this.author = author
    }
}

@GraphQLType(name = 'ResolverContractWriter')
class ContractWriter {
    final String name

    ContractWriter(String name) {
        this.name = name
    }
}

@GraphQLType(name = 'ResolverInheritedBook')
class InheritedBook {
    final String title

    InheritedBook(String title) {
        this.title = title
    }
}

@GraphQLType(name = 'ResolverReplacementBook')
class ReplacementBook {
    final String title

    ReplacementBook(String title) {
        this.title = title
    }
}

@GraphQLType(name = 'ResolverMarkerBook')
class MarkerBook {
    final String title

    MarkerBook(String title) {
        this.title = title
    }
}

@GraphQLType(name = 'ResolverCoordinateBook')
class CoordinateBook {
    final String title

    CoordinateBook(String title) {
        this.title = title
    }
}

@GraphQLRootResolver
interface ContractQuery {
    @GraphQLSchemaCoordinate('Query.contractNovel')
    ContractNovel contractNovel()

    @GraphQLSchemaCoordinate('Query.inheritedBook')
    InheritedBook inheritedBook()

    @GraphQLSchemaCoordinate('Query.replacedBook')
    ReplacementBook replacedBook()

    @GraphQLSchemaCoordinate('Query.coordinateBook')
    CoordinateBook coordinateBook()

    @GraphQLSchemaCoordinate('Query.coordinateNovel')
    CoordinateBook coordinateNovel()
}

@GraphQLRootResolver
abstract class AbstractGreetingContract {
    abstract String abstractGreeting()
}

@Singleton
@Requires(property = 'tck.scenario', value = 'resolver-registration')
class AbstractGreetingResolver extends AbstractGreetingContract {
    @Override
    String abstractGreeting() {
        'hello'
    }
}

@Singleton
@Requires(property = 'tck.scenario', value = 'resolver-registration')
class ResolverCallCounts {
    final AtomicInteger rootCalls = new AtomicInteger()
    final AtomicInteger typeCalls = new AtomicInteger()
}

@GraphQLType(name = 'ResolverCallCountsSnapshot')
class ResolverCallCountsSnapshot {
    final int rootCalls
    final int typeCalls

    ResolverCallCountsSnapshot(int rootCalls, int typeCalls) {
        this.rootCalls = rootCalls
        this.typeCalls = typeCalls
    }
}

@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'resolver-registration')
class ResolverCallCountsQueries {
    private final ResolverCallCounts callCounts

    ResolverCallCountsQueries(ResolverCallCounts callCounts) {
        this.callCounts = callCounts
    }

    ResolverCallCountsSnapshot resolverCallCounts() {
        new ResolverCallCountsSnapshot(callCounts.rootCalls.get(), callCounts.typeCalls.get())
    }
}

@Singleton
@Requires(property = 'tck.scenario', value = 'resolver-registration')
class ContractQueries implements ContractQuery {
    private final ResolverCallCounts callCounts

    ContractQueries(ResolverCallCounts callCounts) {
        this.callCounts = callCounts
    }

    @Override
    @Counted
    ContractNovel contractNovel() {
        new ContractNovel("T-${callCounts.rootCalls.get()}", new ContractWriter('N'))
    }

    @Override
    InheritedBook inheritedBook() {
        new InheritedBook('inherited')
    }

    @Override
    ReplacementBook replacedBook() {
        new ReplacementBook('replaced')
    }

    @Override
    CoordinateBook coordinateBook() {
        new CoordinateBook('Dune')
    }

    @Override
    CoordinateBook coordinateNovel() {
        new CoordinateBook('Emma')
    }

}

@GraphQLTypeResolver(ContractNovel)
interface NovelContract {
    @GraphQLSchemaCoordinate('ResolverContractNovel.bookExtra')
    String bookExtra(ContractNovel novel)
}

@GraphQLTypeResolver(ContractWriter)
interface WriterContract {
    @GraphQLSchemaCoordinate('ResolverContractWriter.authorExtra')
    String authorExtra(ContractWriter writer)
}

@Singleton
@Requires(property = 'tck.scenario', value = 'resolver-registration')
class ContractResolvers implements NovelContract, WriterContract {
    private final ResolverCallCounts callCounts

    ContractResolvers(ResolverCallCounts callCounts) {
        this.callCounts = callCounts
    }

    @Override
    @Counted
    String bookExtra(ContractNovel novel) {
        "b-${novel.title}-${callCounts.typeCalls.get()}"
    }

    @Override
    String authorExtra(ContractWriter writer) {
        "a-${writer.name}"
    }

    String format(String text) {
        text
    }
}

@GraphQLRootResolver
class ConcreteGreetingBase {
    String overriddenGreeting() {
        'from parent'
    }
}

@Singleton
@Requires(property = 'tck.scenario', value = 'resolver-registration')
class OverridingGreetingResolver extends ConcreteGreetingBase {
    @Override
    String overriddenGreeting() {
        'hello from the bean'
    }
}

@GraphQLRootResolver
class InheritedGreetingBase {
}

@Singleton
@Requires(property = 'tck.scenario', value = 'resolver-registration')
class InheritedGreetingResolver extends InheritedGreetingBase {
    String inheritedGreeting() {
        'hello from the bean'
    }
}

@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'resolver-registration')
class OriginalGreetingResolver {
    String replacedGreeting() {
        this.class.simpleName
    }
}

@Singleton
@Replaces(OriginalGreetingResolver)
@Requires(property = 'tck.scenario', value = 'resolver-registration')
class ReplacementGreetingResolver extends OriginalGreetingResolver {
}

@GraphQLTypeResolver(InheritedBook)
class InheritedBookResolverBase {
}

@Singleton
@Requires(property = 'tck.scenario', value = 'resolver-registration')
class InheritedBookResolver extends InheritedBookResolverBase {
    String inheritedLabel(InheritedBook book) {
        "label ${book.title}"
    }
}

@Singleton
@GraphQLTypeResolver(ReplacementBook)
@Requires(property = 'tck.scenario', value = 'resolver-registration')
class OriginalBookResolver {
    String summary(ReplacementBook book) {
        'original summary'
    }
}

@Singleton
@Replaces(OriginalBookResolver)
@Requires(property = 'tck.scenario', value = 'resolver-registration')
class ReplacementBookResolver extends OriginalBookResolver {
    @Override
    String summary(ReplacementBook book) {
        'replacement summary'
    }
}

interface MarkerQueryContract extends QueryResolver {
    MarkerBook markerBook()
    String stock()
}

@Singleton
@Requires(property = 'tck.scenario', value = 'resolver-registration')
class MarkerQueries implements MarkerQueryContract {
    MarkerBook markerBook() {
        new MarkerBook('marker')
    }

    String stock() {
        'queried'
    }

    String helper() {
        'not a field'
    }
}

@Singleton
@Requires(property = 'tck.scenario', value = 'resolver-registration')
class MarkerMutations implements MutationResolver {
    String stock() {
        'mutated'
    }
}

interface MarkerBookContract extends TypeResolver<MarkerBook> {
    String summary(MarkerBook book)
}

@Singleton
@Requires(property = 'tck.scenario', value = 'resolver-registration')
class MarkerBookResolver implements MarkerBookContract {
    @Override
    String summary(MarkerBook book) {
        'marker summary'
    }

    String helper(MarkerBook book) {
        'not a field'
    }
}

@Singleton
@GraphQLTypeResolver(CoordinateBook)
@Requires(property = 'tck.scenario', value = 'resolver-registration')
class CoordinateBookResolver {
    @GraphQLSchemaCoordinate('ResolverCoordinateBook.summary')
    String summary(CoordinateBook book) {
        "Book ${book.title}"
    }
}

@Singleton
@GraphQLTypeResolver(CoordinateBook)
@Requires(property = 'tck.scenario', value = 'resolver-registration')
class CoordinateNovelResolver {
    @GraphQLSchemaCoordinate('ResolverCoordinateNovel.summary')
    String summary(CoordinateBook book) {
        "Novel ${book.title}"
    }
}

@Introduction
@Retention(RetentionPolicy.RUNTIME)
@Target([ElementType.TYPE])
@interface Answering {
}

@Around
@Retention(RetentionPolicy.RUNTIME)
@Target([ElementType.METHOD])
@interface Counted {
}

@InterceptorBean(Counted)
@Requires(property = 'tck.scenario', value = 'resolver-registration')
class CountedInterceptor implements MethodInterceptor<Object, Object> {
    private final ResolverCallCounts callCounts

    CountedInterceptor(ResolverCallCounts callCounts) {
        this.callCounts = callCounts
    }

    @Override
    Object intercept(MethodInvocationContext<Object, Object> context) {
        if (context.methodName == 'contractNovel') {
            callCounts.rootCalls.incrementAndGet()
        } else if (context.methodName == 'bookExtra') {
            callCounts.typeCalls.incrementAndGet()
        }
        context.proceed()
    }
}

@InterceptorBean(Answering)
@Requires(property = 'tck.scenario', value = 'resolver-registration')
class AnsweringInterceptor implements MethodInterceptor<Object, Object> {
    @Override
    Object intercept(MethodInvocationContext<Object, Object> context) {
        'introduced ' + context.methodName
    }
}

@Singleton
@Answering
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'resolver-registration')
interface IntroductionResolver {
    String hello()
    String goodbye()
}

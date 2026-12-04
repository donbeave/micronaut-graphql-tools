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

import io.micronaut.aop.Around
import io.micronaut.aop.InterceptorBean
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
import java.util.concurrent.atomic.AtomicInteger

/** The fixtures of the TCK scenario `resolver-registration`. */
@GraphQLType(name = "ResolverContractNovel")
data class ContractNovel(val title: String, val author: ContractWriter)

@GraphQLType(name = "ResolverContractWriter")
data class ContractWriter(val name: String)

@GraphQLType(name = "ResolverInheritedBook")
data class InheritedBook(val title: String)

@GraphQLType(name = "ResolverReplacementBook")
data class ReplacementBook(val title: String)

@GraphQLType(name = "ResolverMarkerBook")
data class MarkerBook(val title: String)

@GraphQLType(name = "ResolverCoordinateBook")
data class CoordinateBook(val title: String)

@GraphQLRootResolver
interface ContractQuery {
    @GraphQLSchemaCoordinate("Query.contractNovel")
    fun contractNovel(): ContractNovel

    @GraphQLSchemaCoordinate("Query.inheritedBook")
    fun inheritedBook(): InheritedBook

    @GraphQLSchemaCoordinate("Query.replacedBook")
    fun replacedBook(): ReplacementBook

    @GraphQLSchemaCoordinate("Query.coordinateBook")
    fun coordinateBook(): CoordinateBook

    @GraphQLSchemaCoordinate("Query.coordinateNovel")
    fun coordinateNovel(): CoordinateBook
}

@GraphQLRootResolver
abstract class AbstractGreetingContract {
    abstract fun abstractGreeting(): String
}

@Singleton
@Requires(property = "tck.scenario", value = "resolver-registration")
class AbstractGreetingResolver : AbstractGreetingContract() {
    override fun abstractGreeting(): String = "hello"
}

@Singleton
@Requires(property = "tck.scenario", value = "resolver-registration")
class ResolverCallCounts {
    val rootCalls = AtomicInteger()
    val typeCalls = AtomicInteger()
}

@GraphQLType(name = "ResolverCallCountsSnapshot")
data class ResolverCallCountsSnapshot(val rootCalls: Int, val typeCalls: Int)

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "resolver-registration")
class ResolverCallCountsQueries(private val callCounts: ResolverCallCounts) {
    fun resolverCallCounts(): ResolverCallCountsSnapshot =
        ResolverCallCountsSnapshot(callCounts.rootCalls.get(), callCounts.typeCalls.get())
}

@Singleton
@Requires(property = "tck.scenario", value = "resolver-registration")
open class ContractQueries(private val callCounts: ResolverCallCounts) : ContractQuery {
    @Counted
    override fun contractNovel(): ContractNovel =
        ContractNovel("T-${callCounts.rootCalls.get()}", ContractWriter("N"))

    override fun inheritedBook(): InheritedBook = InheritedBook("inherited")

    override fun replacedBook(): ReplacementBook = ReplacementBook("replaced")

    override fun coordinateBook(): CoordinateBook = CoordinateBook("Dune")

    override fun coordinateNovel(): CoordinateBook = CoordinateBook("Emma")

}

@GraphQLTypeResolver(ContractNovel::class)
interface NovelContract {
    @GraphQLSchemaCoordinate("ResolverContractNovel.bookExtra")
    fun bookExtra(novel: ContractNovel): String
}

@GraphQLTypeResolver(ContractWriter::class)
interface WriterContract {
    @GraphQLSchemaCoordinate("ResolverContractWriter.authorExtra")
    fun authorExtra(writer: ContractWriter): String
}

@Singleton
@Requires(property = "tck.scenario", value = "resolver-registration")
open class ContractResolvers(private val callCounts: ResolverCallCounts) : NovelContract, WriterContract {
    @Counted
    override fun bookExtra(novel: ContractNovel): String =
        "b-${novel.title}-${callCounts.typeCalls.get()}"

    override fun authorExtra(writer: ContractWriter): String = "a-${writer.name}"

    fun format(text: String): String = text
}

@GraphQLRootResolver
open class ConcreteGreetingBase {
    open fun overriddenGreeting(): String = "from parent"
}

@Singleton
@Requires(property = "tck.scenario", value = "resolver-registration")
class OverridingGreetingResolver : ConcreteGreetingBase() {
    override fun overriddenGreeting(): String = "hello from the bean"
}

@GraphQLRootResolver
open class InheritedGreetingBase

@Singleton
@Requires(property = "tck.scenario", value = "resolver-registration")
class InheritedGreetingResolver : InheritedGreetingBase() {
    fun inheritedGreeting(): String = "hello from the bean"
}

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "resolver-registration")
open class OriginalGreetingResolver {
    open fun replacedGreeting(): String = javaClass.simpleName
}

@Singleton
@Replaces(OriginalGreetingResolver::class)
@Requires(property = "tck.scenario", value = "resolver-registration")
class ReplacementGreetingResolver : OriginalGreetingResolver() {
}

@GraphQLTypeResolver(InheritedBook::class)
open class InheritedBookResolverBase

@Singleton
@Requires(property = "tck.scenario", value = "resolver-registration")
class InheritedBookResolver : InheritedBookResolverBase() {
    fun inheritedLabel(book: InheritedBook): String = "label ${book.title}"
}

@Singleton
@GraphQLTypeResolver(ReplacementBook::class)
@Requires(property = "tck.scenario", value = "resolver-registration")
open class OriginalBookResolver {
    open fun summary(book: ReplacementBook): String = "original summary"
}

@Singleton
@Replaces(OriginalBookResolver::class)
@Requires(property = "tck.scenario", value = "resolver-registration")
class ReplacementBookResolver : OriginalBookResolver() {
    override fun summary(book: ReplacementBook): String = "replacement summary"
}

interface MarkerQueryContract : QueryResolver {
    fun markerBook(): MarkerBook
    fun stock(): String
}

@Singleton
@Requires(property = "tck.scenario", value = "resolver-registration")
class MarkerQueries : MarkerQueryContract {
    override fun markerBook(): MarkerBook = MarkerBook("marker")

    override fun stock(): String = "queried"

    fun helper(): String = "not a field"
}

@Singleton
@Requires(property = "tck.scenario", value = "resolver-registration")
class MarkerMutations : MutationResolver {
    fun stock(): String = "mutated"
}

interface MarkerBookContract : TypeResolver<MarkerBook> {
    fun summary(book: MarkerBook): String
}

@Singleton
@Requires(property = "tck.scenario", value = "resolver-registration")
class MarkerBookResolver : MarkerBookContract {
    override fun summary(book: MarkerBook): String = "marker summary"

    fun helper(book: MarkerBook): String = "not a field"
}

@Singleton
@GraphQLTypeResolver(CoordinateBook::class)
@Requires(property = "tck.scenario", value = "resolver-registration")
class CoordinateBookResolver {
    @GraphQLSchemaCoordinate("ResolverCoordinateBook.summary")
    fun summary(book: CoordinateBook): String = "Book ${book.title}"
}

@Singleton
@GraphQLTypeResolver(CoordinateBook::class)
@Requires(property = "tck.scenario", value = "resolver-registration")
class CoordinateNovelResolver {
    @GraphQLSchemaCoordinate("ResolverCoordinateNovel.summary")
    fun summary(book: CoordinateBook): String = "Novel ${book.title}"
}

@Introduction
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS)
annotation class Answering

@Around
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FUNCTION)
annotation class Counted

@InterceptorBean(Counted::class)
@Requires(property = "tck.scenario", value = "resolver-registration")
class CountedInterceptor(private val callCounts: ResolverCallCounts) : MethodInterceptor<Any, Any> {
    override fun intercept(context: MethodInvocationContext<Any, Any>): Any? {
        when (context.methodName) {
            "contractNovel" -> callCounts.rootCalls.incrementAndGet()
            "bookExtra" -> callCounts.typeCalls.incrementAndGet()
        }
        return context.proceed()
    }
}

@InterceptorBean(Answering::class)
@Requires(property = "tck.scenario", value = "resolver-registration")
class AnsweringInterceptor : MethodInterceptor<Any, Any> {
    override fun intercept(context: MethodInvocationContext<Any, Any>): Any =
        "introduced ${context.methodName}"
}

@Singleton
@Answering
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "resolver-registration")
interface IntroductionResolver {
    fun hello(): String
    fun goodbye(): String
}

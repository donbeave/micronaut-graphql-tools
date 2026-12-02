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

import graphql.schema.DataFetchingEnvironment
import graphql.schema.GraphQLNamedType
import io.micronaut.context.annotation.Requires
import io.micronaut.core.annotation.Introspected
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton

/** The fixtures of the TCK scenario `type-resolver`. */
interface ResolverSubject {
    fun getUsername(): String
}

@GraphQLType(ResolverSubject::class)
class ResolverSubjectBean(private val label: String) : ResolverSubject {
    override fun getUsername(): String = label
}

@GraphQLType
class ResolverClassSubject {
    val username: String = "riley"
}

@Introspected
class ResolverIntrospectedUser {
    val username: String = "test"
}

@GraphQLType
data class ResolverPaymentMethod(val number: String)

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "type-resolver")
class TypeResolverQueries {
    fun resolverSubject(): ResolverSubject = ResolverSubjectBean("taylor")

    fun resolverClassSubject(): ResolverClassSubject = ResolverClassSubject()

    fun resolverIntrospectedUser(): ResolverIntrospectedUser = ResolverIntrospectedUser()
}

@Singleton
@GraphQLTypeResolver(ResolverSubject::class)
@Requires(property = "tck.scenario", value = "type-resolver")
class SubjectResolver {
    fun avatar(subject: ResolverSubject): String = "${subject.getUsername()}.png"

    fun sourceAndField(subject: ResolverSubject, environment: DataFetchingEnvironment): String =
        "${subject.getUsername()}:${(environment.parentType as GraphQLNamedType).name}:${environment.fieldDefinition.name}"

    fun paymentMethodList(subject: ResolverSubject, environment: DataFetchingEnvironment): List<ResolverPaymentMethod> {
        check((environment.parentType as GraphQLNamedType).name == "ResolverSubject")
        return listOf(ResolverPaymentMethod("123"), ResolverPaymentMethod("456"))
    }
}

@Singleton
@GraphQLTypeResolver(ResolverClassSubject::class)
@Requires(property = "tck.scenario", value = "type-resolver")
class ClassSubjectResolver {
    fun avatar(subject: ResolverClassSubject): String = "${subject.username}.png"

    fun testString(subject: ResolverClassSubject): String = "test"

    fun testBoolean1(subject: ResolverClassSubject): Boolean = true

    fun testBoolean2(subject: ResolverClassSubject): Boolean? = false

    fun testInt1(subject: ResolverClassSubject): Int = Int.MAX_VALUE

    fun testInt2(subject: ResolverClassSubject): Int? = Int.MIN_VALUE

    fun testFloat1(subject: ResolverClassSubject): Float = Float.MAX_VALUE

    fun testFloat2(subject: ResolverClassSubject): Float? = Float.MIN_VALUE

    fun testID(subject: ResolverClassSubject): String = "id"
}

@Singleton
@GraphQLTypeResolver(ResolverIntrospectedUser::class)
@Requires(property = "tck.scenario", value = "type-resolver")
class IntrospectedUserResolver {
    fun fullName(user: ResolverIntrospectedUser): String = "${user.username.replaceFirstChar { it.uppercase() }} User"
}

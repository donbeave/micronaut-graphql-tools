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
import io.micronaut.context.annotation.Requires
import io.micronaut.core.annotation.Introspected
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton

interface ResolverSubject {
    String getUsername()
}

@GraphQLType(ResolverSubject)
class ResolverSubjectBean implements ResolverSubject {
    final String username

    ResolverSubjectBean(String username) {
        this.username = username
    }
}

@GraphQLType
class ResolverClassSubject {
    final String username = 'riley'
}

@Introspected
class ResolverIntrospectedUser {
    String getUsername() {
        'test'
    }
}

@GraphQLType
class ResolverPaymentMethod {
    final String number

    ResolverPaymentMethod(String number) {
        this.number = number
    }
}

@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'type-resolver')
class TypeResolverQueries {
    ResolverSubject resolverSubject() {
        new ResolverSubjectBean('taylor')
    }

    ResolverClassSubject resolverClassSubject() {
        new ResolverClassSubject()
    }

    ResolverIntrospectedUser resolverIntrospectedUser() {
        new ResolverIntrospectedUser()
    }
}

@Singleton
@GraphQLTypeResolver(ResolverSubject)
@Requires(property = 'tck.scenario', value = 'type-resolver')
class SubjectResolver {
    String avatar(ResolverSubject subject) {
        "${subject.username}.png"
    }

    String sourceAndField(ResolverSubject subject, DataFetchingEnvironment environment) {
        "${subject.username}:${environment.parentType.name}:${environment.fieldDefinition.name}"
    }

    List<ResolverPaymentMethod> paymentMethodList(ResolverSubject subject, DataFetchingEnvironment environment) {
        assert environment.parentType.name == 'ResolverSubject'
        [new ResolverPaymentMethod('123'), new ResolverPaymentMethod('456')]
    }
}

@Singleton
@GraphQLTypeResolver(ResolverClassSubject)
@Requires(property = 'tck.scenario', value = 'type-resolver')
class ClassSubjectResolver {
    String avatar(ResolverClassSubject subject) {
        "${subject.username}.png"
    }

    String testString(ResolverClassSubject subject) {
        'test'
    }

    boolean testBoolean1(ResolverClassSubject subject) {
        true
    }

    Boolean testBoolean2(ResolverClassSubject subject) {
        false
    }

    int testInt1(ResolverClassSubject subject) {
        Integer.MAX_VALUE
    }

    Integer testInt2(ResolverClassSubject subject) {
        Integer.MIN_VALUE
    }

    float testFloat1(ResolverClassSubject subject) {
        Float.MAX_VALUE
    }

    Float testFloat2(ResolverClassSubject subject) {
        Float.MIN_VALUE
    }

    String testID(ResolverClassSubject subject) {
        'id'
    }
}

@Singleton
@GraphQLTypeResolver(ResolverIntrospectedUser)
@Requires(property = 'tck.scenario', value = 'type-resolver')
class IntrospectedUserResolver {
    String fullName(ResolverIntrospectedUser user) {
        "${user.username.capitalize()} User"
    }
}

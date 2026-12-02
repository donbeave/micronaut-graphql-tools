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

import graphql.schema.DataFetchingEnvironment;
import graphql.schema.GraphQLNamedType;
import io.micronaut.context.annotation.Requires;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLType;
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import jakarta.inject.Singleton;

/** The fixtures of the TCK scenario {@code type-resolver}. */
public final class TypeResolverScenario {

    private TypeResolverScenario() {
    }

    public interface ResolverSubject {
        String getUsername();
    }

    @GraphQLType(ResolverSubject.class)
    public static final class ResolverSubjectBean implements ResolverSubject {
        private final String username;

        public ResolverSubjectBean(String username) {
            this.username = username;
        }

        @Override
        public String getUsername() {
            return username;
        }
    }

    @GraphQLType
    public static final class ResolverClassSubject {
        private final String username = "riley";

        public String getUsername() {
            return username;
        }
    }

    @Introspected
    public static final class ResolverIntrospectedUser {
        public String getUsername() {
            return "test";
        }
    }

    @GraphQLType
    public static final class ResolverPaymentMethod {
        private final String number;

        public ResolverPaymentMethod(String number) {
            this.number = number;
        }

        public String getNumber() {
            return number;
        }
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "type-resolver")
    public static final class Queries {
        public ResolverSubject resolverSubject() {
            return new ResolverSubjectBean("taylor");
        }

        public ResolverClassSubject resolverClassSubject() {
            return new ResolverClassSubject();
        }

        public ResolverIntrospectedUser resolverIntrospectedUser() {
            return new ResolverIntrospectedUser();
        }
    }

    @Singleton
    @GraphQLTypeResolver(ResolverSubject.class)
    @Requires(property = "tck.scenario", value = "type-resolver")
    public static final class SubjectResolver {
        public String avatar(ResolverSubject subject) {
            return subject.getUsername() + ".png";
        }

        public String sourceAndField(ResolverSubject subject, DataFetchingEnvironment environment) {
            return subject.getUsername() + ":" + ((GraphQLNamedType) environment.getParentType()).getName()
                    + ":" + environment.getFieldDefinition().getName();
        }

        public java.util.List<ResolverPaymentMethod> paymentMethodList(ResolverSubject subject, DataFetchingEnvironment environment) {
            if (!((GraphQLNamedType) environment.getParentType()).getName().equals("ResolverSubject")) {
                throw new IllegalStateException("Unexpected parent type");
            }
            return java.util.List.of(new ResolverPaymentMethod("123"), new ResolverPaymentMethod("456"));
        }
    }

    @Singleton
    @GraphQLTypeResolver(ResolverClassSubject.class)
    @Requires(property = "tck.scenario", value = "type-resolver")
    public static final class ClassSubjectResolver {
        public String avatar(ResolverClassSubject subject) {
            return subject.getUsername() + ".png";
        }

        public String testString(ResolverClassSubject subject) {
            return "test";
        }

        public boolean testBoolean1(ResolverClassSubject subject) {
            return true;
        }

        public Boolean testBoolean2(ResolverClassSubject subject) {
            return false;
        }

        public int testInt1(ResolverClassSubject subject) {
            return Integer.MAX_VALUE;
        }

        public Integer testInt2(ResolverClassSubject subject) {
            return Integer.MIN_VALUE;
        }

        public float testFloat1(ResolverClassSubject subject) {
            return Float.MAX_VALUE;
        }

        public Float testFloat2(ResolverClassSubject subject) {
            return Float.MIN_VALUE;
        }

        public String testID(ResolverClassSubject subject) {
            return "id";
        }
    }

    @Singleton
    @GraphQLTypeResolver(ResolverIntrospectedUser.class)
    @Requires(property = "tck.scenario", value = "type-resolver")
    public static final class IntrospectedUserResolver {
        public String fullName(ResolverIntrospectedUser user) {
            return user.getUsername().substring(0, 1).toUpperCase() + user.getUsername().substring(1) + " User";
        }
    }
}

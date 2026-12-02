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

import io.micronaut.context.BeanProvider;
import io.micronaut.context.annotation.Prototype;
import io.micronaut.context.annotation.Requires;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLType;
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import io.micronaut.runtime.http.scope.RequestScope;
import jakarta.inject.Singleton;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * The fixtures of the TCK scenario {@code bean-scopes}: singleton and prototype resolvers, and beans whose scope is
 * independent of the resolver that uses them.
 */
public final class BeanScopesScenario {

    private BeanScopesScenario() {
    }

    @Singleton
    @Requires(property = "tck.scenario", value = "bean-scopes")
    public static class IdSequence {
        private final AtomicInteger next = new AtomicInteger();

        int next() {
            return next.incrementAndGet();
        }
    }

    @Singleton
    @Requires(property = "tck.scenario", value = "bean-scopes")
    public static class ResolverIds {
        private final AtomicInteger prototypeResolvers = new AtomicInteger();
        private final AtomicInteger modelResolvers = new AtomicInteger();
        private final AtomicInteger requestResolvers = new AtomicInteger();

        int nextPrototypeResolver() {
            return prototypeResolvers.incrementAndGet();
        }

        int nextModelResolver() {
            return modelResolvers.incrementAndGet();
        }

        int nextRequestResolver() {
            return requestResolvers.incrementAndGet();
        }
    }

// tag::scopes[]
    @RequestScope
    @Requires(property = "tck.scenario", value = "bean-scopes")
    public static class RequestCounter {
        private final AtomicInteger count = new AtomicInteger();

        int next() {
            return count.incrementAndGet();
        }
    }

    @Prototype
    @Requires(property = "tck.scenario", value = "bean-scopes")
    public static class Ticket {
        private final int id;

        public Ticket(IdSequence sequence) {
            this.id = sequence.next();
        }

        int id() {
            return id;
        }
    }
// end::scopes[]

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "bean-scopes")
    public static class Queries {

        private final AtomicInteger singletonCount = new AtomicInteger();
        private final RequestCounter requestCounter;
        private final Ticket injected;
        private final BeanProvider<Ticket> tickets;

        public Queries(RequestCounter requestCounter, Ticket injected, BeanProvider<Ticket> tickets) {
            this.requestCounter = requestCounter;
            this.injected = injected;
            this.tickets = tickets;
        }

        public int singletonCount() {
            return singletonCount.incrementAndGet();
        }

        public int requestScopedCount() {
            return requestCounter.next();
        }

        public int injectedPrototypeId() {
            return injected.id();
        }

        public int freshPrototypeId() {
            return tickets.get().id();
        }

        public ScopeBook scopeBook() {
            return new ScopeBook();
        }
    }

    @Prototype
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "bean-scopes")
    public static class PrototypeResolver {
        private final int id;

        public PrototypeResolver(ResolverIds ids) {
            this.id = ids.nextPrototypeResolver();
        }

        public int prototypeResolverId() {
            return id;
        }
    }

    @RequestScope
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "bean-scopes")
    public static class RequestResolver {
        private final int id;

        public RequestResolver(ResolverIds ids) {
            this.id = ids.nextRequestResolver();
        }

        public int requestResolverId() {
            return id;
        }
    }

    @GraphQLType
    public static class ScopeBook {
        public int getId() {
            return 1;
        }
    }

    @Prototype
    @GraphQLTypeResolver(ScopeBook.class)
    @Requires(property = "tck.scenario", value = "bean-scopes")
    public static class ScopeBookResolver {
        private final int id;

        public ScopeBookResolver(ResolverIds ids) {
            this.id = ids.nextModelResolver();
        }

        public int edition(ScopeBook book) {
            return id;
        }
    }

}

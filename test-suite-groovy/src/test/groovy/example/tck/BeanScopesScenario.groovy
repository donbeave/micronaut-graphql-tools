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
import io.micronaut.context.BeanProvider
import io.micronaut.context.annotation.Prototype
import io.micronaut.context.annotation.Requires
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import io.micronaut.runtime.http.scope.RequestScope
import jakarta.inject.Singleton

import java.util.concurrent.atomic.AtomicInteger

// The fixtures of the TCK scenario `bean-scopes`: singleton and prototype resolvers, and beans whose scope is independent
// of the resolver that uses them.

@CompileStatic
@Singleton
@Requires(property = 'tck.scenario', value = 'bean-scopes')
class IdSequence {
    private final AtomicInteger next = new AtomicInteger()

    int next() {
        return next.incrementAndGet()
    }
}

@CompileStatic
@Singleton
@Requires(property = 'tck.scenario', value = 'bean-scopes')
class ResolverIds {
    private final AtomicInteger prototypeResolvers = new AtomicInteger()
    private final AtomicInteger modelResolvers = new AtomicInteger()
    private final AtomicInteger requestResolvers = new AtomicInteger()

    int nextPrototypeResolver() {
        return prototypeResolvers.incrementAndGet()
    }

    int nextModelResolver() {
        return modelResolvers.incrementAndGet()
    }

    int nextRequestResolver() {
        return requestResolvers.incrementAndGet()
    }
}

// tag::scopes[]
@CompileStatic
@RequestScope
@Requires(property = 'tck.scenario', value = 'bean-scopes')
class RequestCounter {
    private final AtomicInteger count = new AtomicInteger()

    int next() {
        return count.incrementAndGet()
    }
}

@CompileStatic
@Prototype
@Requires(property = 'tck.scenario', value = 'bean-scopes')
class Ticket {
    final int id

    Ticket(IdSequence sequence) {
        this.id = sequence.next()
    }
}
// end::scopes[]

@CompileStatic
@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'bean-scopes')
class BeanScopesQueries {

    private final AtomicInteger singletonCount = new AtomicInteger()
    private final RequestCounter requestCounter
    private final Ticket injected
    private final BeanProvider<Ticket> tickets

    BeanScopesQueries(RequestCounter requestCounter, Ticket injected, BeanProvider<Ticket> tickets) {
        this.requestCounter = requestCounter
        this.injected = injected
        this.tickets = tickets
    }

    int singletonCount() {
        return singletonCount.incrementAndGet()
    }

    int requestScopedCount() {
        return requestCounter.next()
    }

    int injectedPrototypeId() {
        return injected.id
    }

    int freshPrototypeId() {
        return tickets.get().id
    }

    ScopeBook scopeBook() {
        return new ScopeBook()
    }
}

@CompileStatic
@Prototype
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'bean-scopes')
class PrototypeResolver {
    private final int id

    PrototypeResolver(ResolverIds ids) {
        this.id = ids.nextPrototypeResolver()
    }

    int prototypeResolverId() {
        return id
    }
}

@CompileStatic
@RequestScope
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'bean-scopes')
class RequestResolver {
    private final int id

    RequestResolver(ResolverIds ids) {
        this.id = ids.nextRequestResolver()
    }

    int requestResolverId() {
        return id
    }
}

@CompileStatic
@GraphQLType
class ScopeBook {
    int getId() {
        return 1
    }
}

@CompileStatic
@Prototype
@GraphQLTypeResolver(ScopeBook)
@Requires(property = 'tck.scenario', value = 'bean-scopes')
class ScopeBookResolver {
    private final int id

    ScopeBookResolver(ResolverIds ids) {
        this.id = ids.nextModelResolver()
    }

    int edition(ScopeBook book) {
        return id
    }
}

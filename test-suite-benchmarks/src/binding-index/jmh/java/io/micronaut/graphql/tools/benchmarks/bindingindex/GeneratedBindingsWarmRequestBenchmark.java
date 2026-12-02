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
package io.micronaut.graphql.tools.benchmarks.bindingindex;

import graphql.ExecutionResult;
import graphql.GraphQL;
import graphql.schema.GraphQLSchema;
import graphql.schema.idl.TypeDefinitionRegistry;
import io.micronaut.context.ApplicationContext;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.TearDown;

import java.util.concurrent.TimeUnit;

/** Static benchmark draft for repeated execution of the same warmed request. */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
public class GeneratedBindingsWarmRequestBenchmark {

    private TypeDefinitionRegistry registry;
    private ApplicationContext context;
    private GraphQL graphQL;
    private boolean expectedIndexed;

    @Setup(Level.Trial)
    public void startAndWarm() {
        registry = GeneratedBindingsBenchmarkSupport.registry();
        expectedIndexed = GeneratedBindingsBenchmarkSupport.expectedIndexed();
        context = GeneratedBindingsBenchmarkSupport.start(registry);
        GraphQLSchema schema = context.getBean(GraphQLSchema.class);
        graphQL = context.getBean(GraphQL.class);
        GeneratedBindingsBenchmarkSupport.verifyFetcher(schema, expectedIndexed);
        GeneratedBindingsBenchmarkSupport.verifyResponse(graphQL);
    }

    @Benchmark
    public ExecutionResult executeSameRequest() {
        return graphQL.execute(GeneratedBindingsBenchmarkSupport.QUERY);
    }

    @TearDown(Level.Trial)
    public void closeContext() {
        if (context != null) {
            context.close();
            context = null;
        }
    }
}

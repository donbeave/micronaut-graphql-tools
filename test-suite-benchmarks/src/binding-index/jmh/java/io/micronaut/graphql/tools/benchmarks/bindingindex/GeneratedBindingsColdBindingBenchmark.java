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

/**
 * Static benchmark draft. Build separate indexed and unindexed jars from this same fixture, then run each with the
 * same Java executable and JVM flags. Use {@code -wi 0 -i 1 -bm ss} and one fresh fork per sample.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.SingleShotTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
public class GeneratedBindingsColdBindingBenchmark {

    private TypeDefinitionRegistry registry;
    private ApplicationContext context;
    private GraphQLSchema schema;
    private boolean expectedIndexed;

    @Setup(Level.Trial)
    public void parseSchema() {
        registry = GeneratedBindingsBenchmarkSupport.registry();
        expectedIndexed = GeneratedBindingsBenchmarkSupport.expectedIndexed();
    }

    @Benchmark
    public GraphQLSchema bindFreshContext() {
        context = GeneratedBindingsBenchmarkSupport.start(registry);
        schema = context.getBean(GraphQLSchema.class);
        return schema;
    }

    @TearDown(Level.Invocation)
    public void verifyAndCloseContext() {
        try {
            if (schema == null) {
                throw new IllegalStateException("The benchmark did not bind a schema");
            }
            GeneratedBindingsBenchmarkSupport.verifyFetcher(schema, expectedIndexed);
        } finally {
            if (context != null) {
                context.close();
                context = null;
                schema = null;
            }
        }
    }
}

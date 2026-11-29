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
package io.micronaut.graphql.tools.codegen.schema;

import graphql.GraphQLError;
import graphql.language.AstTransformer;
import graphql.language.InputValueDefinition;
import graphql.language.NamedNode;
import graphql.language.Node;
import graphql.language.NodeVisitorStub;
import graphql.language.NonNullType;
import graphql.language.SDLDefinition;
import graphql.schema.GraphQLSchema;
import graphql.util.TraversalControl;
import graphql.util.TraverserContext;
import graphql.util.TreeTransformerUtil;
import io.micronaut.graphql.tools.codegen.DeprecatedRequiredInputs;
import io.micronaut.graphql.tools.codegen.Origin;
import graphql.schema.idl.TypeDefinitionRegistry;
import graphql.schema.idl.UnExecutableSchemaGenerator;
import graphql.schema.idl.errors.SchemaProblem;
import io.micronaut.graphql.tools.codegen.Diagnostic;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * Builds the schema that the operations of client mode are validated against, the same way the compile-time checks build it: an
 * unexecutable schema of the merged definitions. graphql-java builds a schema recursively through the type references, so a long
 * chain of types overflows the stack of a default thread; the build runs on a thread with a large stack, and a stack that is still
 * too small is a diagnostic, not a crash.
 */
final class ClientSchema {

    // memory is committed as the build uses it
    private static final long STACK_BYTES = 512L * 1024 * 1024;
    private static final String THREAD = "graphql-tools-codegen-schema";

    private ClientSchema() {
    }

    static Built build(MergedSchema merged, DeprecatedRequiredInputs deprecated, List<Diagnostic> diagnostics) {
        AtomicReference<GraphQLSchema> schema = new AtomicReference<>();
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Runnable task = () -> {
            try {
                schema.set(read(merged, deprecated, diagnostics));
            } catch (Throwable e) {
                failure.set(e);
            }
        };
        Thread worker = new Thread(null, task, THREAD, STACK_BYTES);
        worker.setDaemon(true);
        try {
            worker.start();
            worker.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new Built(null, invalid("The build of the schema was interrupted."));
        } catch (OutOfMemoryError e) {
            // the system gave no thread with that stack: build here, where an overflow is a diagnostic too
            task.run();
        }
        Throwable thrown = failure.get();
        if (thrown == null) {
            return new Built(schema.get(), null);
        }
        if (thrown instanceof StackOverflowError) {
            return new Built(null, invalid("The schema has a chain of type references that is too long to build (the build ran out of"
                    + " stack). Shorten the chain of type references."));
        }
        if (thrown instanceof SchemaProblem problem) {
            return new Built(null, invalid(problem.getErrors().stream().map(GraphQLError::getMessage).collect(Collectors.joining("; "))));
        }
        if (thrown instanceof RuntimeException exception) {
            return new Built(null, invalid("The schema cannot be built: " + exception));
        }
        if (thrown instanceof Error error) {
            throw error;
        }
        throw new IllegalStateException(thrown);
    }

    private static GraphQLSchema read(MergedSchema merged, DeprecatedRequiredInputs deprecated, List<Diagnostic> diagnostics) {
        TypeDefinitionRegistry registry = new TypeDefinitionRegistry();
        merged.definitions.stream().map(definition -> checkDeprecatedRequired(definition, deprecated, diagnostics)).forEach(definition -> registry.add(definition).ifPresent(error -> {
            throw new SchemaProblem(List.of(error));
        }));
        return UnExecutableSchemaGenerator.makeUnExecutableSchema(registry);
    }

    // a required input that is deprecated is reported here, an error or a warning as the option says, the same on every graphql-java
    // version: the copy that graphql-java checks has the directive removed, and the generated sources still read the deprecation from
    // the merged definitions
    private static SDLDefinition<?> checkDeprecatedRequired(SDLDefinition<?> definition, DeprecatedRequiredInputs deprecated,
                                                            List<Diagnostic> diagnostics) {
        Diagnostic.Severity severity = deprecated == DeprecatedRequiredInputs.ALLOW ? Diagnostic.Severity.WARNING : Diagnostic.Severity.ERROR;
        String hint = deprecated == DeprecatedRequiredInputs.ALLOW ? ""
                : " Remove @deprecated, make the input optional, or set deprecatedRequiredInputs to ALLOW.";
        return (SDLDefinition<?>) new AstTransformer().transform(definition, new NodeVisitorStub() {
            @Override
            public TraversalControl visitInputValueDefinition(InputValueDefinition input, TraverserContext<Node> context) {
                boolean required = input.getType() instanceof NonNullType && input.getDefaultValue() == null;
                if (!required || input.getDirectives("deprecated").isEmpty()) {
                    return TraversalControl.CONTINUE;
                }
                Node<?> parent = context.getParentNode();
                String owner = parent instanceof NamedNode<?> named ? named.getName() + "." : "";
                Origin origin = SchemaLoader.origin(input);
                diagnostics.add(new Diagnostic(severity, Diagnostic.DEPRECATED_REQUIRED_INPUT,
                        "The required input '" + owner + input.getName() + "' at " + origin + " is deprecated." + hint, null, origin));
                return TreeTransformerUtil.changeNode(context, input.transform(builder -> builder.directives(
                        input.getDirectives().stream().filter(directive -> !"deprecated".equals(directive.getName())).toList())));
            }
        });
    }

    private static Diagnostic invalid(String reason) {
        return new Diagnostic(Diagnostic.Severity.ERROR, Diagnostic.CLIENT_SCHEMA_INVALID,
                "The schema cannot be used to check the operation documents: " + reason, null, null);
    }

    /**
     * What a build produced.
     *
     * @param schema     the schema, {@code null} when it cannot be built
     * @param diagnostic why it cannot, {@code null} when it was built
     */
    record Built(GraphQLSchema schema, Diagnostic diagnostic) {
    }
}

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
package example.generated;

import graphql.schema.idl.SchemaParser;
import io.micronaut.context.annotation.Bean;
import io.micronaut.context.annotation.Factory;
import io.micronaut.context.annotation.Requires;
import io.micronaut.core.io.ResourceResolver;
import io.micronaut.graphql.tools.customizer.GraphQLTypeDefinitionRegistryCustomizer;
import jakarta.inject.Singleton;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * The input types that the code generator writes for {@code generated-inputs.graphqls}: the record sources are the golden snapshot of the
 * generator (see the build file of this module), compiled with this module, and the schema is the file that the generator read.
 */
@Factory
public class GeneratedInputsFixtures {

    public static final String GENERATED_INPUTS = "generated-inputs";

    @Bean
    @Singleton
    @Requires(env = GENERATED_INPUTS)
    GraphQLTypeDefinitionRegistryCustomizer generatedInputsSchema(ResourceResolver resourceResolver) throws IOException {
        String types;
        try (InputStream stream = resourceResolver.getResourceAsStream("classpath:generated-inputs.graphqls").orElseThrow()) {
            types = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
        String schema = types
                + "extend type Query {\n"
                + "  describeContact(input: Contact!): String!\n"
                + "  sameContact(first: Contact!, second: Contact!): Boolean!\n"
                + "}\n"
                + "extend type Mutation {\n"
                + "  patchContact(patch: ContactPatch!): String!\n"
                + "}\n";
        return registry -> registry.merge(new SchemaParser().parse(schema));
    }

}

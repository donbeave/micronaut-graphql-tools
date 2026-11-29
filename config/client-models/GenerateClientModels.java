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

import io.micronaut.graphql.tools.codegen.Diagnostic;
import io.micronaut.graphql.tools.codegen.GeneratedFile;
import io.micronaut.graphql.tools.codegen.GenerationResult;
import io.micronaut.graphql.tools.codegen.GraphQLCodeGenerator;
import io.micronaut.graphql.tools.codegen.Options;
import io.micronaut.graphql.tools.codegen.OptionsResult;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Runs the client mode of the code generator for one client of an example suite, as a single-file Java program:
 * {@code <schema directory> <operation directory> <output directory> <resources directory> <option>=<value>...}.
 * The sources go to the output directory and the resource files to the resources directory.
 */
public final class GenerateClientModels {

    private GenerateClientModels() {
    }

    public static void main(String[] args) throws Exception {
        Path schemas = Path.of(args[0]);
        Path operations = Path.of(args[1]);
        Path sources = Path.of(args[2]);
        Path resources = Path.of(args[3]);
        Map<String, String> values = new LinkedHashMap<>();
        for (int i = 4; i < args.length; i++) {
            int equals = args[i].indexOf('=');
            values.put(args[i].substring(0, equals), args[i].substring(equals + 1));
        }
        OptionsResult parsed = Options.fromMap(values);
        List<Diagnostic> problems = new java.util.ArrayList<>(parsed.diagnostics());
        problems.addAll(parsed.options().validate());
        GenerationResult result = null;
        if (problems.stream().noneMatch(Diagnostic::isError)) {
            result = GraphQLCodeGenerator.builder()
                    .withSchemaDirectory(schemas)
                    .withOperationDirectory(operations)
                    .withOutputDirectory(sources)
                    .withOptions(parsed.options())
                    .build()
                    .generate();
            problems.addAll(result.diagnostics());
        }
        for (Diagnostic diagnostic : problems) {
            System.err.println("[" + diagnostic.code() + "] " + diagnostic.message());
        }
        if (result == null || result.hasErrors()) {
            System.exit(1);
        }
        for (GeneratedFile file : result.files()) {
            Path root = file.isResource() ? resources : sources;
            Path target = root.resolve(file.path()).normalize();
            Files.createDirectories(target.getParent());
            Files.write(target, file.content().getBytes(StandardCharsets.UTF_8));
        }
    }
}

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
package io.micronaut.graphql.tools.internal;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.TimeUnit;

/** A blocking child-process witness for Maven export interruption tests. */
public final class GraphQLSchemaExportMain {

    private GraphQLSchemaExportMain() {
    }

    public static void main(String[] arguments) throws IOException, InterruptedException {
        if (arguments.length != 1) {
            throw new IllegalArgumentException("Expected the staged output directory as the only argument.");
        }
        Path stagingDirectory = Path.of(arguments[0]);
        Path workingDirectory = Path.of("").toAbsolutePath();
        Files.writeString(stagingDirectory.resolve("schema.graphqls"), "schema", StandardCharsets.UTF_8);
        Files.writeString(stagingDirectory.resolve("introspection.json"), "{}", StandardCharsets.UTF_8);
        System.out.write(new byte[]{(byte) 0xC3, 0x28});
        System.out.flush();
        Files.writeString(stagingDirectory.resolve("child.started"), "started", StandardCharsets.UTF_8);

        Path ready = workingDirectory.resolve("child.ready");
        Path temporary = workingDirectory.resolve("child.ready.tmp");
        String witness = ProcessHandle.current().pid() + System.lineSeparator() + stagingDirectory + System.lineSeparator();
        Files.writeString(temporary, witness, StandardCharsets.UTF_8);
        try {
            Files.move(temporary, ready, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporary, ready, StandardCopyOption.REPLACE_EXISTING);
        }

        Path release = workingDirectory.resolve("child.release");
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(30);
        while (!Files.exists(release) && System.nanoTime() < deadline) {
            Thread.sleep(20);
        }
    }
}

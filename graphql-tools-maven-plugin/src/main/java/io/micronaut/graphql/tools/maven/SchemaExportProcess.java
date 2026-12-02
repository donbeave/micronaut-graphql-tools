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
package io.micronaut.graphql.tools.maven;

import org.apache.maven.execution.MavenSession;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.logging.Log;
import org.apache.maven.toolchain.Toolchain;
import org.apache.maven.toolchain.ToolchainManager;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

/** Runs the schema exporter with the application's runtime class path and publishes only complete output. */
final class SchemaExportProcess {

    private static final String EXPORT_MAIN_CLASS = "io.micronaut.graphql.tools.internal.GraphQLSchemaExportMain";
    private static final List<String> OUTPUT_FILES = List.of("schema.graphqls", "introspection.json");
    private static final long PROCESS_STOP_TIMEOUT_NANOS = TimeUnit.SECONDS.toNanos(5);

    private SchemaExportProcess() {
    }

    static void run(List<String> classpath, File workingDirectory, File outputDirectory, String explicitJavaExecutable,
                    ToolchainManager toolchainManager, MavenSession session, Log log) throws MojoExecutionException {
        Path destination = outputDirectory.toPath().toAbsolutePath();
        Path parent = destination.getParent();
        if (parent == null) {
            throw new MojoExecutionException("The GraphQL schema export directory must have a parent directory.");
        }

        Path stagingDirectory = null;
        Path childOutputFile = null;
        Process process = null;
        Throwable failure = null;
        boolean interrupted = false;
        boolean publicationStarted = false;
        boolean childOutputReported = false;
        boolean childStopped = true;
        boolean stopAttempted = false;
        boolean childStopFailureReported = false;
        MojoExecutionException stagingCleanupFailure = null;
        try {
            Files.createDirectories(parent);
            clearOutputFiles(destination);
            stagingDirectory = Files.createTempDirectory(parent, ".graphql-schema-export-");
            childOutputFile = stagingDirectory.resolve("exporter.log");

            List<String> command = new ArrayList<>();
            command.add(javaExecutable(explicitJavaExecutable, toolchainManager, session));
            RuntimeProperties.add(session, command);
            command.add("-cp");
            command.add(String.join(File.pathSeparator, classpath));
            command.add(EXPORT_MAIN_CLASS);
            command.add(stagingDirectory.toAbsolutePath().toString());

            process = new ProcessBuilder(command)
                    .directory(workingDirectory)
                    .redirectErrorStream(true)
                    .redirectOutput(childOutputFile.toFile())
                    .start();
            childStopped = false;
            int exitCode;
            try {
                exitCode = process.waitFor();
                childStopped = true;
            } catch (InterruptedException e) {
                interrupted = true;
                stopAttempted = true;
                ProcessStopResult stopResult = stopAndWait(process);
                childStopped = stopResult.stopped();
                if (stopResult.interrupted()) {
                    e.addSuppressed(new InterruptedException("Interrupted again while waiting for the schema exporter to exit."));
                }
                if (!childStopped) {
                    e.addSuppressed(childStopFailure(stagingDirectory));
                    childStopFailureReported = true;
                }
                String details = "";
                if (childStopped) {
                    try {
                        details = readChildOutput(childOutputFile, e);
                    } catch (IOException outputFailure) {
                        e.addSuppressed(outputFailure);
                    }
                }
                if (!details.isBlank()) {
                    log.error(details);
                }
                childOutputReported = true;
                String message = "Interrupted while exporting the GraphQL schema.";
                if (!details.isBlank()) {
                    message += "\n" + details;
                }
                MojoExecutionException mojoFailure = new MojoExecutionException(message, e);
                failure = mojoFailure;
                throw mojoFailure;
            }
            String details = readChildOutput(childOutputFile, null);
            if (!details.isBlank()) {
                if (exitCode == 0) {
                    log.debug(details);
                } else {
                    log.error(details);
                }
            }
            childOutputReported = true;
            if (exitCode != 0) {
                throw new MojoExecutionException("GraphQL schema export failed with exit code " + exitCode + ".\n" + details);
            }
            for (String name : OUTPUT_FILES) {
                if (!Files.isRegularFile(stagingDirectory.resolve(name))) {
                    throw new MojoExecutionException("The GraphQL schema exporter did not write " + name + ".");
                }
            }
            Files.createDirectories(destination);
            for (String name : OUTPUT_FILES) {
                publicationStarted = true;
                Files.move(stagingDirectory.resolve(name), destination.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            MojoExecutionException mojoFailure = new MojoExecutionException("Could not run the GraphQL schema exporter.", e);
            failure = mojoFailure;
            throw mojoFailure;
        } catch (MojoExecutionException e) {
            failure = e;
            throw e;
        } catch (RuntimeException | Error e) {
            failure = e;
            throw e;
        } finally {
            try {
                if (process != null && !childStopped && !stopAttempted) {
                    stopAttempted = true;
                    ProcessStopResult stopResult = stopAndWait(process);
                    childStopped = stopResult.stopped();
                    if (stopResult.interrupted()) {
                        interrupted = true;
                        if (failure != null) {
                            failure.addSuppressed(new InterruptedException("Interrupted again while stopping the schema exporter."));
                        }
                    }
                }
                if (!childStopped) {
                    if (!childStopFailureReported) {
                        IOException stopFailure = childStopFailure(stagingDirectory);
                        log.error(stopFailure.getMessage());
                        if (failure != null) {
                            failure.addSuppressed(stopFailure);
                        } else {
                            stagingCleanupFailure = new MojoExecutionException(stopFailure.getMessage(), stopFailure);
                            if (publicationStarted) {
                                try {
                                    clearOutputFiles(destination);
                                } catch (IOException outputCleanupFailure) {
                                    stagingCleanupFailure.addSuppressed(outputCleanupFailure);
                                }
                            }
                        }
                    }
                }
                if (failure != null && process != null && childOutputFile != null && childStopped && !childOutputReported) {
                    try {
                        String details = readChildOutput(childOutputFile, failure);
                        if (!details.isBlank()) {
                            log.error(details);
                        }
                    } catch (IOException outputFailure) {
                        failure.addSuppressed(outputFailure);
                    }
                }
                if (failure != null && publicationStarted) {
                    try {
                        clearOutputFiles(destination);
                    } catch (IOException cleanupFailure) {
                        failure.addSuppressed(cleanupFailure);
                    }
                }
                if (stagingDirectory != null && childStopped) {
                    try {
                        deleteTree(stagingDirectory);
                    } catch (IOException cleanupFailure) {
                        if (failure != null) {
                            failure.addSuppressed(cleanupFailure);
                        } else {
                            stagingCleanupFailure = new MojoExecutionException(
                                    "Could not remove temporary GraphQL schema export files.", cleanupFailure);
                            if (publicationStarted) {
                                try {
                                    clearOutputFiles(destination);
                                } catch (IOException outputCleanupFailure) {
                                    stagingCleanupFailure.addSuppressed(outputCleanupFailure);
                                }
                            }
                        }
                    }
                } else if (stagingDirectory != null) {
                    log.error("Retaining temporary GraphQL schema export files because the exporter process may still be running: "
                            + stagingDirectory + ".");
                }
                if (stagingCleanupFailure != null) {
                    throw stagingCleanupFailure;
                }
            } finally {
                if (interrupted) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    static String javaExecutable(String explicitJavaExecutable, ToolchainManager toolchainManager, MavenSession session) {
        if (explicitJavaExecutable != null && !explicitJavaExecutable.isBlank()) {
            return explicitJavaExecutable;
        }
        if (toolchainManager != null && session != null) {
            Toolchain toolchain = toolchainManager.getToolchainFromBuildContext("jdk", session);
            if (toolchain != null) {
                String executable = toolchain.findTool("java");
                if (executable != null && !executable.isBlank()) {
                    return executable;
                }
            }
        }
        String executable = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("windows") ? "java.exe" : "java";
        return Path.of(System.getProperty("java.home"), "bin", executable).toString();
    }

    private static void clearOutputFiles(Path directory) throws IOException {
        IOException failure = null;
        for (String name : OUTPUT_FILES) {
            Path file = directory.resolve(name);
            try {
                Files.deleteIfExists(file);
            } catch (IOException e) {
                IOException fileFailure = new IOException("Could not remove previous GraphQL schema export file " + file + ".", e);
                if (failure == null) {
                    failure = fileFailure;
                } else {
                    failure.addSuppressed(fileFailure);
                }
            }
        }
        if (failure != null) {
            throw failure;
        }
    }

    private static ProcessStopResult stopAndWait(Process process) {
        if (!process.isAlive()) {
            return new ProcessStopResult(true, false);
        }
        process.destroyForcibly();
        boolean interrupted = false;
        long deadline = System.nanoTime() + PROCESS_STOP_TIMEOUT_NANOS;
        while (process.isAlive()) {
            long remaining = deadline - System.nanoTime();
            if (remaining <= 0) {
                return new ProcessStopResult(!process.isAlive(), interrupted);
            }
            try {
                if (process.waitFor(remaining, TimeUnit.NANOSECONDS)) {
                    return new ProcessStopResult(true, interrupted);
                }
            } catch (InterruptedException e) {
                interrupted = true;
                if (process.isAlive()) {
                    process.destroyForcibly();
                }
            }
        }
        return new ProcessStopResult(true, interrupted);
    }

    private static IOException childStopFailure(Path stagingDirectory) {
        return new IOException("Could not confirm that the schema exporter process exited; its staging directory was retained at "
                + stagingDirectory + ".");
    }

    private static String readChildOutput(Path outputFile, Throwable failure) throws IOException {
        try {
            return new String(Files.readAllBytes(outputFile), StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            if (failure != null) {
                failure.addSuppressed(e);
            }
            return "";
        }
    }

    private static void deleteTree(Path directory) throws IOException {
        if (!Files.exists(directory)) {
            return;
        }
        try {
            try (Stream<Path> entries = Files.walk(directory)) {
                for (Path entry : entries.sorted(Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(entry);
                }
            }
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }
    }

    private record ProcessStopResult(boolean stopped, boolean interrupted) {
    }
}

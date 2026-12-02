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

import org.apache.maven.artifact.DependencyResolutionRequiredException;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Component;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.plugins.annotations.ResolutionScope;
import org.apache.maven.project.MavenProject;
import org.apache.maven.toolchain.Toolchain;
import org.apache.maven.toolchain.ToolchainManager;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Stream;

/** Verifies the compiled application with the same GraphQL binding used at startup. */
@Mojo(name = "verify", defaultPhase = LifecyclePhase.PROCESS_CLASSES,
        requiresDependencyResolution = ResolutionScope.RUNTIME, threadSafe = true)
public class VerifyMojo extends AbstractMojo {

    private static final String VERIFIER = "io.micronaut.graphql.tools.internal.PostCompileVerifier";
    private static final String SKIPPED_PREFIX = "GraphQL post-compile verification skipped: ";

    @Parameter(defaultValue = "${project}", readonly = true, required = true)
    private MavenProject project;

    @Parameter(defaultValue = "${session}", readonly = true, required = true)
    private MavenSession session;

    @Component
    private ToolchainManager toolchainManager;

    @Parameter(property = "micronaut.graphql.tools.verify.java-executable")
    private File javaExecutable;

    @Parameter(defaultValue = "${project.build.directory}/reports/graphql-tools/binding.manifest",
            property = "micronaut.graphql.tools.verify.manifest-file")
    private File manifestFile;

    @Parameter(property = "micronaut.graphql.tools.verify.skip", defaultValue = "false")
    private boolean skip;

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        if (skip) {
            getLog().info("Skipping GraphQL post-compile verification");
            return;
        }

        Path configured = manifestFile.toPath();
        Path output = (configured.isAbsolute() ? configured : project.getBasedir().toPath().resolve(configured))
                .toAbsolutePath().normalize();
        Path stagingDirectory;
        Path staged;
        Path verifierOutput;
        try {
            Files.deleteIfExists(output);
            Files.createDirectories(output.getParent());
            stagingDirectory = Files.createTempDirectory(output.getParent(), "graphql-tools-binding-");
            staged = stagingDirectory.resolve("binding.manifest");
            verifierOutput = stagingDirectory.resolve("verifier-output.log");
        } catch (IOException e) {
            throw new MojoExecutionException("Cannot remove the previous GraphQL binding manifest at " + output, e);
        }

        Process process = null;
        long started = System.nanoTime();
        boolean completed = false;
        try {
            List<String> command = new ArrayList<>();
            command.add(javaExecutable().toString());
            addRuntimeProperties(command);
            command.add("-cp");
            command.add(runtimeClasspath());
            command.add(VERIFIER);
            command.add(staged.toString());

            process = new ProcessBuilder(command).directory(project.getBasedir()).redirectErrorStream(true)
                    .redirectOutput(verifierOutput.toFile())
                    .start();
            int exitValue = process.waitFor();
            long elapsedNanos = System.nanoTime() - started;
            String diagnostics = Files.exists(verifierOutput)
                    ? new String(Files.readAllBytes(verifierOutput), StandardCharsets.UTF_8) : "";
            if (exitValue != 0) {
                throw new MojoFailureException("GraphQL post-compile verification failed:\n" + diagnostics.stripTrailing());
            }
            if (!Files.isRegularFile(staged)) {
                String skipped = diagnostics.lines().filter(line -> line.startsWith(SKIPPED_PREFIX)).findFirst().orElse(null);
                if (skipped != null) {
                    getLog().info(skipped);
                    completed = true;
                    return;
                }
                throw new MojoExecutionException("GraphQL post-compile verification did not write its manifest to " + output
                        + (diagnostics.isBlank() ? "" : ":\n" + diagnostics.stripTrailing()));
            }
            publish(staged, output);
            List<String> warnings = diagnostics.lines().filter(line -> line.startsWith("!")).toList();
            if (!warnings.isEmpty()) {
                getLog().warn(String.join("\n", warnings));
            }
            getLog().info("GraphQL post-compile verification completed in "
                    + TimeUnit.NANOSECONDS.toMillis(elapsedNanos) + " ms");
            completed = true;
        } catch (IOException e) {
            throw new MojoExecutionException("Cannot start GraphQL post-compile verification", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new MojoExecutionException("Interrupted while waiting for GraphQL post-compile verification", e);
        } finally {
            boolean stopped = terminate(process);
            if (!completed) {
                deleteOutput(output);
            }
            if (stopped) {
                deleteStagingDirectory(stagingDirectory);
            } else {
                getLog().warn("Keeping the temporary GraphQL verification directory while a verifier process remains alive at "
                        + stagingDirectory);
            }
        }
    }

    private String runtimeClasspath() throws MojoExecutionException {
        try {
            List<String> classpath = new ArrayList<>(project.getRuntimeClasspathElements());
            String classes = project.getBuild().getOutputDirectory();
            if (!classpath.contains(classes)) {
                classpath.add(0, classes);
            }
            return String.join(File.pathSeparator, classpath);
        } catch (DependencyResolutionRequiredException e) {
            throw new MojoExecutionException("Cannot resolve the runtime class path of the project", e);
        }
    }

    private Path javaExecutable() throws MojoExecutionException {
        if (javaExecutable != null) {
            Path configured = javaExecutable.toPath();
            Path selected = (configured.isAbsolute() ? configured : project.getBasedir().toPath().resolve(configured))
                    .toAbsolutePath().normalize();
            if (!Files.isExecutable(selected)) {
                throw new MojoExecutionException("The configured Java executable was not found at " + selected);
            }
            return selected;
        }

        Toolchain toolchain;
        try {
            toolchain = toolchainManager.getToolchainFromBuildContext("jdk", session);
        } catch (IllegalStateException e) {
            throw new MojoExecutionException("Cannot select the configured JDK toolchain", e);
        }
        String executable = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("windows") ? "java.exe" : "java";
        String selected = toolchain == null ? null : toolchain.findTool("java");
        Path java = selected == null || selected.isBlank()
                ? Path.of(System.getProperty("java.home"), "bin", executable)
                : Path.of(selected);
        if (!Files.isExecutable(java)) {
            throw new MojoExecutionException("The Java executable was not found at " + java);
        }
        return java;
    }

    private void addRuntimeProperties(List<String> command) {
        Properties properties = session.getUserProperties();
        properties.stringPropertyNames().stream().sorted().forEach(name ->
                command.add("-D" + name + "=" + properties.getProperty(name)));
    }

    private static void publish(Path staged, Path output) throws IOException {
        try {
            Files.move(staged, output, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(staged, output, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void deleteOutput(Path output) {
        try {
            Files.deleteIfExists(output);
        } catch (IOException e) {
            getLog().warn("Cannot remove the GraphQL verification output at " + output, e);
        }
    }

    private void deleteStagingDirectory(Path directory) {
        List<Path> paths;
        try (Stream<Path> entries = Files.walk(directory)) {
            paths = entries.sorted(Comparator.reverseOrder()).toList();
        } catch (IOException | UncheckedIOException e) {
            getLog().warn("Cannot remove the temporary GraphQL verification directory at " + directory, e);
            return;
        }
        paths.forEach(this::deleteOutput);
    }

    private boolean terminate(Process process) {
        boolean interrupted = Thread.interrupted();
        if (process == null) {
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
            return true;
        }
        List<ProcessHandle> descendants = process.descendants().toList();
        boolean running = process.isAlive() || descendants.stream().anyMatch(ProcessHandle::isAlive);
        if (!running) {
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
            return true;
        }
        descendants.forEach(ProcessHandle::destroyForcibly);
        process.destroyForcibly();
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        for (ProcessHandle descendant : descendants) {
            while (descendant.isAlive()) {
                long remaining = deadline - System.nanoTime();
                if (remaining <= 0) {
                    break;
                }
                try {
                    descendant.onExit().get(remaining, TimeUnit.NANOSECONDS);
                } catch (InterruptedException e) {
                    interrupted = true;
                } catch (ExecutionException | TimeoutException e) {
                    break;
                }
            }
        }
        while (process.isAlive()) {
            long remaining = deadline - System.nanoTime();
            if (remaining <= 0) {
                break;
            }
            try {
                if (!process.waitFor(remaining, TimeUnit.NANOSECONDS)) {
                    break;
                }
            } catch (InterruptedException e) {
                interrupted = true;
            }
        }
        List<Long> survivors = new ArrayList<>(descendants.stream().filter(ProcessHandle::isAlive)
                .map(ProcessHandle::pid).toList());
        if (process.isAlive()) {
            survivors.add(process.pid());
        }
        boolean stopped = survivors.isEmpty();
        if (!stopped) {
            getLog().warn("Could not stop verifier process tree within 5 seconds; surviving PIDs: " + survivors);
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
        return stopped;
    }
}

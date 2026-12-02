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
package io.micronaut.graphql.tools.gradle;

import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Classpath;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.Optional;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.TaskAction;
import org.gradle.jvm.toolchain.JavaLanguageVersion;
import org.gradle.jvm.toolchain.JavaLauncher;
import org.gradle.jvm.toolchain.JavaToolchainService;
import org.gradle.jvm.toolchain.JvmImplementation;
import org.gradle.jvm.toolchain.JvmVendorSpec;
import org.gradle.process.ExecOperations;
import org.gradle.work.DisableCachingByDefault;

import javax.inject.Inject;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

/** Runs the runtime binder in a child JVM with the compiled application class path. */
@DisableCachingByDefault(because = "Verification depends on runtime configuration and always starts the application context")
public abstract class VerifyGraphQLTask extends DefaultTask {

    private static final String VERIFIER = "io.micronaut.graphql.tools.internal.PostCompileVerifier";
    private static final String SKIPPED_PREFIX = "GraphQL post-compile verification skipped: ";

    @Classpath
    public abstract ConfigurableFileCollection getRuntimeClasspath();

    @Input
    public abstract Property<String> getPluginVersion();

    @Input
    public abstract ListProperty<String> getResolvedToolsArtifacts();

    @OutputFile
    public abstract RegularFileProperty getManifestFile();

    @Input
    @Optional
    public abstract Property<Integer> getJavaLanguageVersion();

    @Input
    @Optional
    public abstract Property<JvmVendorSpec> getJavaVendor();

    @Input
    @Optional
    public abstract Property<Boolean> getJavaImplementationJ9();

    @Input
    @Optional
    public abstract Property<Boolean> getJavaNativeImageCapable();

    @Internal
    public abstract DirectoryProperty getWorkingDirectory();

    @Inject
    protected abstract ExecOperations getExecOperations();

    @Inject
    protected abstract JavaToolchainService getJavaToolchainService();

    @TaskAction
    public void verify() {
        Path manifest = getManifestFile().get().getAsFile().toPath().toAbsolutePath().normalize();
        Path stagingDirectory;
        Path stagedManifest;
        JavaLauncher launcher;
        try {
            Files.deleteIfExists(manifest);
            VersionAlignment.verify(getPluginVersion().get(), getResolvedToolsArtifacts().get());
            launcher = resolveLauncher();
            Files.createDirectories(manifest.toAbsolutePath().getParent());
            stagingDirectory = Files.createTempDirectory(manifest.toAbsolutePath().getParent(), "graphql-tools-binding-");
            stagedManifest = stagingDirectory.resolve("binding.manifest");
        } catch (IOException e) {
            throw new GradleException("Cannot remove the previous GraphQL binding manifest at " + manifest, e);
        }

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        long started = System.nanoTime();
        try {
            int exitValue = getExecOperations().javaexec(spec -> {
                spec.getMainClass().set(VERIFIER);
                spec.classpath(getRuntimeClasspath());
                spec.setExecutable(launcher.getExecutablePath().getAsFile());
                spec.systemProperties(runtimeProperties());
                spec.args(stagedManifest.toAbsolutePath().toString());
                spec.setWorkingDir(getWorkingDirectory().get().getAsFile());
                spec.setStandardOutput(output);
                spec.setErrorOutput(output);
                spec.setIgnoreExitValue(true);
            }).getExitValue();
            long elapsedNanos = System.nanoTime() - started;
            String diagnostics = output.toString(StandardCharsets.UTF_8);
            if (exitValue != 0) {
                throw new GradleException("GraphQL post-compile verification failed:\n" + diagnostics.stripTrailing());
            }
            if (!Files.isRegularFile(stagedManifest)) {
                String skipped = diagnostics.lines().filter(line -> line.startsWith(SKIPPED_PREFIX)).findFirst().orElse(null);
                if (skipped != null) {
                    getLogger().lifecycle(skipped);
                    return;
                }
                throw new GradleException("GraphQL post-compile verification did not write its manifest to " + manifest
                        + (diagnostics.isBlank() ? "" : ":\n" + diagnostics.stripTrailing()));
            }
            publish(stagedManifest, manifest);
            List<String> warnings = diagnostics.lines().filter(line -> line.startsWith("!")).toList();
            if (!warnings.isEmpty()) {
                getLogger().lifecycle(String.join("\n", warnings));
            }
            getLogger().lifecycle("GraphQL post-compile verification completed in {} ms using Java {}",
                    TimeUnit.NANOSECONDS.toMillis(elapsedNanos),
                    launcher.getMetadata().getLanguageVersion());
        } catch (IOException e) {
            try {
                Files.deleteIfExists(manifest);
            } catch (IOException cleanup) {
                e.addSuppressed(cleanup);
            }
            throw new GradleException("Cannot publish the GraphQL binding manifest to " + manifest, e);
        } finally {
            try {
                Files.deleteIfExists(stagedManifest);
            } catch (IOException e) {
                getLogger().warn("Cannot remove the temporary GraphQL binding manifest at {}", stagedManifest, e);
            }
            try {
                Files.deleteIfExists(stagingDirectory);
            } catch (IOException e) {
                getLogger().warn("Cannot remove the temporary GraphQL binding directory at {}", stagingDirectory, e);
            }
        }
    }

    private JavaLauncher resolveLauncher() {
        return getJavaToolchainService().launcherFor(spec -> {
            Integer languageVersion = getJavaLanguageVersion().getOrNull();
            if (languageVersion != null) {
                spec.getLanguageVersion().set(JavaLanguageVersion.of(languageVersion));
            }
            JvmVendorSpec vendor = getJavaVendor().getOrNull();
            if (vendor != null) {
                spec.getVendor().set(vendor);
            }
            Boolean j9 = getJavaImplementationJ9().getOrNull();
            if (j9 != null) {
                spec.getImplementation().set(j9 ? JvmImplementation.J9 : JvmImplementation.VENDOR_SPECIFIC);
            }
            Boolean nativeImageCapable = getJavaNativeImageCapable().getOrNull();
            if (nativeImageCapable != null) {
                spec.getNativeImageCapable().set(nativeImageCapable);
            }
        }).get();
    }

    private static void publish(Path staged, Path manifest) throws IOException {
        try {
            Files.move(staged, manifest, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(staged, manifest, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static Map<String, Object> runtimeProperties() {
        Map<String, Object> properties = new LinkedHashMap<>();
        Properties processProperties = System.getProperties();
        processProperties.stringPropertyNames().stream().filter(name -> !buildProperty(name)).sorted()
                .forEach(name -> properties.put(name, processProperties.getProperty(name)));
        return properties;
    }

    private static boolean buildProperty(String name) {
        return name.startsWith("java.") || name.startsWith("jdk.") || name.startsWith("sun.")
                || name.startsWith("org.gradle.") || name.startsWith("gradle.") || name.equals("user.dir");
    }
}

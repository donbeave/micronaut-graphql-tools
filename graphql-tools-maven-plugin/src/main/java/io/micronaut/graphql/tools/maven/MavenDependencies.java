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

import org.apache.maven.RepositoryUtils;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.project.DefaultDependencyResolutionRequest;
import org.apache.maven.project.DependencyResolutionException;
import org.apache.maven.project.DependencyResolutionResult;
import org.apache.maven.project.MavenProject;
import org.apache.maven.project.ProjectDependenciesResolver;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.artifact.ArtifactProperties;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.graph.DependencyFilter;
import org.eclipse.aether.graph.DependencyNode;
import org.eclipse.aether.repository.WorkspaceReader;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Resolves the compile class path while making generated mappings from reactor dependencies available before they are copied to
 * {@code target/classes}.
 */
final class MavenDependencies {

    private static final String MAPPING_OUTPUT_CONTEXT_KEY = MavenDependencies.class.getName() + ".mappingOutput";
    private static final String MAPPING_RESOURCE = "META-INF/micronaut-graphql-tools/type-mappings.properties";
    private static final Set<String> COMPILE_SCOPES = Set.of("compile", "provided", "system");

    private MavenDependencies() {
    }

    /**
     * Registers the current generated mapping root after generation wrote its mapping file.
     *
     * @param project the project that generated
     * @param root    the generated resource root
     */
    static void registerMappingOutput(MavenProject project, Path root) {
        Path mappingFile = root.resolve(MAPPING_RESOURCE);
        if (!Files.isRegularFile(mappingFile)) {
            return;
        }
        Set<Path> roots = new LinkedHashSet<>(mappingRoots(project));
        roots.add(root.toAbsolutePath().normalize());
        project.setContextValue(MAPPING_OUTPUT_CONTEXT_KEY, roots.stream().map(Path::toString).toList());
    }

    /**
     * Resolves compile class path files and substitutes registered resource roots for the matching main artifacts in the reactor.
     * Maven does not expose an uncompiled reactor module's output directory as an artifact before that module reaches {@code compile}.
     *
     * @param project  the project
     * @param session  the Maven session
     * @param resolver the dependency resolver
     * @return the files of the compile class path
     * @throws DependencyResolutionException when a dependency cannot be resolved
     */
    static List<Path> resolve(MavenProject project, MavenSession session, ProjectDependenciesResolver resolver)
            throws DependencyResolutionException {
        if (project.getDependencies().isEmpty()
                && (project.getDependencyArtifacts() == null || project.getDependencyArtifacts().isEmpty())) {
            return List.of();
        }
        Map<ArtifactKey, ReactorArtifact> reactorArtifacts = reactorArtifacts(session);
        DependencyFilter resolutionFilter = (node, parents) -> {
            Dependency dependency = node.getDependency();
            if (dependency == null) {
                return true;
            }
            if (!isCompileClasspath(dependency)) {
                return false;
            }
            Artifact artifact = dependency.getArtifact();
            return hasExplicitLocalPath(artifact) || !reactorArtifacts.containsKey(ArtifactKey.of(artifact));
        };
        DependencyResolutionResult result = resolver.resolve(new DefaultDependencyResolutionRequest(project, session.getRepositorySession())
                .setResolutionFilter(resolutionFilter));

        Set<Path> paths = new TreeSet<>(Comparator.comparing(Path::toString));
        for (Dependency dependency : result.getResolvedDependencies()) {
            Artifact artifact = dependency.getArtifact();
            if (isCompileClasspath(dependency)
                    && (hasExplicitLocalPath(artifact) || !reactorArtifacts.containsKey(ArtifactKey.of(artifact)))) {
                Path file = pathOf(artifact);
                if (file != null) {
                    paths.add(file);
                }
            }
        }
        addReactorArtifacts(result.getDependencyGraph(), reactorArtifacts, paths, session);
        return List.copyOf(paths);
    }

    private static Map<ArtifactKey, ReactorArtifact> reactorArtifacts(MavenSession session) {
        Map<ArtifactKey, ReactorArtifact> artifacts = new HashMap<>();
        for (MavenProject reactorProject : session.getProjects()) {
            Artifact artifact = RepositoryUtils.toArtifact(reactorProject.getArtifact());
            List<Path> currentRoots = mappingRoots(reactorProject).stream()
                    .filter(root -> Files.isRegularFile(root.resolve(MAPPING_RESOURCE)))
                    .toList();
            // Maven copies resource directories in project order; the last generated mapping file wins when several executions publish.
            Path mappingRoot = currentRoots.isEmpty() ? null : currentRoots.get(currentRoots.size() - 1);
            artifacts.put(ArtifactKey.of(artifact), new ReactorArtifact(mappingRoot));
        }
        return artifacts;
    }

    private static List<Path> mappingRoots(MavenProject project) {
        Object value = project.getContextValue(MAPPING_OUTPUT_CONTEXT_KEY);
        if (!(value instanceof Collection<?> roots)) {
            return List.of();
        }
        List<Path> paths = new ArrayList<>();
        for (Object root : roots) {
            if (root instanceof Path path) {
                paths.add(path);
            } else if (root instanceof String path) {
                paths.add(Path.of(path));
            }
        }
        return List.copyOf(paths);
    }

    private static void addReactorArtifacts(DependencyNode root, Map<ArtifactKey, ReactorArtifact> reactorArtifacts, Set<Path> paths,
                                            MavenSession session) {
        if (root == null) {
            return;
        }
        Dependency dependency = root.getDependency();
        if (dependency != null && isCompileClasspath(dependency) && !hasExplicitLocalPath(dependency.getArtifact())) {
            ReactorArtifact reactor = reactorArtifacts.get(ArtifactKey.of(dependency.getArtifact()));
            if (reactor != null) {
                if (reactor.mappingRoot() != null) {
                    paths.add(reactor.mappingRoot());
                } else {
                    Path file = availableArtifact(session, dependency.getArtifact());
                    if (file != null) {
                        paths.add(file);
                    }
                }
            }
        }
        root.getChildren().forEach(child -> addReactorArtifacts(child, reactorArtifacts, paths, session));
    }

    private static boolean isCompileClasspath(Dependency dependency) {
        Artifact artifact = dependency.getArtifact();
        return dependency.getScope() != null && COMPILE_SCOPES.contains(dependency.getScope())
                && Boolean.parseBoolean(artifact.getProperty(ArtifactProperties.CONSTITUTES_BUILD_PATH, "false"));
    }

    private static boolean hasExplicitLocalPath(Artifact artifact) {
        String localPath = artifact.getProperty(ArtifactProperties.LOCAL_PATH, null);
        return localPath != null && !localPath.isBlank();
    }

    /** Delegates reactor availability to Maven's reader, including forked lifecycle project lookup. */
    private static Path availableArtifact(MavenSession session, Artifact artifact) {
        WorkspaceReader workspaceReader = session.getRepositorySession().getWorkspaceReader();
        if (workspaceReader == null) {
            return null;
        }
        File file = workspaceReader.findArtifact(artifact);
        return file == null ? null : file.toPath().toAbsolutePath().normalize();
    }

    private static Path pathOf(Artifact artifact) {
        return artifact.getFile() == null ? null : artifact.getFile().toPath().toAbsolutePath().normalize();
    }

    private record ArtifactKey(String groupId, String artifactId, String version, String extension, String classifier) {

        static ArtifactKey of(Artifact artifact) {
            return new ArtifactKey(artifact.getGroupId(), artifact.getArtifactId(), artifact.getVersion(), artifact.getExtension(), artifact.getClassifier());
        }
    }

    private record ReactorArtifact(Path mappingRoot) {
    }
}

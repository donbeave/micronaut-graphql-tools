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
package io.micronaut.graphql.tools.corpus

import groovy.json.JsonOutput
import groovy.transform.CompileStatic

import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.ConcurrentHashMap
import java.util.stream.Stream

/**
 * Runs the cases of a {@link Corpus}: compiles one language of a case in process, twice (the checks off, which is what is
 * started, and the checks on, which is what a build does), starts the first through the {@link RuntimeBinder}, and asserts, per
 * case and language:
 *
 * <ol>
 *   <li>the compilation with {@code checks=false} succeeds, whatever the case: the escape hatch compiles a failing case clean;</li>
 *   <li>the startup verdict equals {@code expected/runtime.txt} (code, coordinate and schema location);</li>
 *   <li>an optional {@code execution.graphql} result equals {@code expected/execution.json};</li>
 *   <li>each optional {@code message-contains} fragment occurs in the startup failure message;</li>
 *   <li>the binding manifest of a bound startup equals {@code expected/manifest.txt}, where there is one;</li>
 *   <li>where the {@link CompileTimeBinder} is available (Java and Groovy): the compilation with the checks on reports exactly the
 *   findings of {@code expected/compile.txt}, as errors that fail it and warnings that do not;</li>
 *   <li>soundness: every compile error is a startup finding with the same code and coordinate; only the documented exceptions to
 *   the soundness rule ({@code corpus-soundness-exceptions.txt}) excuse one;</li>
 *   <li>completeness: a startup finding of a per-class code that the compile side misses is listed in
 *   {@code corpus-divergences.txt}. Both rules are {@link Parity}; they are also asserted on the recorded expectations,
 *   so they hold for a language that has no compile-time backend yet (Kotlin).</li>
 * </ol>
 *
 * <p>Orphan and stale files, an unsorted or malformed expectation and the divergence ceiling are reported by
 * {@link Corpus#getProblems()}. With {@code update} the runner rewrites the expected files instead of comparing, and the
 * diff of the pull request is the review ({@code ./gradlew :micronaut-graphql-tools-processor:corpusUpdate}).</p>
 */
@CompileStatic
final class CorpusRunner {

    final Corpus corpus
    final Binder runtimeBinder
    final CompileTimeBinder compileTimeBinder
    final boolean update
    /** wall time per case and language, in milliseconds */
    final Map<String, Long> timings = new ConcurrentHashMap<>()
    private final Map<Language, CaseCompiler> compilers

    CorpusRunner(Corpus corpus, List<CaseCompiler> compilers, Binder runtimeBinder = new RuntimeBinder(),
                 CompileTimeBinder compileTimeBinder = NoCompileTimeBinder.INSTANCE, boolean update = false) {
        this.corpus = corpus
        this.runtimeBinder = runtimeBinder
        this.compileTimeBinder = compileTimeBinder
        this.update = update
        this.compilers = compilers.collectEntries { [(it.language): it] } as Map<Language, CaseCompiler>
    }

    /** @return the languages this runner compiles in process */
    Set<Language> languages() {
        return compilers.keySet()
    }

    /** @return each case with each language this runner compiles: the units to run */
    List<List<Object>> units() {
        String only = CorpusFixtures.only()
        return corpus.units().findAll {
            compilers.containsKey((Language) it[1]) && (only == null || ((CorpusCase) it[0]).name ==~ only)
        }
    }

    /**
     * Runs one case in one language.
     *
     * @throws AssertionError listing every violated assertion
     */
    void run(CorpusCase corpusCase, Language language) {
        if (update) {
            validateUpdateInputs(corpusCase, language)
        }
        long start = System.nanoTime()
        Path work = Files.createTempDirectory('corpus-' + corpusCase.name.replace('/', '-') + '-' + language.dir + '-')
        try {
            CaseCompiler compiler = compilers.get(language)
            CompiledCase compiled = compiler.compile(corpusCase, work.resolve('unchecked'))
            if (!compiled.success) {
                // the first of the two compilations: the escape hatch (checks=false) must compile every case, failing or not
                throw new AssertionError("${label(corpusCase, language)}: the sources do not compile with the checks off (checks=false):\n  ${compiled.errors.join('\n  ')}".toString())
            }
            BindRequest request = new BindRequest(corpusCase, language, compiler, compiled, work)
            Verdict runtime = runtimeBinder.bind(request)
            Verdict compile = compileTimeBinder.bind(request)
            if (update) {
                List<String> missingMessage = missingMessageFragments(corpusCase, runtime)
                if (!missingMessage.empty) {
                    String actual = runtime.startupMessage == null ? '(no startup message)' : runtime.startupMessage
                    throw new AssertionError(("${label(corpusCase, language)}: ${runtimeBinder.name} startup message does not contain required text:\n" +
                            "  - missing: ${missingMessage.join(' | ')}\n  - actual: ${actual}").toString())
                }
                boolean hasExecutionQuery = corpusCase.executionQuery != null
                if (hasExecutionQuery && !runtime.bound) {
                    throw new AssertionError("cannot update expected/${CorpusCase.EXECUTION_RESULT} because the startup does not bind".toString())
                }
                if (hasExecutionQuery && runtime.executionResult == null) {
                    throw new AssertionError("cannot update expected/${CorpusCase.EXECUTION_RESULT} because no execution result was returned".toString())
                }
                String executionJson = null
                if (hasExecutionQuery) {
                    try {
                        ExecutionExpectation.SerializedResult result = ExecutionExpectation.serialize(runtime.executionResult)
                        executionJson = result.json + '\n'
                    } catch (IllegalArgumentException e) {
                        throw new AssertionError("cannot update expected/${CorpusCase.EXECUTION_RESULT} because the generated result is not valid JSON: ${e.message}".toString(), e)
                    }
                }
                CorpusCase fresh = CorpusCase.load(corpus.root, corpusCase.dir)
                if (hasExecutionQuery) {
                    validateExecutionDestinations(fresh, language)
                }
                write(fresh, corpusCase, language, 'runtime.txt', runtime.lines().join('\n') + '\n')
                if (hasExecutionQuery) {
                    write(fresh, corpusCase, language, CorpusCase.EXECUTION_RESULT, executionJson)
                }
                if (recorded(fresh, language, 'manifest.txt')) {
                    if (runtime.bound && runtime.manifest != null) {
                        write(fresh, corpusCase, language, 'manifest.txt', runtime.manifest)
                    } else if (!runtime.bound) {
                        removeFailedManifest(fresh, language)
                    }
                }
                if (compile.available && compilers.get(language).compileVerdictFile(corpusCase) == 'compile.txt') {
                    write(fresh, corpusCase, language, 'compile.txt', compile.lines().join('\n') + '\n')
                }
                return
            }
            List<String> failures = compare(corpusCase, language, runtime, compile)
            if (!failures.empty) {
                throw new AssertionError("${label(corpusCase, language)}:\n  ${failures.join('\n  ')}".toString())
            }
        } finally {
            timings.put(label(corpusCase, language), (System.nanoTime() - start).intdiv(1_000_000))
            work.toFile().deleteDir()
        }
    }

    List<String> compare(CorpusCase corpusCase, Language language, Verdict runtime, Verdict compile) {
        List<String> failures = []
        Verdict expectedRuntime = corpusCase.expectedVerdict(language, 'runtime.txt')
        if (expectedRuntime.lines() != runtime.lines()) {
            failures.add("${runtimeBinder.name} verdict differs from expected/runtime.txt:\n${diff(expectedRuntime.lines(), runtime.lines())}".toString())
        }
        if (corpusCase.messageContains != null) {
            List<String> missingMessage = missingMessageFragments(corpusCase, runtime)
            if (!missingMessage.empty) {
                String actual = runtime.startupMessage == null ? '(no startup message)' : runtime.startupMessage
                failures.add(("${runtimeBinder.name} startup message does not contain required text:\n" +
                        "    - missing: ${missingMessage.join(' | ')}\n    - actual: ${actual}").toString())
            }
        }
        String expectedManifest = corpusCase.expected(language, 'manifest.txt')
        if (expectedManifest != null) {
            if (!runtime.bound) {
                failures.add('expected/manifest.txt is recorded but the startup does not bind')
            } else if (runtime.manifest == null) {
                failures.add('expected/manifest.txt is recorded but the case does not record a manifest (manifest.enabled is off)')
            } else if (expectedManifest != runtime.manifest) {
                failures.add("the binding manifest differs from expected/manifest.txt:\n${diff(expectedManifest.readLines(), runtime.manifest.readLines())}".toString())
            }
        }
        ExecutionExpectation execution = corpusCase.execution(language)
        if (corpusCase.executionQuery != null) {
            if (execution == null) {
                failures.add("${CorpusCase.EXPECTED}/${CorpusCase.EXECUTION_RESULT} is missing or invalid".toString())
            } else if (!runtime.bound) {
                failures.add("expected/${CorpusCase.EXECUTION_RESULT} is recorded but the startup does not bind".toString())
            } else {
                ExecutionExpectation.SerializedResult actualResult = null
                String actualJson
                if (runtime.executionResult == null) {
                    actualJson = '(no execution result)'
                } else {
                    try {
                        actualResult = ExecutionExpectation.serialize(runtime.executionResult)
                        actualJson = actualResult.json
                    } catch (IllegalArgumentException e) {
                        actualJson = "(not valid JSON: ${e.message})".toString()
                    }
                }
                if (actualResult == null || !execution.matches(actualResult)) {
                    String expectedJson = JsonOutput.toJson(execution.expectedResult)
                    failures.add(("GraphQL execution result differs from expected/${CorpusCase.EXECUTION_RESULT}:\n" +
                            "    - expected: ${expectedJson}\n    + actual:   ${actualJson}").toString())
                }
            }
        }
        String compileFile = compilers.get(language).compileVerdictFile(corpusCase)
        Verdict expectedCompile = corpusCase.expectedVerdict(language, compileFile)
        if (compile.available) {
            if (expectedCompile == null) {
                failures.add("the compile-time backend is available but expected/${compileFile} is not recorded".toString())
            } else if (expectedCompile.lines() != compile.lines()) {
                failures.add("${compileTimeBinder.name} verdict differs from expected/${compileFile}:\n${diff(expectedCompile.lines(), compile.lines())}".toString())
            }
            failures.addAll(Parity.check(corpusCase.name, language, runtime, compile, corpus.divergences, Parity.relaxedCodes(corpusCase.config), corpus.exceptions, corpusCase.checksOff()))
        }
        return failures
    }

    private static List<String> missingMessageFragments(CorpusCase corpusCase, Verdict runtime) {
        if (corpusCase.messageContains == null) {
            return []
        }
        return corpusCase.messageContains.findAll { String fragment ->
            runtime.startupMessage == null || !runtime.startupMessage.contains(fragment)
        }
    }

    private static void validateUpdateInputs(CorpusCase corpusCase, Language language) {
        if (corpusCase.messageContains != null && corpusCase.messageContains.empty) {
            throw new AssertionError("${label(corpusCase, language)}: ${CorpusCase.PROPERTIES}: ${CorpusCase.MESSAGE_CONTAINS} must contain at least one nonempty line".toString())
        }
        boolean hasExecutionQuery = corpusCase.executionQuery != null
        boolean hasExecutionResult = corpusCase.hasBaseExpected(CorpusCase.EXECUTION_RESULT) ||
                corpusCase.languages().any { Language candidate -> corpusCase.hasOwnExpected(candidate, CorpusCase.EXECUTION_RESULT) }
        if (hasExecutionResult && !hasExecutionQuery) {
            throw new AssertionError("cannot update expected/${CorpusCase.EXECUTION_RESULT} because ${CorpusCase.EXECUTION_QUERY} is missing".toString())
        }
        if (hasExecutionQuery && corpusCase.executionQuery.trim().empty) {
            throw new AssertionError("cannot update expected/${CorpusCase.EXECUTION_RESULT} because ${CorpusCase.EXECUTION_QUERY} is empty".toString())
        }
    }

    private static void validateExecutionDestinations(CorpusCase corpusCase, Language language) {
        String file = CorpusCase.EXECUTION_RESULT
        List<Path> destinations = [corpusCase.expectedPath(null, file)]
        corpusCase.languages().each { Language candidate ->
            Path destination = corpusCase.expectedPath(candidate, file)
            if (!destinations.contains(destination)) {
                destinations.add(destination)
            }
        }
        Path expectedRoot = corpusCase.dir.resolve(CorpusCase.EXPECTED)
        destinations.each { Path destination ->
            String relative = corpusCase.dir.relativize(destination).toString().replace(File.separatorChar, '/' as char)
            if (Files.isDirectory(destination)) {
                throw new AssertionError("${label(corpusCase, language)}: cannot update ${CorpusCase.EXPECTED}/${file} because destination ${relative} is a directory".toString())
            }
            if (Files.exists(destination) && !Files.isRegularFile(destination)) {
                throw new AssertionError("${label(corpusCase, language)}: cannot update ${CorpusCase.EXPECTED}/${file} because destination ${relative} is not a regular file".toString())
            }
            Path parent = destination.parent
            while (parent != null && parent.startsWith(expectedRoot)) {
                if (Files.exists(parent) && !Files.isDirectory(parent)) {
                    String parentRelative = corpusCase.dir.relativize(parent).toString().replace(File.separatorChar, '/' as char)
                    throw new AssertionError("${label(corpusCase, language)}: cannot update ${CorpusCase.EXPECTED}/${file} because destination parent ${parentRelative} is not a directory".toString())
                }
                if (parent.equals(expectedRoot)) {
                    break
                }
                parent = parent.parent
            }
        }
    }

    /** Removes the failed language's manifest while retaining the base expectation for every other inheritor. */
    private static void removeFailedManifest(CorpusCase corpusCase, Language language) {
        String file = 'manifest.txt'
        Path base = corpusCase.expectedPath(null, file)
        if (Files.isRegularFile(base)) {
            String shared = Files.readString(base, StandardCharsets.UTF_8)
            corpusCase.languages().findAll { Language candidate ->
                candidate != language && !corpusCase.hasOwnExpected(candidate, file)
            }.each { Language inheritor ->
                Path own = corpusCase.expectedPath(inheritor, file)
                Files.createDirectories(own.parent)
                Files.writeString(own, shared, StandardCharsets.UTF_8)
            }
            Files.deleteIfExists(base)
        }
        deleteExpectedOverride(corpusCase, language, file)
    }

    private static boolean validExecutionResult(CorpusCase corpusCase, String json) {
        try {
            ExecutionExpectation.parse(corpusCase.executionQuery, json)
            return true
        } catch (IllegalArgumentException ignored) {
            return false
        }
    }

    /** The timings, one line per case and language, slowest first. */
    String report() {
        return timings.entrySet().sort { -it.value }.collect { String.format('%6d ms  %s', it.value, it.key) }.join('\n') + '\n'
    }

    private static boolean recorded(CorpusCase c, Language language, String file) {
        return c.hasOwnExpected(language, file) || c.hasBaseExpected(file)
    }

    /**
     * Writes using the ownership present at the start of the update: existing overrides stay when they differ from base,
     * the first language inheriting base refreshes it, and any language repairs a missing base or invalid execution result.
     */
    private void write(CorpusCase c, CorpusCase initial, Language language, String file, String text) {
        Path base = c.expectedPath(null, file)
        Path own = c.expectedPath(language, file)
        boolean hasBase = c.hasBaseExpected(file)
        String oldBase = hasBase ? c.baseExpectedText(file) : null
        Language sharedWriter = initial.languages().find { Language candidate -> !initial.hasOwnExpected(candidate, file) }
        boolean invalidExecutionBase = hasBase && file == CorpusCase.EXECUTION_RESULT && !validExecutionResult(c, oldBase)
        if (invalidExecutionBase && sharedWriter == null) {
            Files.delete(base)
            hasBase = false
            oldBase = null
            invalidExecutionBase = false
        }
        boolean repairBase = language == sharedWriter && (invalidExecutionBase || (!hasBase && !c.hasOwnExpected(language, file)))
        if (hasBase && !repairBase && c.hasOwnExpected(language, file)) {
            if (sameExpected(file, oldBase, text)) {
                deleteExpectedOverride(c, language, file)
            } else {
                Files.writeString(own, text, StandardCharsets.UTF_8)
            }
            return
        }
        if (repairBase || language == sharedWriter && hasBase) {
            // Keep the old result for every other language that currently inherits the base. A later update removes or
            // refreshes its override after that language has been recomputed.
            if (hasBase) {
                c.languages().findAll { it != language && !c.hasOwnExpected(it, file) }.each { Language skipped ->
                    if (!sameExpected(file, oldBase, text) && (file != CorpusCase.EXECUTION_RESULT || validExecutionResult(c, oldBase))) {
                        Path skippedPath = c.expectedPath(skipped, file)
                        Files.createDirectories(skippedPath.parent)
                        Files.writeString(skippedPath, oldBase, StandardCharsets.UTF_8)
                    }
                }
            }
            Files.createDirectories(base.parent)
            Files.writeString(base, text, StandardCharsets.UTF_8)
            deleteEquivalentOverrides(c, file, text)
            return
        }
        if (!hasBase) {
            Files.createDirectories(own.parent)
            Files.writeString(own, text, StandardCharsets.UTF_8)
            return
        }
        if (sameExpected(file, oldBase, text)) {
            deleteExpectedOverride(c, language, file)
        } else {
            Files.createDirectories(own.parent)
            Files.writeString(own, text, StandardCharsets.UTF_8)
        }
    }

    private static boolean sameExpected(String file, String left, String right) {
        if (left == null || right == null) {
            return false
        }
        return file == CorpusCase.EXECUTION_RESULT ? ExecutionExpectation.sameJsonObject(left, right) : left == right
    }

    /** A refreshed base makes any equal language override redundant, even if that language was updated earlier. */
    private static void deleteEquivalentOverrides(CorpusCase c, String file, String text) {
        c.languages().each { Language language ->
            Path own = c.expectedPath(language, file)
            if (!Files.isRegularFile(own)) {
                return
            }
            String existing = c.ownExpectedText(language, file)
            if (existing == null) {
                return
            }
            boolean equivalent
            try {
                equivalent = sameExpected(file, existing, text)
            } catch (IllegalArgumentException ignored) {
                // Keep malformed language-specific data for its own update to repair; another language must not erase it.
                return
            }
            if (equivalent) {
                deleteExpectedOverride(c, language, file)
            }
        }
    }

    private static void deleteExpectedOverride(CorpusCase c, Language language, String file) {
        Path own = c.expectedPath(language, file)
        Files.deleteIfExists(own)
        if (Files.isDirectory(own.parent)) {
            boolean empty
            try (Stream<Path> children = Files.list(own.parent)) {
                empty = !children.findAny().isPresent()
            }
            if (empty) {
                Files.delete(own.parent)
            }
        }
    }

    private static String label(CorpusCase c, Language language) {
        return "${c.name} [${language.dir}]".toString()
    }

    private static String diff(List<String> expected, List<String> actual) {
        List<String> lines = []
        expected.findAll { !actual.contains(it) }.each { lines.add("    - expected: ${it}".toString()) }
        actual.findAll { !expected.contains(it) }.each { lines.add("    + actual:   ${it}".toString()) }
        return lines.empty ? '    (same lines, different order)' : lines.join('\n')
    }

}

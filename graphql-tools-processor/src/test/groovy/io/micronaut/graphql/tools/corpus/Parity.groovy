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

import groovy.transform.CompileStatic
import graphql.language.InputObjectTypeDefinition
import graphql.language.InterfaceTypeDefinition
import graphql.language.ListType
import graphql.language.NonNullType
import graphql.language.ObjectTypeDefinition
import graphql.language.Type
import graphql.language.TypeDefinition
import graphql.language.TypeName
import io.micronaut.graphql.tools.binding.BindingCode
import io.micronaut.graphql.tools.binding.internal.schema.SchemaModel
import io.micronaut.graphql.tools.binding.internal.schema.SchemaSources
import io.micronaut.graphql.tools.binding.internal.schema.TypeExtensions

import java.nio.file.Files

/**
 * The parity rules between the compile-time and the startup verdict of one case, at the default severities.
 *
 * <ul>
 *   <li><b>Soundness.</b> Every compile error is also a startup finding with the same code and coordinate. It fails outright:
 *   a false compile error is a bug. Only the documented soundness exceptions excuse an error ({@link SoundnessExceptions}: one line
 *   per case and finding, with one of the documented reasons, the startup failing or binding differently on purpose). A compile-time
 *   warning is not an error and is outside the rule, and so is an error of the options ({@link #COMPILE_ONLY_CODES}).</li>
 *   <li><b>Completeness.</b> A startup finding of a per-class code ({@link #PER_CLASS_CODES}) that the compile side
 *   does not report, as an error or as a warning, is a gap, and fails unless {@code corpus-divergences.txt} lists it. A startup finding of any other
 *   code (whole-program: field not bound, reachability, ambiguity, the dictionary) is not a gap: the compile side
 *   cannot see it.</li>
 * </ul>
 *
 * <p>The set of per-class codes is the design of the compile-time checks: the five check codes of the parity set and the
 * per-class failures. It is read from the code registry (#237): the codes that run at compile time, without the codes that exist
 * only there.</p>
 */
@CompileStatic
final class Parity {

    static final Set<String> PER_CLASS_CODES = BindingCode.values()
            .findAll { it.isCompileTime() && !it.getCode().startsWith('processor-') && it != BindingCode.SCHEMA_INVALID
                    && it != BindingCode.SCHEMA_DEFINITION_NOT_PROVIDED }
            *.getCode() as Set<String>

    /**
     * The codes of the options of the visitor and of its environment (no schema directory, an unknown option): the startup has no
     * such option, so these errors are outside the soundness rule (an internal error of the visitor is not: it stays a violation), and a case that shows one records {@code ok} at startup.
     */
    static final Set<String> COMPILE_ONLY_CODES = BindingCode.values().findAll { it.getCode().startsWith('processor-') && it != BindingCode.PROCESSOR_INTERNAL_ERROR }*.getCode() as Set<String>

    private Parity() {
    }

    /**
     * @param name       the case, for the messages
     * @param language   the language
     * @param runtime    the startup verdict
     * @param compile    the compile-time verdict; {@code null} if none is recorded (read as: reports nothing)
     * @param divergences the known gaps
     * @param relaxed    the codes that the case relaxes at startup, which the compile-time check cannot (see {@link #relaxedCodes})
     * @param exceptions the documented exceptions to soundness
     * @param checksOff  whether the case compiles with {@code checks=false}, which excuses every completeness gap
     * @return the violations, empty if the two verdicts are in parity
     */
    static List<String> check(String name, Language language, Verdict runtime, Verdict compile, Divergences divergences,
                              Set<String> relaxed = [] as Set<String>, SoundnessExceptions exceptions = SoundnessExceptions.NONE,
                              boolean checksOff = false, CorpusCase corpusCase = null) {
        List<String> violations = []
        Set<String> runtimeKeys = runtime.keys()
        Set<String> compileKeys = compile == null ? [] as Set<String> : compile.keys()
        SchemaModel schema = null
        boolean hasCoordinateMismatch = compile != null && runtime.findings.any { Finding finding ->
            finding.code == BindingCode.CLASS_NOT_INTROSPECTED.getCode() &&
                    compile.findings.any { Finding candidate -> candidate.code == finding.code && candidate.coordinate != finding.coordinate }
        }
        if (hasCoordinateMismatch && corpusCase != null) {
            schema = inputUseSchema(corpusCase)
        }
        // a code that the case relaxes at startup is outside the rule: the compile error cannot be relaxed
        (compile == null ? [] : compile.errors).findAll {
            !(it.code in relaxed) && !(it.code in COMPILE_ONLY_CODES) && !runtimeKeys.contains(it.key())
                    && !inputUseEquivalent(it, runtime.findings, schema) && !exceptions.covers(name, language, it)
        }.collect { it.key() }.sort().each {
            violations.add("soundness: the compile side reports '${it}' but the startup does not (a false compile error)".toString())
        }
        // checks=false asks for no checks: what the startup finds then is not a gap of the compile side
        runtime.findings.findAll { !checksOff && it.code in PER_CLASS_CODES && !compileKeys.contains(it.key()) }.each { Finding f ->
            if (!inputUseEquivalent(f, compile == null ? [] : compile.findings, schema) && !divergences.covers(name, language, f)) {
                violations.add("completeness: the startup reports '${f.key()}' but the compile side does not, and it is not in ${Corpus.DIVERGENCES}".toString())
            }
        }
        return violations
    }

    /**
     * @return the codes that the case relaxes at startup: the strict checks for {@code strict=false}, and the code of each
     * {@code checks.<code>} that is {@code warn} or {@code ignore}
     */
    static Set<String> relaxedCodes(Map<String, String> config) {
        String prefix = 'micronaut.graphql.tools.checks.'
        Set<String> codes = [] as Set<String>
        config.each { String key, String value ->
            if (key == 'micronaut.graphql.tools.strict' && value.trim().equalsIgnoreCase('false')) {
                codes.addAll(BindingCode.values().findAll { it.isCheck() }*.getCode())
            } else if (key.startsWith(prefix) && value.trim().toLowerCase() in ['warn', 'ignore']) {
                codes.add(key.substring(prefix.length()))
            }
        }
        return codes
    }

    /** @return the violations of the recorded expectations of every case and language */
    static List<String> checkExpected(Corpus corpus) {
        List<String> result = []
        corpus.cases.each { CorpusCase c ->
            c.languages().each { Language language ->
                Verdict runtime
                Verdict compile
                try {
                    runtime = c.expectedVerdict(language, 'runtime.txt')
                    compile = c.expectedVerdict(language, 'compile.txt')
                } catch (IllegalArgumentException ignored) {
                    return // malformed: reported with the problems of the case
                }
                if (runtime == null) {
                    return
                }
                check(c.name, language, runtime, compile, corpus.divergences, relaxedCodes(c.config), corpus.exceptions,
                        c.checksOff(), c)
                        .each { result.add("${c.name} [${language.dir}]: ${it}".toString()) }
            }
        }
        return result
    }

    static boolean inputUseEquivalent(Finding finding, Collection<Finding> counterparts, SchemaModel schema) {
        if (schema == null || finding.code != BindingCode.CLASS_NOT_INTROSPECTED.getCode()) {
            return false
        }
        return counterparts.any { Finding candidate ->
            candidate.code == finding.code && (candidate.coordinate in inputUseCoordinates(schema, finding.coordinate)
                    || finding.coordinate in inputUseCoordinates(schema, candidate.coordinate))
        }
    }

    private static Set<String> inputUseCoordinates(SchemaModel schema, String inputType) {
        if (inputType == null || !(schema.registry().getType(inputType).orElse(null) instanceof InputObjectTypeDefinition)) {
            return [] as Set<String>
        }
        Set<String> coordinates = new TreeSet<>()
        schema.registry().types().values().each { TypeDefinition<?> definition ->
            List<graphql.language.FieldDefinition> fields = definition instanceof ObjectTypeDefinition
                    ? ((ObjectTypeDefinition) definition).fieldDefinitions
                    : definition instanceof InterfaceTypeDefinition ? ((InterfaceTypeDefinition) definition).fieldDefinitions : []
            if (definition instanceof InputObjectTypeDefinition) {
                ((InputObjectTypeDefinition) definition).inputValueDefinitions.each { inputField ->
                    if (reachesInputType(inputField.type, inputType, schema, new HashSet<String>())) {
                        coordinates.add(definition.name + '.' + inputField.name)
                    }
                }
            }
            fields.each { graphql.language.FieldDefinition field ->
                boolean uses = field.inputValueDefinitions.any { argument ->
                    reachesInputType(argument.type, inputType, schema, new HashSet<String>())
                }
                if (uses) {
                    coordinates.add(definition.name + '.' + field.name)
                }
            }
        }
        return coordinates
    }

    private static boolean reachesInputType(Type<?> type, String target, SchemaModel schema, Set<String> visited) {
        if (type instanceof NonNullType) {
            return reachesInputType(((NonNullType) type).type, target, schema, visited)
        }
        if (type instanceof ListType) {
            return reachesInputType(((ListType) type).type, target, schema, visited)
        }
        if (!(type instanceof TypeName)) {
            return false
        }
        String name = ((TypeName) type).name
        if (name == target) {
            return true
        }
        if (!visited.add(name)) {
            return false
        }
        TypeDefinition<?> definition = schema.registry().getType(name).orElse(null)
        return definition instanceof InputObjectTypeDefinition &&
                ((InputObjectTypeDefinition) definition).inputValueDefinitions.any { field ->
                    reachesInputType(field.type, target, schema, visited)
                }
    }

    private static SchemaModel inputUseSchema(CorpusCase corpusCase) {
        try {
            List<SchemaSources.Source> sources = corpusCase.schemaFiles().collect { path ->
                new SchemaSources.Source(corpusCase.dir.relativize(path).toString().replace(File.separator, '/'),
                        Files.readString(path))
            }
            SchemaSources.Loaded loaded = SchemaSources.load(sources)
            SchemaSources.addImplicitRoots(loaded.registry())
            return SchemaModel.load(TypeExtensions.merge(loaded.registry())).orElse(null)
        } catch (RuntimeException ignored) {
            return null
        }
    }

}

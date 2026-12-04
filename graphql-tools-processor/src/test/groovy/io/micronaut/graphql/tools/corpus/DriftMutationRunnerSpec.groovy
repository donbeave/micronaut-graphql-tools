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

import spock.lang.Specification

import java.nio.file.Files
import java.nio.file.Path

class DriftMutationRunnerSpec extends Specification {

    void "a list wrapping change names its field in the startup diagnostic"() {
        given:
        CorpusCase base = new Corpus(CorpusFixtures.root()).byName('precedence/interface-explicit-coordinate')
        Mutant mutant = SchemaMutator.mutants(DriftMutationRunner.schemaFiles(base), 89L).find { Mutant candidate ->
            candidate.kind == 'change-list-wrapping' && candidate.coordinate == 'Query.sections'
        }
        assert mutant != null
        JavaCaseCompiler compiler = new JavaCaseCompiler()
        Path temporary = Files.createTempDirectory('list-wrapping-diagnostic-')
        Path work = temporary.resolve('work')
        CompiledCase compiled = compiler.compile(base, work.resolve('base'))
        assert compiled.success : compiled.errors.join('\n')
        Map<String, Object> baseline = new RuntimeBinder().start(new BindRequest(base, Language.JAVA, compiler, compiled, work.resolve('baseline')))
        assert ((List<List<String>>) baseline.get('findings')).empty
        assert DriftMutationRunner.hasReturnContract((String) baseline.get('manifest'), mutant)
        CorpusCase changed = DriftMutationRunner.mutate(base, mutant, temporary.resolve('mutated'))
        BindRequest request = new BindRequest(changed, Language.JAVA, compiler, compiled, work.resolve('startup'))

        when:
        Map<String, Object> runtime = new RuntimeBinder().start(request)
        List<List<String>> findings = (List<List<String>>) runtime.get('findings')
        String message = (String) runtime.get('message')

        then:
        findings.collect { it[0] + ' ' + it[1] } == ['incorrect-class-mapping Query.sections']
        message.contains('GraphQL coordinate: Query.sections')
        message.contains('Mapped class: example.Query')
        message.contains('Mapped method: sections()')

        cleanup:
        temporary?.toFile()?.deleteDir()
    }

    void "baseline manifest identifies claimed and valueless fields without return contracts"() {
        given:
        Corpus corpus = new Corpus(CorpusFixtures.root())
        Path temporary = Files.createTempDirectory('return-contract-manifest-')

        when:
        String valueless = startupManifest(corpus.byName('bound/single-value-rxjava2'), temporary.resolve('valueless'))
        String claimed = startupManifest(corpus.byName('bound/claimed-fields'), temporary.resolve('claimed'))
        CorpusCase valuelessCase = corpus.byName('bound/single-value-rxjava2')
        CorpusCase claimedCase = corpus.byName('bound/claimed-fields')
        Map<String, String> valuelessFiles = DriftMutationRunner.schemaFiles(valuelessCase)
        Map<String, String> claimedFiles = DriftMutationRunner.schemaFiles(claimedCase)
        Mutant doneList = SchemaMutator.mutants(valuelessFiles, 89L).find { it.kind == 'change-list-wrapping' && it.coordinate == 'Query.done' }
        Mutant doneScalar = SchemaMutator.mutants(valuelessFiles, 89L).find { it.kind == 'retype-scalar' && it.coordinate == 'Query.done' }
        Mutant versionList = SchemaMutator.mutants(claimedFiles, 89L).find { it.kind == 'change-list-wrapping' && it.coordinate == 'Query.version' }
        Mutant versionScalar = SchemaMutator.mutants(claimedFiles, 89L).find { it.kind == 'retype-scalar' && it.coordinate == 'Query.version' }

        then:
        valueless.readLines().any { it.startsWith('Query.done:') && it.endsWith(' ; java.lang.Void') }
        claimed.readLines().any { it.startsWith('Query.version: String -> claimed ; ') }
        !DriftMutationRunner.hasReturnContract(valueless, doneList)
        !DriftMutationRunner.hasReturnContract(valueless, doneScalar)
        !DriftMutationRunner.hasReturnContract(claimed, versionList)
        !DriftMutationRunner.hasReturnContract(claimed, versionScalar)
        DriftMutationRunner.hasReturnContract(valueless, new Mutant('rename-field', true, 'Query.done', ['Query.done'], [:]))

        cleanup:
        temporary?.toFile()?.deleteDir()
    }

    private static String startupManifest(CorpusCase corpusCase, Path work) {
        JavaCaseCompiler compiler = new JavaCaseCompiler()
        CompiledCase compiled = compiler.compile(corpusCase, work.resolve('compiled'))
        if (!compiled.success) {
            throw new AssertionError("${corpusCase.name}: ${compiled.errors.join('\\n')}".toString())
        }
        Map<String, Object> runtime = new RuntimeBinder().start(
                new BindRequest(corpusCase, Language.JAVA, compiler, compiled, work.resolve('startup')))
        if (!((List<List<String>>) runtime.get('findings')).empty || runtime.get('manifest') == null) {
            throw new AssertionError("${corpusCase.name}: the unchanged case does not bind with a manifest".toString())
        }
        return (String) runtime.get('manifest')
    }

}

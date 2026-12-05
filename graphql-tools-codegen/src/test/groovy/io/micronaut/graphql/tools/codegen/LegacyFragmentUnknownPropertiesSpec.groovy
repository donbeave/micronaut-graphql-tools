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
package io.micronaut.graphql.tools.codegen

import spock.lang.Shared
import spock.lang.Specification

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

/**
 * Fragment records and every record below them tolerate fields selected outside the fragment when Micronaut Serialization rejects unknown
 * properties.
 */
class LegacyFragmentUnknownPropertiesSpec extends Specification {

    static final Path FIXTURE = Paths.get(LegacyFragmentUnknownPropertiesSpec.getResource('/schema/client-legacy-fragment-unknown-properties').toURI())

    @Shared List<GeneratedFile> files
    @Shared ClientCompilation.Result compiled
    @Shared Path work

    def setupSpec() {
        def options = Options.builder().mode(Mode.CLIENT).packageName('com.example').clientStyle(ClientStyle.APOLLO_LEGACY).build()
        def generated = GraphQLCodeGenerator.builder().withOutputDirectory(Paths.get('build/unused')).withOptions(options)
                .withSchemaDirectory(FIXTURE).build().generate()
        assert generated.diagnostics().findAll { it.severity() == Diagnostic.Severity.ERROR }.isEmpty()
        assert generated.diagnostics().findAll { it.severity() == Diagnostic.Severity.WARNING }.isEmpty()
        files = generated.files()
        work = Files.createTempDirectory('legacy-fragment-unknown-properties')
        compiled = ClientCompilation.checked(work, files, [:], FIXTURE)
        assert compiled.success: compiled.toString()
    }

    def cleanupSpec() {
        work?.toFile()?.deleteDir()
    }

    def "strict deserialization reads fragment descendants and fields selected by the plain record"() {
        given:
        def loader = compiled.isolated()
        def previous = Thread.currentThread().contextClassLoader
        Thread.currentThread().contextClassLoader = loader
        def application = loader.loadClass('io.micronaut.context.ApplicationContext')
        def context = application.builder().classLoader(loader)
                .properties(['micronaut.serde.deserialization.ignore-unknown': false]).start()
        def configuration = context.getBean(loader.loadClass('io.micronaut.serde.config.DeserializationConfiguration'))
        assert !configuration.isIgnoreUnknown()
        def mapper = context.getBean(loader.loadClass('io.micronaut.serde.ObjectMapper'))
        def operation = loader.loadClass('com.example.model.StrictFragmentDecodeQuery')
        def dataArgument = operation.getField('DATA').get(null)
        def response = '''{"book":{"__typename":"Book","id":"b1","sellers":[{"__typename":"Seller","name":"Ada","price":7}],
            "issue":{"__typename":"GoodIssue","message":"invalid value","code":"INVALID"}}}'''
        def responseWithUnknown = response.replace('"id":"b1","sellers"', '"id":"b1","unexpected":true,"sellers"')
        assert responseWithUnknown != response

        when:
        def data = mapper.readValue(response, dataArgument)
        def book = data.book()

        then:
        book.sellers()[0].price() == 7
        book.issue().code() == 'INVALID'
        book.fragments().bookDetails().id() == 'b1'
        book.fragments().bookDetails().sellers()[0].name() == 'Ada'
        book.fragments().bookDetails().issue().message() == 'invalid value'

        when:
        mapper.readValue(responseWithUnknown, dataArgument)

        then:
        def error = thrown(Exception)
        error.message.contains('Unknown property [unexpected]')

        cleanup:
        context?.close()
        Thread.currentThread().contextClassLoader = previous
        loader?.close()
    }
}

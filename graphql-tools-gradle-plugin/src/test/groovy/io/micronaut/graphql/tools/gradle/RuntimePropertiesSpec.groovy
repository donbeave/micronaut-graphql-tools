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
package io.micronaut.graphql.tools.gradle

import spock.lang.Specification

class RuntimePropertiesSpec extends Specification {

    def "only Micronaut application properties reach the application JVM"() {
        given:
        Properties daemon = new Properties()
        daemon.setProperty('micronaut.environments', 'prod')
        daemon.setProperty('micronaut.application.name', 'demo')
        daemon.setProperty('io.micronaut.publishing.password', 'secret')
        daemon.setProperty('signing.key', 'secret')
        daemon.setProperty('org.gradle.jvmargs', '-Xmx1g')
        daemon.setProperty('user.name', 'builder')

        expect:
        RuntimeProperties.from(daemon) == [
                'micronaut.application.name': 'demo',
                'micronaut.environments'    : 'prod',
        ]
    }
}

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
package example.library

import io.micronaut.core.beans.BeanIntrospector
import spock.lang.Specification

// Why the generator does not write Groovy records: what micronaut-inject-groovy builds for one. The result decides the default model form.
class GroovyRecordIntrospectionSpec extends Specification {

    def 'Micronaut writes an introspection for a Groovy record that has no constructor argument'() {
        given:
        def introspection = BeanIntrospector.SHARED.getIntrospection(Snapshot)

        expect:
        introspection.beanProperties*.name as Set == ['id', 'title'] as Set
        introspection.constructorArguments.length == 0
    }

    def 'the introspection of a Groovy record reads a component through a getter that the record does not have'() {
        given:
        def introspection = BeanIntrospector.SHARED.getIntrospection(Snapshot)
        def record = new Snapshot('s1', 'Engines')

        expect:
        record.id() == 's1'
        !Snapshot.methods.any { it.name == 'getId' }

        when:
        introspection.getRequiredProperty('id', String).get(record)

        then:
        thrown(NoSuchMethodError)
    }
}

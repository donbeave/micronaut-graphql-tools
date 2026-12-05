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
package example.guards

import example.guards.model.Both
import example.guards.model.Deep
import example.guards.model.Direct
import example.guards.model.Impl
import example.guards.model.Plain
import io.micronaut.core.beans.BeanIntrospection
import io.micronaut.security.annotation.Secured
import spock.lang.Specification
import spock.lang.Unroll

class InterfaceGuardsSpec extends Specification {

    @Unroll
    def 'the property #property of #type carries the guards #expected'() {
        expect:
        BeanIntrospection.getIntrospection(type).getRequiredProperty(property, String).annotationMetadata
                .stringValues(Secured) as List == expected

        where:
        type   | property | expected
        Impl   | 'token'  | ['ADMIN']
        Direct | 'token'  | ['ADMIN']
        Direct | 'xAxis'  | ['ADMIN']
        Plain  | 'token'  | []
        Both   | 'token'  | ['ADMIN']
        Both   | 'owner'  | ['STAFF']
        Deep   | 'secret' | ['ADMIN']
    }
}

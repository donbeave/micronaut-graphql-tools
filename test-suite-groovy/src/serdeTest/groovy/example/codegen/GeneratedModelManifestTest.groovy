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
package example.codegen

import io.micronaut.core.beans.BeanIntrospection
import io.micronaut.core.beans.BeanIntrospector
import spock.lang.Specification

/**
 * The manifest of the generated models: each type of the two generated clients with its components, read from the introspections that
 * Micronaut Serialization builds at compile time. The three example suites compile the same generated Java sources, so they share one golden
 * file, and the text is the same on the JVM and in a native image.
 */
class GeneratedModelManifestTest extends Specification {

    def 'the manifest of the generated models equals the shared golden file'() {
        given:
        List<String> lines = BeanIntrospector.SHARED.findIntrospections { it.beanType.name.startsWith('example.codegen.') }
                .sort { it.beanType.name }
                .collect { line(it) }
        String golden = getClass().getResourceAsStream('/generated-model-manifest.txt').getText('UTF-8')

        expect:
        lines.join('\n') + '\n' == golden
    }

    private static String line(BeanIntrospection<?> introspection) {
        if (introspection.beanType.enum) {
            return introspection.beanType.name + ' ' + introspection.beanType.enumConstants.collect { it.toString() }.join(', ')
        }
        introspection.beanType.name + '(' +
                introspection.beanProperties.collect { it.name + ':' + it.asArgument().getTypeString(true) }.join(', ') + ')'
    }

}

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
package example.eager

import graphql.schema.idl.SchemaParser
import graphql.schema.idl.TypeDefinitionRegistry
import io.micronaut.context.annotation.Bean
import io.micronaut.context.annotation.Factory
import io.micronaut.context.annotation.Replaces
import io.micronaut.context.annotation.Requires
import io.micronaut.context.env.Environment
import io.micronaut.core.io.ResourceResolver
import jakarta.inject.Singleton
import java.io.BufferedReader
import java.io.InputStreamReader

@Factory
@Requires(env = [ReturnTypeContractFactory.ENVIRONMENT])
class ReturnTypeContractFactory {

    @Bean
    @Singleton
    @Replaces(TypeDefinitionRegistry::class)
    fun typeDefinitionRegistry(resourceResolver: ResourceResolver, environment: Environment): TypeDefinitionRegistry {
        val testCase = environment.getProperty(CASE_PROPERTY, String::class.java).orElseThrow()
        require(testCase in setOf("list-mismatch", "scalar-mismatch", "scalar-match")) {
            "Unknown return type contract test case."
        }
        val listType = if (testCase == "list-mismatch") "Error!" else "[Error!]!"
        val scalarType = if (testCase == "scalar-mismatch") "String!" else "Int!"
        val extension = "extend type Query { listMismatch: $listType scalarMismatch: $scalarType scalarMatch: Int! }"

        val parser = SchemaParser()
        val registry = TypeDefinitionRegistry()
        registry.merge(parser.parse(BufferedReader(InputStreamReader(
            resourceResolver.getResourceAsStream("classpath:schema.graphqls").orElseThrow()
        ))))
        registry.merge(parser.parse(extension))
        return registry
    }

    companion object {
        const val ENVIRONMENT = "return-type-contract"
        const val CASE_PROPERTY = "test.return-type-contract.case"
    }
}

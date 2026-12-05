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

import graphql.GraphQL
import graphql.schema.GraphQLSchema
import io.micronaut.context.ApplicationContext
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

// The guard of a suspend root resolver method that implements a generated contract holds under the selected processor (#1219).
class SecuredSuspendRootTest {

    @Test
    fun anAnonymousRequestForASecuredSuspendRootFieldIsRejected() = assertRejected("rootAdmin")

    // The implementation class carries JvmSuppressWildcards, so its Continuation parameter is not the one of the contract stub under kapt
    @Test
    fun anAnonymousRequestForASuspendRootFieldOfAnImplementationWithSuppressedWildcardsIsRejected() = assertRejected("suppressedAdmin")

    private fun assertRejected(field: String) {
        ApplicationContext.run().use { context ->
            val graphQL = GraphQL.newGraphQL(context.getBean(GraphQLSchema::class.java)).build()
            val result = graphQL.execute("{ $field }")
            assertNull(result.getData<Map<String, Any?>>()?.get(field))
            assertEquals(listOf("UNAUTHENTICATED"), result.errors.map { it.extensions["code"] })
        }
    }
}

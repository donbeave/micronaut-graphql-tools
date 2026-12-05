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
package example.guard

import example.guard.resolver.RootAdminQueryResolver
import example.guard.resolver.SuppressedAdminQueryResolver
import jakarta.inject.Singleton

// Implements a generated contract whose method carries a Secured annotation: the guard is read from the contract, as for any resolver

@Singleton
class RootAdminQuery : RootAdminQueryResolver {
    override suspend fun rootAdmin(): String = "root-admin"
}

// A class-level JvmSuppressWildcards changes the Continuation parameter that the kapt stub of its suspend method has; the guard still holds

@Singleton
@JvmSuppressWildcards
class SuppressedAdminQuery : SuppressedAdminQueryResolver {
    override suspend fun suppressedAdmin(): String = "suppressed-admin"
}

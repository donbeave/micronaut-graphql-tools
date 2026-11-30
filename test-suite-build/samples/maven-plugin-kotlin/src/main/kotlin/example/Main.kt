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
package example

import example.api.model.Color
import example.api.model.Folder
import example.api.model.Product
import example.api.model.SearchResult
import example.api.names.QueryNames

object Main {

    fun greeting(): String = QueryNames.HELLO + ":" + Color.RED

    // tag::use[]
    fun describe(result: SearchResult): String = when (result) {
        is Product -> "product ${result.name} ${result.tags}"
        is Folder -> "folder ${result.title}"
    }

    fun describeAll(): List<String> =
        listOf(describe(Product("1", "pen", null, listOf("office"))), describe(Folder("2", "stationery")))
    // end::use[]
}

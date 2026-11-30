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
import groovy.transform.CompileStatic

@CompileStatic
final class Main {

    private Main() {
    }

    static String greeting() {
        QueryNames.HELLO + ':' + Color.RED
    }

    // tag::use[]
    static String describe(SearchResult result) {
        if (result instanceof Product) {
            return 'product ' + result.name + ' ' + result.tags
        }
        'folder ' + ((Folder) result).title
    }

    static List<String> describeAll() {
        [describe(new Product('1', 'pen', null, ['office'])), describe(new Folder('2', 'stationery'))]
    }
    // end::use[]
}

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
package example.client

import groovy.transform.CompileStatic
import io.micronaut.http.HttpRequest
import io.micronaut.http.MutableHttpResponse
import io.micronaut.http.annotation.ResponseFilter
import io.micronaut.http.annotation.ServerFilter
import io.micronaut.http.cookie.Cookie

/**
 * A server filter in front of the GraphQL endpoint of the application: it sets a session cookie on the response to a call that names a
 * tenant, as a login of a real service would, so that a test can see a session of the client send the cookie back.
 */
// tag::cookie-filter[]
@CompileStatic
@ServerFilter('/graphql')
class TenantCookieFilter {

    @ResponseFilter
    void setCookie(HttpRequest<?> request, MutableHttpResponse<?> response) {
        if (request.headers.contains('X-Tenant')) {
            response.cookie(Cookie.of('sid', 'abc').path('/'))
        }
    }
}
// end::cookie-filter[]

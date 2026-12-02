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
package example.diagnostics

import example.client.AttemptTimeline
import io.micronaut.http.HttpResponse
import io.micronaut.http.MutableHttpRequest
import io.micronaut.http.annotation.ClientFilter
import io.micronaut.http.annotation.RequestFilter
import io.micronaut.http.annotation.ResponseFilter

/**
 * Records the calls of the `example` service on the client side, next to the server side of [AttemptTimeline], so that a call
 * that never completes shows whether the request left the client and whether a response or a failure came back. The event
 * "sending" comes before the connection is taken from the pool, so it does not prove that the request was written.
 */
@ClientFilter(serviceId = ["example"])
class ClientTimeline(private val timeline: AttemptTimeline) {

    @RequestFilter
    fun sending(request: MutableHttpRequest<*>) {
        timeline.client("sending ${request.methodName} ${request.path}")
    }

    @ResponseFilter
    fun received(response: HttpResponse<*>?, failure: Throwable?) {
        timeline.client("finished status=${response?.status?.code} failure=${failure?.let { it.javaClass.simpleName + ": " + it.message }}")
    }
}

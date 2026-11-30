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

import io.micronaut.http.HttpRequest
import io.micronaut.http.HttpResponse
import io.micronaut.http.annotation.RequestFilter
import io.micronaut.http.annotation.ResponseFilter
import io.micronaut.http.annotation.ServerFilter
import org.opentest4j.AssertionFailedError
import java.util.concurrent.ConcurrentLinkedQueue

/**
 * Records every request and response of the GraphQL endpoint with its time and thread, so that a failed test explains itself:
 * [diagnose] rethrows a failure with the timeline of the attempts, the time the test took and the state of the event loop and
 * executor threads.
 */
@ServerFilter("/graphql")
class AttemptTimeline {

    private val events = ConcurrentLinkedQueue<String>()

    @Volatile
    private var started = System.nanoTime()

    @RequestFilter
    fun request(request: HttpRequest<*>) {
        events.add("${stamp()} server received ${request.methodName} ${request.path}")
    }

    @ResponseFilter
    fun response(response: HttpResponse<*>) {
        events.add("${stamp()} server answered ${response.status.code}")
    }

    inline fun <T> diagnose(test: String, body: () -> T): T {
        begin()
        try {
            return body()
        } catch (failure: Throwable) {
            throw failed(test, failure)
        }
    }

    fun begin() {
        events.clear()
        started = System.nanoTime()
    }

    fun failed(test: String, failure: Throwable): AssertionFailedError =
        AssertionFailedError(
            "$test failed after ${elapsed()} ms on ${Thread.currentThread().name}: $failure\nserver timeline:\n${events.joinToString("\n")}\nthreads:\n${threads()}",
            failure
        )

    private fun stamp() = "%6d ms [%s]".format(elapsed(), Thread.currentThread().name)

    private fun elapsed() = (System.nanoTime() - started) / 1_000_000

    private fun threads() = Thread.getAllStackTraces().entries
        .filter { it.key.name.matches(Regex(".*(EventLoop|executor|Test worker|scheduled|Dispatcher|pool).*")) }
        .map { e -> "${e.key.name} ${e.key.state} " + e.value.take(4).joinToString(" < ") }
        .sorted()
        .joinToString("\n")
}

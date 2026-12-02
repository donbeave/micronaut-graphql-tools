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
import java.util.concurrent.atomic.AtomicReference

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

    /**
     * Runs the body on the calling thread. A coroutine that waits for a Micronaut call cannot be cancelled, so a deadline inside
     * the body never fires; this watchdog thread takes the report when the deadline passes and interrupts the calling thread.
     */
    inline fun <T> diagnose(test: String, body: () -> T): T {
        begin(test)
        val caller = Thread.currentThread()
        val stuck = AtomicReference<String?>()
        val watchdog = Thread {
            try {
                Thread.sleep(DEADLINE_MILLIS)
                stuck.set("the call did not finish in $DEADLINE_MILLIS ms\n" + report())
                caller.interrupt()
            } catch (_: InterruptedException) {
            }
        }
        watchdog.isDaemon = true
        watchdog.start()
        try {
            return body()
        } catch (failure: Throwable) {
            throw failed(test, failure, stuck.get())
        } finally {
            watchdog.interrupt()
            watchdog.join()
            Thread.interrupted()
        }
    }

    fun begin(test: String) {
        events.add("${stamp()} ===== $test starts, later events of an earlier test stay in this report =====")
        started = System.nanoTime()
    }

    fun failed(test: String, failure: Throwable, atDeadline: String? = null): AssertionFailedError =
        AssertionFailedError("$test failed after ${elapsed()} ms on ${Thread.currentThread().name}: $failure\n${atDeadline ?: report()}", failure)

    fun client(event: String) {
        events.add("${stamp()} client $event")
    }

    fun report(): String = "server timeline:\n${events.joinToString("\n")}\nthreads:\n${threads()}"

    private fun stamp() = "%6d ms [%s]".format(elapsed(), Thread.currentThread().name)

    private fun elapsed() = (System.nanoTime() - started) / 1_000_000

    private fun threads() = Thread.getAllStackTraces().entries
        .filter { THREADS.containsMatchIn(it.key.name) }
        .map { e -> "${e.key.name} ${e.key.state} " + e.value.take(14).joinToString(" < ") }
        .sorted()
        .joinToString("\n")

    companion object {
        const val DEADLINE_MILLIS = 60_000L
        private val THREADS = Regex("eventloop|executor|test worker|scheduled|dispatcher|pool", RegexOption.IGNORE_CASE)
    }
}

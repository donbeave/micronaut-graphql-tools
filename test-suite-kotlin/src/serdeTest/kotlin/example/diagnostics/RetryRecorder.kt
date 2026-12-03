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
import example.client.ServiceClient
import io.micronaut.retry.event.RetryEventListener
import io.micronaut.retry.event.RetryEvent
import jakarta.inject.Singleton

/**
 * Records every retry that the retry interceptor schedules, so that the timeline of a call shows whether a failed attempt led to
 * a retry.
 */
@Singleton
class RetryRecorder(private val timeline: AttemptTimeline) : RetryEventListener {

    override fun onApplicationEvent(event: RetryEvent) {
        if (!ServiceClient::class.java.isAssignableFrom(event.source.declaringType)) {
            return
        }
        timeline.client("retry scheduled after ${event.throwable?.javaClass?.simpleName}: ${event.throwable?.message}")
    }
}

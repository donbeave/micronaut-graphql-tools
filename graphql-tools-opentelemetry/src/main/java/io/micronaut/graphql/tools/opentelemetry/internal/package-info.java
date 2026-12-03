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
/**
 * The implementation of the OpenTelemetry module: the request span observer, the selection of the fields that get a span and the
 * wrapper that traces them, the client span attribute filter, the propagated context element, and the tracing configuration.
 *
 * <p><b>Audience.</b> Internal. Not API.</p>
 */
@Internal
package io.micronaut.graphql.tools.opentelemetry.internal;

import io.micronaut.core.annotation.Internal;

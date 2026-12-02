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
package io.micronaut.graphql.tools.client;

import io.micronaut.core.annotation.Nullable;

import java.time.Instant;
import java.util.List;

/**
 * A {@link GraphQLHttpClient} with a cookie session. It stores the cookies that the responses of its calls set, sends them on its
 * next calls, and sends its fixed headers on every call. Start one with {@link GraphQLHttpClient#newSession()}.
 *
 * <p>The session belongs to the code that started it, and that code decides how long it lives. Two sessions of one client share
 * nothing, and the client itself never keeps a cookie. A cookie is sent to the client id of the session only: its {@code Domain} is
 * ignored and never rewritten. A cookie is matched by name and path, replaced by a response that sets the same name and path, removed
 * by one that expires it ({@code Max-Age} of zero or less, or an {@code Expires} in the past), and dropped once its expiry has
 * passed. A cookie is sent when its path is a prefix of the path of the endpoint, by the rules of RFC 6265.</p>
 *
 * <p>A session can start with cookies that the caller gives, see {@link GraphQLHttpClient#newSession(List)}. They are matched, replaced,
 * expired and sent like the cookies of a response, and no other session sees them.</p>
 *
 * <p>A session is thread safe. Calls that run at the same time each send the cookies that were stored when they started.
 * {@link #newSession()} on a session starts a new, independent session of the same client.</p>
 *
 * @since 1.0.0
 */
public interface GraphQLSession extends GraphQLHttpClient {

    /**
     * Returns the cookies that the session holds, the expired ones left out. A cookie is sent only on a call whose endpoint path is under its path.
     *
     * @return a snapshot of the cookies
     */
    List<Cookie> getCookies();

    /**
     * Forgets every cookie of the session; the fixed headers stay.
     */
    void clearCookies();

    /**
     * A cookie that a session keeps.
     *
     * @param name    the name
     * @param value   the value
     * @param path    the path that a request path must be under, {@code /} when the response gave none
     * @param expires the instant after which the cookie is dropped, or {@code null} for a cookie that lasts as long as the session
     */
    record Cookie(String name, String value, String path, @Nullable Instant expires) {

        /**
         * Creates a cookie for the whole endpoint that lasts as long as the session.
         *
         * @param name  the name
         * @param value the value
         * @return the cookie, with the path {@code /} and no expiry
         */
        public static Cookie of(String name, String value) {
            return new Cookie(name, value, "/", null);
        }

        /**
         * Creates a cookie for a path that lasts as long as the session.
         *
         * @param name  the name
         * @param value the value
         * @param path  the path that a request path must be under
         * @return the cookie, with no expiry
         */
        public static Cookie of(String name, String value, String path) {
            return new Cookie(name, value, path, null);
        }

        /**
         * Returns a copy of this cookie that is dropped once the instant has passed.
         *
         * @param instant the instant after which the cookie is dropped
         * @return the copy
         */
        public Cookie expiringAt(Instant instant) {
            return new Cookie(name, value, path, instant);
        }
    }
}

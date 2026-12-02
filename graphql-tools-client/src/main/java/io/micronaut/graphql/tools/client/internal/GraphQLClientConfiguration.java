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
package io.micronaut.graphql.tools.client.internal;

import io.micronaut.context.annotation.ConfigurationProperties;
import io.micronaut.core.annotation.Internal;

import java.time.Duration;

/**
 * The configuration of the client, under {@value #PREFIX}.
 */
@Internal
@ConfigurationProperties(GraphQLClientConfiguration.PREFIX)
public class GraphQLClientConfiguration {

    /** The prefix of the keys of the client. */
    public static final String PREFIX = "micronaut.graphql.tools.client";

    /** The prefix of the keys of the subscriptions. */
    public static final String SUBSCRIPTIONS_PREFIX = PREFIX + "." + Subscriptions.NAME;

    private VersionCheck versionCheck = VersionCheck.WARN;

    /**
     * @return what the startup does when the version of the generator that wrote the code differs from the version of the client
     */
    public VersionCheck getVersionCheck() {
        return versionCheck;
    }

    /**
     * Sets what the startup does when the version of the generator that wrote the code differs from the version of the client.
     * Default: {@code WARN}.
     *
     * @param versionCheck {@code OFF} to skip the check, {@code WARN} to log it once, {@code FAIL} to stop the startup
     */
    public void setVersionCheck(VersionCheck versionCheck) {
        this.versionCheck = versionCheck;
    }

    /**
     * The configuration of the subscriptions, under {@value #SUBSCRIPTIONS_PREFIX}.
     */
    @Internal
    @ConfigurationProperties(Subscriptions.NAME)
    public static class Subscriptions {

        /** The name of this group of keys under {@link GraphQLClientConfiguration#PREFIX}. */
        public static final String NAME = "subscriptions";

        /** The default of {@link #getConnectionAckTimeout()}. */
        public static final Duration DEFAULT_CONNECTION_ACK_TIMEOUT = Duration.ofSeconds(10);

        private Duration connectionAckTimeout = DEFAULT_CONNECTION_ACK_TIMEOUT;

        /**
         * @return how long a subscription waits for {@code connection_ack} after it sent {@code connection_init}
         */
        public Duration getConnectionAckTimeout() {
            return connectionAckTimeout;
        }

        /**
         * Sets how long a subscription waits for {@code connection_ack} after it sent {@code connection_init}; when it passes, the
         * subscription fails with a {@code GraphQLConnectionTimeoutException}. Default: 10 seconds.
         *
         * @param connectionAckTimeout the timeout, positive
         */
        public void setConnectionAckTimeout(Duration connectionAckTimeout) {
            this.connectionAckTimeout = connectionAckTimeout;
        }
    }

    /**
     * What the startup does with a generator version that is not the one of the client.
     */
    public enum VersionCheck {
        /** Does not read the version file. */
        OFF,
        /** Logs the difference once. */
        WARN,
        /** Stops the startup with a message that names both versions. */
        FAIL
    }
}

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

/**
 * The configuration of the client, under {@value #PREFIX}.
 */
@Internal
@ConfigurationProperties(GraphQLClientConfiguration.PREFIX)
public class GraphQLClientConfiguration {

    /** The prefix of the keys of the client. */
    public static final String PREFIX = "micronaut.graphql.tools.client";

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

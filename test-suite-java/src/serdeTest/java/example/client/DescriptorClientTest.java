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
package example.client;

import io.micronaut.core.annotation.Nullable;
import io.micronaut.core.type.Argument;
import io.micronaut.graphql.tools.client.GraphQLHttpClient;
import io.micronaut.graphql.tools.client.GraphQLResponse;
import io.micronaut.graphql.tools.client.OperationDescriptor;
import io.micronaut.graphql.tools.client.OperationType;
import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.runtime.server.EmbeddedServer;
import io.micronaut.serde.ObjectMapper;
import io.micronaut.serde.annotation.Serdeable;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@MicronautTest
class DescriptorClientTest {

    @Serdeable
    record Profile(String username, String fullName) {
    }

    @Serdeable
    record SignedUp(String username, String firstName, String lastName) {
    }

    @Serdeable
    record SignUpPayload(@Nullable SignedUp data) {
    }

    @Serdeable
    record SignUpInput(String username, String password, String firstName, String lastName) {
    }

    @Serdeable
    record SearchProfileVariables(String contains) {
    }

    @Serdeable
    record SignUpVariables(SignUpInput input) {
    }

    @Serdeable
    record ProfileAddedVariables() {
    }

    /** The request class that the generator writes for the query, with the same members. */
    static final class SearchProfile implements OperationDescriptor<SearchProfileVariables, List<Profile>> {
        static final String DOCUMENT = "query SearchProfile($contains:String!){searchProfile(contains:$contains){username fullName}}";
        static final Argument<List<Profile>> RESULT = Argument.listOf(Profile.class);

        private final SearchProfileVariables variables;

        SearchProfile(SearchProfileVariables variables) {
            this.variables = Objects.requireNonNull(variables, "variables");
        }

        @Override
        public SearchProfileVariables getVariables() {
            return variables;
        }

        @Override
        public String getName() {
            return "SearchProfile";
        }

        @Override
        public String getDocument() {
            return DOCUMENT;
        }

        @Override
        public String getHash() {
            return "0".repeat(64);
        }

        @Override
        public OperationType getKind() {
            return OperationType.QUERY;
        }

        @Override
        public Argument<List<Profile>> getResultType() {
            return RESULT;
        }

        @Override
        public @Nullable String getRootField() {
            return "searchProfile";
        }
    }

    /** The request class for the mutation. */
    static final class SignUp implements OperationDescriptor<SignUpVariables, SignUpPayload> {
        static final String DOCUMENT = "mutation SignUp($input:SignUpInput!){signUp(input:$input){data{username firstName lastName}}}";
        static final Argument<SignUpPayload> RESULT = Argument.of(SignUpPayload.class);

        private final SignUpVariables variables;

        SignUp(SignUpVariables variables) {
            this.variables = Objects.requireNonNull(variables, "variables");
        }

        @Override
        public SignUpVariables getVariables() {
            return variables;
        }

        @Override
        public String getName() {
            return "SignUp";
        }

        @Override
        public String getDocument() {
            return DOCUMENT;
        }

        @Override
        public String getHash() {
            return "1".repeat(64);
        }

        @Override
        public OperationType getKind() {
            return OperationType.MUTATION;
        }

        @Override
        public Argument<SignUpPayload> getResultType() {
            return RESULT;
        }

        @Override
        public @Nullable String getRootField() {
            return "signUp";
        }
    }

    /** The request class for a subscription: it is described and never sent by the client. */
    static final class ProfileAdded implements OperationDescriptor<ProfileAddedVariables, Profile> {
        static final Argument<Profile> RESULT = Argument.of(Profile.class);

        @Override
        public ProfileAddedVariables getVariables() {
            return new ProfileAddedVariables();
        }

        @Override
        public String getName() {
            return "ProfileAdded";
        }

        @Override
        public String getDocument() {
            return "subscription ProfileAdded{profileAdded{username fullName}}";
        }

        @Override
        public String getHash() {
            return "2".repeat(64);
        }

        @Override
        public OperationType getKind() {
            return OperationType.SUBSCRIPTION;
        }

        @Override
        public Argument<Profile> getResultType() {
            return RESULT;
        }

        @Override
        public @Nullable String getRootField() {
            return "profileAdded";
        }
    }

    @Inject
    @GraphQLClient("/")
    GraphQLHttpClient client;

    @Inject
    ObjectMapper mapper;

    @Inject
    EmbeddedServer server;

    @Test
    void aQueryDescriptorReturnsTheTypedDataAndTheEnvelope() {
        // tag::descriptor-query[]
        GraphQLResponse<List<Profile>> response = client.executeBlocking(new SearchProfile(new SearchProfileVariables("bob")));

        assertEquals(List.of(new Profile("bob", "Bob Di")), response.dataOrThrow());
        assertEquals(200, response.httpResponse().code());
        assertEquals(List.of(), response.errors());
        // end::descriptor-query[]
        assertEquals(Map.of(), response.extensions());
    }

    @Test
    void aMutationDescriptorSendsItsVariablesAsATypedObject() {
        // tag::descriptor-mutation[]
        GraphQLResponse<SignUpPayload> response = client.executeBlocking(
                new SignUp(new SignUpVariables(new SignUpInput("nora", "secret", "Nora", "Quill"))));

        assertEquals(new SignedUp("nora", "Nora", "Quill"), response.dataOrThrow().data());
        // end::descriptor-mutation[]
        assertEquals(200, response.httpResponse().code());
    }

    @Test
    void aSubscriptionDescriptorIsDescribedAndItsPayloadsAreDecoded() {
        // tag::descriptor-subscription[]
        OperationDescriptor<ProfileAddedVariables, Profile> subscription = new ProfileAdded();
        assertEquals(OperationType.SUBSCRIPTION, subscription.getKind());

        GraphQLResponse<Profile> payload = subscription.decodePayload(mapper,
                "{\"data\":{\"profileAdded\":{\"username\":\"ann\",\"fullName\":\"Ann Lee\"}}}");

        assertEquals(new Profile("ann", "Ann Lee"), payload.data());
        // end::descriptor-subscription[]
        assertThrows(IllegalArgumentException.class, () -> client.executeBlocking(subscription));
    }

    @Test
    void aTransportOfTheConsumerPostsTheDocumentAndDecodesWithTheDescriptor() throws IOException, InterruptedException {
        // tag::own-transport[]
        SearchProfile operation = new SearchProfile(new SearchProfileVariables("bob"));
        HttpRequest request = HttpRequest.newBuilder(URI.create(server.getURL() + "/graphql"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofByteArray(operation.encodeRequest(mapper)))
                .build();

        HttpResponse<String> reply = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        GraphQLResponse<List<Profile>> response = operation.decodeResponse(mapper, reply.body());

        assertEquals(List.of(new Profile("bob", "Bob Di")), response.dataOrThrow());
        // end::own-transport[]
        assertEquals(200, reply.statusCode());
        assertNull(response.httpResponse());
    }
}

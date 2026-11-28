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
package example.generated;

import example.generated.model.Address;
import example.generated.model.Contact;
import example.generated.model.ContactPatch;
import io.micronaut.context.annotation.Requires;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.input.ArgumentValue;
import jakarta.inject.Singleton;

/**
 * Resolvers that take the generated input records and report what they received.
 */
@Singleton
@GraphQLRootResolver
@Requires(env = GeneratedInputsFixtures.GENERATED_INPUTS)
public class GeneratedInputsResolver {

    public String describeContact(Contact input) {
        Address address = input.address();
        return "name=" + input.name() + " nickname=" + input.nickname() + " age=" + input.age() + " priority=" + input.priority()
                + " count=" + input.count() + " tags=" + input.tags()
                + " address=" + (address == null ? null : address.street() + "/" + presence(address.city()));
    }

    public boolean sameContact(Contact first, Contact second) {
        return first.equals(second) && first.hashCode() == second.hashCode();
    }

    public String patchContact(ContactPatch patch) {
        Address address = patch.address().asOptional().orElse(null);
        return "name=" + presence(patch.name()) + " nickname=" + presence(patch.nickname()) + " tags=" + presence(patch.tags())
                + " address=" + (patch.address().isOmitted() ? "omitted" : address == null ? "null" : address.street() + "/" + presence(address.city()))
                + " rank=" + patch.rank();
    }

    private static String presence(ArgumentValue<?> value) {
        if (value.isOmitted()) {
            return "omitted";
        }
        return value.isNull() ? "null" : String.valueOf(value.getRequired());
    }

}

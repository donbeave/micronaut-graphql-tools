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
package io.micronaut.graphql.tools.client.internal.serde;

import io.micronaut.core.annotation.Internal;
import io.micronaut.core.type.Argument;
import io.micronaut.graphql.tools.client.InputValue;
import io.micronaut.serde.Decoder;
import io.micronaut.serde.Deserializer;
import jakarta.inject.Singleton;

import java.io.IOException;

/**
 * Reads an {@link InputValue}: an absent record property is omitted, JSON {@code null} is explicit null, and any other value is
 * read with the deserializer of its type argument.
 */
@Internal
@Singleton
final class InputValueDeserializer implements Deserializer<InputValue<?>> {

    @Override
    public InputValue<?> deserialize(Decoder decoder, DecoderContext context, Argument<? super InputValue<?>> type) throws IOException {
        if (decoder.decodeNull()) {
            return InputValue.nullValue();
        }
        Argument<?> declared = type.getFirstTypeVariable().orElse(Argument.OBJECT_ARGUMENT);
        return InputValue.of(read(decoder, context, declared));
    }

    @Override
    public InputValue<?> deserializeNullable(Decoder decoder, DecoderContext context, Argument<? super InputValue<?>> type)
            throws IOException {
        return deserialize(decoder, context, type);
    }

    @Override
    public InputValue<?> getDefaultValue(DecoderContext context, Argument<? super InputValue<?>> type) {
        return InputValue.omitted();
    }

    @SuppressWarnings("unchecked")
    private static Object read(Decoder decoder, DecoderContext context, Argument<?> type) throws IOException {
        Deserializer<Object> found = (Deserializer<Object>) context.findDeserializer(type);
        Deserializer<Object> specific = found.createSpecific(context, (Argument<? super Object>) type);
        return specific.deserialize(decoder, context, (Argument<Object>) type);
    }
}

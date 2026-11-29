package com.example.codec;

import io.micronaut.graphql.tools.client.ScalarCodec;
import io.micronaut.serde.Decoder;
import io.micronaut.serde.Encoder;

import java.io.IOException;

public class RgbCodec extends ScalarCodec<Rgb> {

    public RgbCodec() {
        super(Rgb.class);
    }

    @Override
    protected void write(Encoder encoder, Rgb value) throws IOException {
        encoder.encodeString("rgb(" + value.value() + ")");
    }

    @Override
    protected Rgb read(Decoder decoder) throws IOException {
        String text = decoder.decodeString();
        if (!text.startsWith("rgb(") || !text.endsWith(")")) {
            throw new IOException("not an rgb value: " + text);
        }
        return new Rgb(Integer.parseInt(text.substring(4, text.length() - 1)));
    }
}

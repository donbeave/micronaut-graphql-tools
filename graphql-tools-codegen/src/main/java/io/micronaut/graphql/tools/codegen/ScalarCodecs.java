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
package io.micronaut.graphql.tools.codegen;

import io.micronaut.graphql.tools.codegen.ir.ScalarType;
import io.micronaut.sourcegen.javapoet.ClassName;
import io.micronaut.sourcegen.javapoet.CodeBlock;
import io.micronaut.sourcegen.javapoet.MethodSpec;
import io.micronaut.sourcegen.javapoet.ParameterizedTypeName;
import io.micronaut.sourcegen.javapoet.TypeSpec;

import javax.lang.model.element.Modifier;
import java.io.IOException;
import java.util.Map;

/**
 * The codec class of a custom scalar that has a wire form in client mode: a singleton that extends {@code ScalarCodec} of the client
 * module, and reads and writes the scalar as its wire form says. The conversions are the ones that {@link ScalarWireForm#supportedBy}
 * promises, so a combination that is not here cannot reach this class.
 */
final class ScalarCodecs {

    private static final ClassName SCALAR_CODEC = ClassName.get("io.micronaut.graphql.tools.client", "ScalarCodec");
    private static final ClassName ENCODER = ClassName.get("io.micronaut.serde", "Encoder");
    private static final ClassName DECODER = ClassName.get("io.micronaut.serde", "Decoder");
    private static final ClassName SINGLETON = ClassName.get("jakarta.inject", "Singleton");
    private static final ClassName FORMATTER = ClassName.get("java.time.format", "DateTimeFormatter");
    private static final String SAFE = "9007199254740991L";

    private static final Map<String, String> ISO_FORMATTERS = Map.of(
            "java.time.OffsetDateTime", "ISO_OFFSET_DATE_TIME",
            "java.time.ZonedDateTime", "ISO_ZONED_DATE_TIME",
            "java.time.LocalDateTime", "ISO_LOCAL_DATE_TIME",
            "java.time.LocalDate", "ISO_LOCAL_DATE",
            "java.time.LocalTime", "ISO_LOCAL_TIME",
            "java.time.OffsetTime", "ISO_OFFSET_TIME");

    private ScalarCodecs() {
    }

    static TypeSpec.Builder codec(ScalarType scalar, Options options) {
        ClassName type = ClassName.bestGuess(scalar.className());
        ScalarWireForm form = scalar.wire();
        TypeSpec.Builder spec = TypeSpec.classBuilder(scalar.codecName()).addModifiers(Modifier.PUBLIC, Modifier.FINAL);
        spec.addJavadoc("Reads and writes the scalar {@code $L} as $L: the class {@code $L} in the form {@code $L}.\n",
                scalar.names().sdlName(), describe(form), scalar.className(), form);
        JavaEmitter.generated(spec, options);
        spec.addAnnotation(SINGLETON);
        spec.superclass(ParameterizedTypeName.get(SCALAR_CODEC, type));
        spec.addMethod(MethodSpec.constructorBuilder().addModifiers(Modifier.PUBLIC).addStatement("super($T.class)", type).build());
        spec.addMethod(MethodSpec.methodBuilder("write").addAnnotation(Override.class).addModifiers(Modifier.PROTECTED)
                .addException(IOException.class)
                .addParameter(ENCODER, "encoder").addParameter(type, "value")
                .addCode(write(scalar.className(), form))
                .build());
        spec.addMethod(MethodSpec.methodBuilder("read").addAnnotation(Override.class).addModifiers(Modifier.PROTECTED)
                .addException(IOException.class)
                .returns(type).addParameter(DECODER, "decoder")
                .addCode(read(scalar.className(), form))
                .build());
        return spec;
    }

    private static String describe(ScalarWireForm form) {
        return switch (form) {
            case STRING -> "a JSON string";
            case NUMBER -> "a JSON number";
            case NUMBER_OR_STRING -> "a JSON number, or a JSON string when a JavaScript number cannot hold the value";
            case EPOCH_MILLIS -> "a JSON number of milliseconds";
            case EPOCH_SECONDS -> "a JSON number of seconds";
        };
    }

    private static CodeBlock write(String className, ScalarWireForm form) {
        CodeBlock.Builder code = CodeBlock.builder();
        switch (form) {
            case STRING -> {
                String formatter = ISO_FORMATTERS.get(className);
                if (formatter != null) {
                    code.addStatement("encoder.encodeString($T.$L.format(value))", FORMATTER, formatter);
                } else if (className.equals("java.math.BigDecimal")) {
                    code.addStatement("encoder.encodeString(value.toPlainString())");
                } else {
                    code.addStatement("encoder.encodeString(value.toString())");
                }
            }
            case NUMBER -> {
                switch (className) {
                    case "java.math.BigDecimal" -> code.addStatement("encoder.encodeBigDecimal(value)");
                    case "java.math.BigInteger" -> code.addStatement("encoder.encodeBigInteger(value)");
                    case "java.time.Year" -> code.addStatement("encoder.encodeLong(value.getValue())");
                    default -> code.addStatement("encoder.encodeLong(value)");
                }
            }
            case NUMBER_OR_STRING -> {
                if (className.equals("java.lang.Long")) {
                    code.beginControlFlow("if (value >= -$L && value <= $L)", SAFE, SAFE).addStatement("encoder.encodeLong(value)");
                } else {
                    code.beginControlFlow("if (value.bitLength() <= 53)").addStatement("encoder.encodeBigInteger(value)");
                }
                code.nextControlFlow("else").addStatement("encoder.encodeString(value.toString())").endControlFlow();
            }
            case EPOCH_MILLIS -> code.addStatement(className.equals("java.time.Instant")
                    ? "encoder.encodeLong(value.toEpochMilli())" : "encoder.encodeLong(value.toMillis())");
            case EPOCH_SECONDS -> code.addStatement(className.equals("java.time.Instant")
                    ? "encoder.encodeLong(value.getEpochSecond())" : "encoder.encodeLong(value.getSeconds())");
            default -> throw new IllegalArgumentException(form.name());
        }
        return code.build();
    }

    private static CodeBlock read(String className, ScalarWireForm form) {
        CodeBlock.Builder code = CodeBlock.builder();
        ClassName type = ClassName.bestGuess(className);
        switch (form) {
            case STRING, NUMBER, NUMBER_OR_STRING -> {
                switch (className) {
                    case "java.lang.Long" -> code.addStatement("return $T.valueOf(decoder.decodeString())", type);
                    case "java.math.BigDecimal", "java.math.BigInteger" -> code.addStatement("return new $T(decoder.decodeString())", type);
                    case "java.time.Year" -> {
                        if (form == ScalarWireForm.NUMBER) {
                            code.addStatement("return $T.of($T.parseInt(decoder.decodeString()))", type, Integer.class);
                        } else {
                            code.addStatement("return $T.parse(decoder.decodeString())", type);
                        }
                    }
                    default -> code.addStatement("return $T.parse(decoder.decodeString())", type);
                }
            }
            case EPOCH_MILLIS -> code.addStatement(className.equals("java.time.Instant")
                    ? "return $T.ofEpochMilli($T.parseLong(decoder.decodeString()))"
                    : "return $T.ofMillis($T.parseLong(decoder.decodeString()))", type, Long.class);
            case EPOCH_SECONDS -> code.addStatement(className.equals("java.time.Instant")
                    ? "return $T.ofEpochSecond($T.parseLong(decoder.decodeString()))"
                    : "return $T.ofSeconds($T.parseLong(decoder.decodeString()))", type, Long.class);
            default -> throw new IllegalArgumentException(form.name());
        }
        return code.build();
    }
}

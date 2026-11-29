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
package io.micronaut.graphql.tools.buildtools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The synthetic schema of the generation measurements: 1,000 types (the root {@code Query}, 849 object types, 100 input types and 50
 * enums) and 20,000 fields (20 on the root and on every object type, 30 on every input type). The output is a pure function of the
 * counts. An object type refers to the object type of half and a third of its index, so the references form a shallow tree.
 * The class has a {@code main} that writes the schema to the file named by its only argument.
 */
public final class SyntheticSchema {

    static final int OBJECTS = 849;
    static final int INPUTS = 100;
    static final int ENUMS = 50;
    static final int OBJECT_FIELDS = 20;
    static final int INPUT_FIELDS = 30;

    /** The object type that the one-field edit changes. */
    static final int EDITED = 400;

    private SyntheticSchema() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            throw new IllegalArgumentException("usage: <schema-file>");
        }
        Path file = Path.of(args[0]);
        Files.createDirectories(file.getParent());
        Files.writeString(file, schema());
    }

    static int typeCount() {
        return 1 + OBJECTS + INPUTS + ENUMS;
    }

    static int fieldCount() {
        return OBJECT_FIELDS + OBJECTS * OBJECT_FIELDS + INPUTS * INPUT_FIELDS;
    }

    static String schema() {
        StringBuilder sdl = new StringBuilder(1_000_000);
        sdl.append("type Query {\n");
        for (int k = 0; k < OBJECT_FIELDS; k++) {
            sdl.append("  t").append(k).append("(id: ID!): T").append(k * 37 % OBJECTS).append('\n');
        }
        sdl.append("}\n");
        for (int i = 0; i < ENUMS; i++) {
            sdl.append("enum E").append(i).append(" {\n  ALPHA\n  BETA\n  GAMMA\n}\n");
        }
        for (int i = 0; i < INPUTS; i++) {
            sdl.append("input In").append(i).append(" {\n");
            for (int k = 0; k < INPUT_FIELDS; k++) {
                sdl.append("  f").append(k).append(": ").append(inputType(i, k)).append('\n');
            }
            sdl.append("}\n");
        }
        for (int i = 0; i < OBJECTS; i++) {
            sdl.append("type T").append(i).append(" {\n  id: ID!\n");
            for (int k = 1; k < OBJECT_FIELDS; k++) {
                sdl.append("  f").append(k).append(": ").append(objectType(i, k)).append('\n');
            }
            sdl.append("}\n");
        }
        return sdl.toString();
    }

    private static String inputType(int i, int k) {
        return switch (k % 4) {
            case 0 -> "String";
            case 1 -> "Int";
            case 2 -> "E" + (i + k) % ENUMS;
            default -> "Boolean";
        };
    }

    private static String objectType(int i, int k) {
        return switch (k % 6) {
            case 0 -> "String";
            case 1 -> "Int";
            case 2 -> "Boolean";
            case 3 -> "E" + (i + k) % ENUMS;
            case 4 -> i == 0 ? "Float" : "T" + i / 2;
            default -> i == 0 ? "[String!]!" : "[T" + i / 3 + "!]!";
        };
    }
}

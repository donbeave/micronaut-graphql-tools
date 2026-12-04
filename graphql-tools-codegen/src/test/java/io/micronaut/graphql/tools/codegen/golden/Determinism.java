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
package io.micronaut.graphql.tools.codegen.golden;

import graphql.language.Argument;
import graphql.language.ArrayValue;
import graphql.language.BooleanValue;
import graphql.language.Comment;
import graphql.language.DescribedNode;
import graphql.language.Directive;
import graphql.language.Document;
import graphql.language.EnumValue;
import graphql.language.EnumValueDefinition;
import graphql.language.FieldDefinition;
import graphql.language.FloatValue;
import graphql.language.IntValue;
import graphql.language.InputValueDefinition;
import graphql.language.Node;
import graphql.language.NullValue;
import graphql.language.ObjectField;
import graphql.language.ObjectValue;
import graphql.language.SDLExtensionDefinition;
import graphql.language.StringValue;
import graphql.language.TypeDefinition;
import graphql.language.Value;
import graphql.language.VariableReference;
import graphql.parser.InvalidSyntaxException;
import graphql.parser.Parser;
import graphql.parser.ParserEnvironment;
import graphql.parser.ParserOptions;
import io.micronaut.graphql.tools.codegen.AnnotationTemplate;
import io.micronaut.graphql.tools.codegen.ClientStyle;
import io.micronaut.graphql.tools.codegen.GeneratedFile;
import io.micronaut.graphql.tools.codegen.Options;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Checks the determinism contract of generated files: the same bytes on every run and for every order of the schema files,
 * {@code \n} line endings, no generated timestamp and a {@code @Generated} without a date.
 */
public final class Determinism {

    private static final Pattern TIMESTAMP = Pattern.compile(
            "\\d{4}-\\d{2}-\\d{2}[T ]\\d{2}:\\d{2}(?::\\d{2}(?:\\.\\d+)?)?(?:Z|[+-]\\d{2}:?\\d{2})?");
    private static final Pattern GENERATED_WITH_DATE = Pattern.compile("@(?:\\w+\\.)*Generated\\s*\\([^)]*\\bdate\\s*=");
    private static final ParserOptions PARSER_OPTIONS = ParserOptions.newParserOptions().captureLineComments(true)
            .maxTokens(100_000).build();
    private static final Pattern DECLARATION = Pattern.compile(
            "(?:(?:(?:public|protected|private|static|final|abstract|sealed|non-sealed|open|data|internal|override|lateinit|"
                    + "synchronized|strictfp|transient|volatile|default)\\s+)*(?:(?:class|interface|enum|record|object|fun|"
                    + "val|var|def|trait)\\s+([\\w$]+)|(?:[\\w.$<>?,\\[\\]]+\\s+)+([\\w$]+)\\s*"
                    + "[=(,{;:\\r\\n]|([A-Z][A-Z0-9_]*)(?:\\([^\\n]*\\))?[ \\t]*(?:[,;{}]|\\R|$)))");
    private static final Pattern ANNOTATION_START = Pattern.compile("@(?:[\\w.]+:)?([\\w.$]+)\\s*\\(");
    private static final Pattern ANNOTATION_NAME = Pattern.compile("@(?:[\\w.]+:)?[\\p{L}_$][\\w.$]*");
    private static final int SHUFFLES = 5;
    private static final long SEED = 192L;

    private Determinism() {
    }

    /**
     * Runs the generation for the given order and for shuffled orders of the schema files, and compares the outputs
     * byte for byte, in file order too. It then checks each file against the content rules.
     *
     * @param schemaFiles the schema files of the case
     * @param generate    generates the files from the schema files in the given order
     */
    public static void assertDeterministic(List<Path> schemaFiles, Function<List<Path>, List<GeneratedFile>> generate) {
        assertDeterministic(schemaFiles, Options.builder().build(), generate);
    }

    /**
     * Runs the determinism check with schema line comments treated as descriptions when configured by the generator.
     *
     * @param schemaFiles             the schema files of the case
     * @param commentsAsDescriptions whether the generator treats line comments as descriptions
     * @param generate                generates the files from the schema files in the given order
     */
    public static void assertDeterministic(List<Path> schemaFiles, boolean commentsAsDescriptions,
                                           Function<List<Path>, List<GeneratedFile>> generate) {
        assertDeterministic(schemaFiles, Options.builder().commentsAsDescriptions(commentsAsDescriptions).build(), generate);
    }

    /**
     * Runs the determinism check with the options that affect emitted schema text.
     *
     * @param schemaFiles the schema files of the case
     * @param options     the options used by the generator
     * @param generate    generates the files from the schema files in the given order
     */
    public static void assertDeterministic(List<Path> schemaFiles, Options options,
                                           Function<List<Path>, List<GeneratedFile>> generate) {
        SchemaText schemaText = schemaText(schemaFiles, options);
        List<GeneratedFile> first = generatedSnapshot(schemaFiles, generate);
        assertContent(first, schemaText);
        assertSame("a second run", first, generatedSnapshot(schemaFiles, generate));
        Random random = new Random(SEED);
        for (int i = 0; i < SHUFFLES && schemaFiles.size() > 1; i++) {
            List<Path> shuffled = new ArrayList<>(schemaFiles);
            Collections.shuffle(shuffled, random);
            assertSame("the schema order " + shuffled, first, generatedSnapshot(shuffled, generate));
        }
        List<Path> reversed = new ArrayList<>(schemaFiles);
        Collections.reverse(reversed);
        assertSame("the reversed schema order " + reversed, first, generatedSnapshot(reversed, generate));
    }

    private static List<GeneratedFile> generatedSnapshot(List<Path> schemaFiles,
                                                          Function<List<Path>, List<GeneratedFile>> generate) {
        return List.copyOf(generate.apply(List.copyOf(schemaFiles)));
    }

    private static SchemaText schemaText(List<Path> schemaFiles, Options options) {
        Set<DocumentationText> documentation = new HashSet<>();
        List<DirectiveAnnotation> directiveAnnotations = new ArrayList<>();
        for (Path schemaFile : schemaFiles) {
            try {
                String source = Files.readString(schemaFile, StandardCharsets.UTF_8);
                Document document = new Parser().parseDocument(ParserEnvironment.newParserEnvironment()
                        .document(source).parserOptions(PARSER_OPTIONS).build());
                collectSchemaText(document, documentation, directiveAnnotations, options);
            } catch (InvalidSyntaxException ignored) {
                // Non-GraphQL inputs are allowed by this general-purpose harness; the generator reports syntax errors itself.
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return new SchemaText(Set.copyOf(documentation), List.copyOf(directiveAnnotations));
    }

    private static void collectSchemaText(Node<?> root, Set<DocumentationText> documentation,
                                          List<DirectiveAnnotation> directiveAnnotations, Options options) {
        Deque<NodeContext> pending = new ArrayDeque<>();
        pending.push(new NodeContext(root, null, null, false, false));
        while (!pending.isEmpty()) {
            NodeContext context = pending.pop();
            Node<?> node = context.node();
            if (isDocumentationNode(node, context.parent())) {
                if (node instanceof DescribedNode<?> described && described.getDescription() != null) {
                    addDocumentation(node, context.parent(), described.getDescription().getContent(),
                            "", documentation, options);
                } else if (options.commentsAsDescriptions()) {
                    List<String> comments = new ArrayList<>();
                    for (Comment comment : node.getComments()) {
                        String line = comment.getContent();
                        if (line.trim().isEmpty()) {
                            comments.clear();
                        } else {
                            comments.add(line);
                        }
                    }
                    if (!comments.isEmpty()) {
                        addDocumentation(node, context.parent(), String.join("\n", comments), "",
                                documentation, options);
                    }
                }
            }
            if (node instanceof Directive directive && directive.getName().equals("deprecated") && context.emittedSchemaNode()) {
                var reason = directive.getArgument("reason");
                if (reason != null && reason.getValue() instanceof StringValue string) {
                    addDocumentation(context.parent(), context.grandparent(), string.getValue(), "@deprecated ",
                            documentation, options);
                }
            }
            if (node instanceof Directive directive && context.emittedDirectiveOwner()) {
                Set<String> declarations = directiveDeclarationNames(context.parent(), options);
                addDirectiveAnnotation(directive, options, declarations, directiveAnnotations);
            }
            for (Node<?> child : node.getChildren()) {
                pending.push(new NodeContext(child, node, context.parent(), isEmittedSchemaNode(node, context.parent()),
                        isEmittedDirectiveOwner(node, context.parent())));
            }
        }
    }

    private static boolean isDocumentationNode(Node<?> node, Node<?> parent) {
        if (node instanceof TypeDefinition<?> type) {
            return !(type instanceof SDLExtensionDefinition);
        }
        return node instanceof FieldDefinition && parent instanceof TypeDefinition<?>
                || node instanceof EnumValueDefinition && parent instanceof TypeDefinition<?>
                || node instanceof InputValueDefinition && parent instanceof TypeDefinition<?>;
    }

    private static boolean isEmittedDirectiveOwner(Node<?> node, Node<?> parent) {
        return node instanceof TypeDefinition<?>
                || node instanceof FieldDefinition && parent instanceof TypeDefinition<?>
                || node instanceof InputValueDefinition && parent instanceof TypeDefinition<?>;
    }

    private static boolean isEmittedSchemaNode(Node<?> node, Node<?> parent) {
        return node instanceof TypeDefinition<?>
                || node instanceof FieldDefinition && parent instanceof TypeDefinition<?>
                || node instanceof EnumValueDefinition && parent instanceof TypeDefinition<?>
                || node instanceof InputValueDefinition && parent instanceof TypeDefinition<?>;
    }

    private static void addDocumentation(Node<?> node, Node<?> parent, String value,
                                         String firstLinePrefix, Set<DocumentationText> documentation, Options options) {
        Set<String> declarations = declarationNames(node, parent, options);
        addDocumentationText(value, firstLinePrefix, declarations, documentation);
        String name = node instanceof InputValueDefinition input ? input.getName()
                : node instanceof FieldDefinition field ? field.getName() : null;
        if (name != null) {
            addDocumentationText(value, "@param " + name + " ", declarations, documentation);
            addDocumentationText(value, "@property " + name + " ", declarations, documentation);
        }
    }

    private static Set<String> declarationNames(Node<?> node, Node<?> parent, Options options) {
        Set<String> names = new HashSet<>();
        if (node instanceof TypeDefinition<?> type) {
            names.add(generatedTypeName(type.getName(), options));
        } else if (node instanceof FieldDefinition field) {
            names.add(field.getName());
            if (parent instanceof TypeDefinition<?> owner) {
                names.add(generatedTypeName(owner.getName(), options));
            }
        } else if (node instanceof EnumValueDefinition value) {
            names.add(value.getName());
        } else if (node instanceof InputValueDefinition input) {
            names.add(input.getName());
            if (parent instanceof TypeDefinition<?> owner) {
                names.add(generatedTypeName(owner.getName(), options));
            }
        }
        return Set.copyOf(names);
    }

    private static String generatedTypeName(String name, Options options) {
        String simpleName = options.clientStyle() == ClientStyle.APOLLO_LEGACY ? capitalizeFirst(name) : name;
        return options.typeNamePrefix() + simpleName + options.typeNameSuffix();
    }

    private static String capitalizeFirst(String value) {
        int first = value.codePointAt(0);
        return new StringBuilder().appendCodePoint(Character.toUpperCase(first))
                .append(value, Character.charCount(first), value.length()).toString();
    }

    private static void addDocumentationText(String value, String firstLinePrefix, Set<String> declarations,
                                             Set<DocumentationText> documentation) {
        if (declarations.isEmpty() || value.isEmpty() || !TIMESTAMP.matcher(value).find()) {
            return;
        }
        documentation.add(new DocumentationText(value, firstLinePrefix, declarations));
    }

    private static Set<String> directiveDeclarationNames(Node<?> owner, Options options) {
        if (owner instanceof TypeDefinition<?> type) {
            return Set.of(generatedTypeName(type.getName(), options));
        }
        if (owner instanceof FieldDefinition field) {
            return Set.of(field.getName());
        }
        if (owner instanceof InputValueDefinition input) {
            return Set.of(input.getName());
        }
        return Set.of();
    }

    private static void addDirectiveAnnotation(Directive directive, Options options, Set<String> declarations,
                                               List<DirectiveAnnotation> annotations) {
        if (directive.getName().equals("deprecated") || declarations.isEmpty()) {
            return;
        }
        String annotationText = options.directiveAnnotations().get(directive.getName());
        if (annotationText == null) {
            return;
        }
        AnnotationTemplate template;
        try {
            template = AnnotationTemplate.parse(annotationText);
        } catch (IllegalArgumentException ignored) {
            return;
        }
        Set<String> placeholders = template.getPlaceholders();
        Map<String, String> values = new HashMap<>();
        for (Argument argument : directive.getArguments()) {
            String value = directiveArgumentValue(argument.getValue());
            values.put(argument.getName(), value);
        }
        if (!values.keySet().containsAll(placeholders)) {
            return;
        }
        List<String> timestampValues = new ArrayList<>();
        for (String placeholder : placeholders) {
            int uses = 0;
            String token = "{{" + placeholder + "}}";
            for (AnnotationTemplate.Member member : template.getMembers()) {
                uses += occurrences(member.value(), token);
            }
            if (uses == 0) {
                continue;
            }
            Matcher timestamps = TIMESTAMP.matcher(values.get(placeholder));
            while (timestamps.find()) {
                for (int i = 0; i < uses; i++) {
                    timestampValues.add(timestamps.group());
                }
            }
        }
        if (!timestampValues.isEmpty()) {
            annotations.add(new DirectiveAnnotation(template.getClassName(), timestampValues, declarations));
        }
    }

    private static int occurrences(String value, String part) {
        int occurrences = 0;
        int offset = 0;
        while ((offset = value.indexOf(part, offset)) >= 0) {
            occurrences++;
            offset += part.length();
        }
        return occurrences;
    }

    private static String directiveArgumentValue(Value<?> value) {
        return value instanceof StringValue string ? string.getValue() : directiveValue(value);
    }

    private static String directiveValue(Value<?> value) {
        if (value instanceof StringValue string) {
            return quoteGraphql(string.getValue());
        } else if (value instanceof IntValue integer) {
            return integer.getValue().toString();
        } else if (value instanceof FloatValue number) {
            return number.getValue().toString();
        } else if (value instanceof BooleanValue bool) {
            return Boolean.toString(bool.isValue());
        } else if (value instanceof NullValue) {
            return "null";
        } else if (value instanceof EnumValue constant) {
            return constant.getName();
        } else if (value instanceof VariableReference variable) {
            return "$" + variable.getName();
        } else if (value instanceof ArrayValue array) {
            List<String> items = new ArrayList<>(array.getValues().size());
            array.getValues().forEach(item -> items.add(directiveValue(item)));
            return "[" + String.join(", ", items) + "]";
        } else if (value instanceof ObjectValue object) {
            List<String> fields = new ArrayList<>(object.getObjectFields().size());
            for (ObjectField field : object.getObjectFields()) {
                fields.add(field.getName() + ": " + directiveValue(field.getValue()));
            }
            return "{" + String.join(", ", fields) + "}";
        }
        throw new IllegalArgumentException("Unsupported GraphQL directive value: " + value.getClass().getName());
    }

    private static String quoteGraphql(String value) {
        StringBuilder quoted = new StringBuilder(value.length() + 2).append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> quoted.append("\\\"");
                case '\\' -> quoted.append("\\\\");
                case '\n' -> quoted.append("\\n");
                case '\r' -> quoted.append("\\r");
                case '\t' -> quoted.append("\\t");
                case '\b' -> quoted.append("\\b");
                case '\f' -> quoted.append("\\f");
                default -> {
                    if (c < 0x20 || c == 0x7f) {
                        quoted.append(String.format("\\u%04x", (int) c));
                    } else {
                        quoted.append(c);
                    }
                }
            }
        }
        return quoted.append('"').toString();
    }

    private static String escapeDocumentation(String value) {
        StringBuilder escaped = new StringBuilder(value.length() + 16);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            char next = i + 1 < value.length() ? value.charAt(i + 1) : '\0';
            if (c == '*' && next == '/') {
                escaped.append("*&#47;");
                i++;
            } else if (c == '/' && next == '*') {
                escaped.append("/&#42;");
                i++;
            } else if (c == '&') {
                escaped.append("&amp;");
            } else if (c == '<') {
                escaped.append("&lt;");
            } else if (c == '@') {
                escaped.append("&#64;");
            } else if (c == '\\') {
                escaped.append("&#92;");
            } else if (c == '\r') {
                escaped.append('\n');
                if (next == '\n') {
                    i++;
                }
            } else {
                escaped.append(c);
            }
        }
        return escaped.toString();
    }

    /**
     * Checks the content rules of generated files.
     *
     * @param files the generated files
     */
    public static void assertContent(List<GeneratedFile> files) {
        assertContent(files, new SchemaText(Set.of(), List.of()));
    }

    private static void assertContent(List<GeneratedFile> files, SchemaText schemaText) {
        for (GeneratedFile file : files) {
            if (file.content().indexOf('\r') >= 0) {
                throw new AssertionError(file.path() + " has a carriage return: the line ending is \\n only");
            }
            Set<TimestampRange> schemaTimestamps = schemaTimestampRanges(file.content(), schemaText);
            Matcher timestamps = TIMESTAMP.matcher(file.content());
            while (timestamps.find()) {
                if (!schemaTimestamps.contains(new TimestampRange(timestamps.start(), timestamps.end()))) {
                    throw new AssertionError(file.path() + " contains a timestamp not derived from schema text");
                }
            }
            if (GENERATED_WITH_DATE.matcher(file.content()).find()) {
                throw new AssertionError(file.path() + " has a @Generated with a date");
            }
        }
    }

    private static Set<TimestampRange> schemaTimestampRanges(String content, SchemaText schemaText) {
        Set<TimestampRange> timestamps = new HashSet<>();
        for (DocumentationText source : schemaText.documentation()) {
            String rendered = escapeDocumentation(source.value());
            Matcher sourceTimestamps = TIMESTAMP.matcher(rendered);
            while (sourceTimestamps.find()) {
                Matcher documentation = documentationPattern(rendered, source.firstLinePrefix(),
                        sourceTimestamps.start(), sourceTimestamps.end()).matcher(content);
                while (documentation.find()) {
                    if (hasDeclarationAfter(content, documentation.end(), source.declarations())) {
                        timestamps.add(new TimestampRange(documentation.start(1), documentation.end(1)));
                    }
                }
            }
        }
        Set<AnnotationRange> consumedAnnotations = new HashSet<>();
        for (DirectiveAnnotation annotation : schemaText.directiveAnnotations()) {
            addAnnotationTimestamps(content, annotation, timestamps, consumedAnnotations);
        }
        return timestamps;
    }

    private static Pattern documentationPattern(String description, String firstLinePrefix, int timestampStart,
                                                int timestampEnd) {
        StringBuilder pattern = new StringBuilder("(?m)^[ \\t]*/\\*\\*\\R(?:[ \\t]*\\*[^\\n]*\\R)*?[ \\t]*\\*[ \\t]?");
        int lineStart = 0;
        int line = 0;
        while (lineStart <= description.length()) {
            int lineEnd = description.indexOf('\n', lineStart);
            if (lineEnd < 0) {
                lineEnd = description.length();
            }
            if (line > 0) {
                pattern.append("\\R[ \\t]*\\*[ \\t]?");
            } else {
                pattern.append(Pattern.quote(firstLinePrefix));
            }
            if (timestampStart >= lineStart && timestampEnd <= lineEnd) {
                pattern.append(Pattern.quote(description.substring(lineStart, timestampStart)));
                pattern.append('(').append(Pattern.quote(description.substring(timestampStart, timestampEnd))).append(')');
                pattern.append(Pattern.quote(description.substring(timestampEnd, lineEnd)));
            } else {
                pattern.append(Pattern.quote(description.substring(lineStart, lineEnd)));
            }
            if (lineEnd == description.length()) {
                break;
            }
            lineStart = lineEnd + 1;
            line++;
        }
        pattern.append("(?:\\R[ \\t]*\\*[^\\n]*)*\\R[ \\t]*\\*/");
        return Pattern.compile(pattern.toString());
    }

    private static boolean hasDeclarationAfter(String content, int commentEnd, Set<String> expectedNames) {
        // Matching text alone is insufficient: the following generated declaration must name
        // the SDL node that supplied it.
        int declarationStart = declarationStartAfterAnnotations(content, commentEnd);
        if (declarationStart < 0) {
            return false;
        }
        String declaration = content.substring(declarationStart);
        Matcher declared = DECLARATION.matcher(declaration);
        if (!declared.lookingAt()) {
            return false;
        }
        for (int group = 1; group <= 3; group++) {
            String name = declared.group(group);
            if (name != null && expectedNames.contains(name)) {
                return true;
            }
        }
        return false;
    }

    private static int declarationStartAfterAnnotations(String content, int start) {
        int position = start;
        while (position < content.length()) {
            position = skipWhitespace(content, position);
            if (position >= content.length() || content.charAt(position) != '@') {
                return position;
            }
            Matcher annotation = ANNOTATION_NAME.matcher(content);
            annotation.region(position, content.length());
            if (!annotation.lookingAt()) {
                return -1;
            }
            position = skipWhitespace(content, annotation.end());
            if (position < content.length() && content.charAt(position) == '(') {
                position = annotationEnd(content, position);
                if (position < 0) {
                    return -1;
                }
            }
        }
        return position;
    }

    private static int skipWhitespace(String content, int start) {
        int position = start;
        while (position < content.length() && Character.isWhitespace(content.charAt(position))) {
            position++;
        }
        return position;
    }

    private static void addAnnotationTimestamps(String content, DirectiveAnnotation source,
                                                Set<TimestampRange> timestamps,
                                                Set<AnnotationRange> consumedAnnotations) {
        String simpleName = source.className().substring(source.className().lastIndexOf('.') + 1);
        Matcher annotations = ANNOTATION_START.matcher(content);
        while (annotations.find()) {
            if (!annotations.group(1).equals(simpleName) && !annotations.group(1).equals(source.className())) {
                continue;
            }
            int end = annotationEnd(content, annotations.end() - 1);
            if (end < 0) {
                continue;
            }
            AnnotationRange annotationRange = new AnnotationRange(annotations.start(), end);
            if (consumedAnnotations.contains(annotationRange)
                    || !hasDeclarationAfter(content, end, source.declarations())) {
                continue;
            }
            int bodyStart = annotations.end();
            Map<String, Integer> remaining = new HashMap<>();
            for (String timestamp : source.timestampValues()) {
                remaining.merge(timestamp, 1, Integer::sum);
            }
            List<TimestampRange> allowed = new ArrayList<>(source.timestampValues().size());
            Matcher outputTimestamps = TIMESTAMP.matcher(content);
            outputTimestamps.region(bodyStart, end);
            while (outputTimestamps.find()) {
                String timestamp = outputTimestamps.group();
                int count = remaining.getOrDefault(timestamp, 0);
                if (count > 0) {
                    allowed.add(new TimestampRange(outputTimestamps.start(), outputTimestamps.end()));
                    remaining.put(timestamp, count - 1);
                }
            }
            if (remaining.values().stream().anyMatch(count -> count > 0)) {
                continue;
            }
            timestamps.addAll(allowed);
            consumedAnnotations.add(annotationRange);
            // One SDL directive must not whitelist a second matching annotation in this generated file.
            return;
        }
    }

    private static int annotationEnd(String content, int openingParenthesis) {
        int depth = 0;
        char quote = 0;
        for (int i = openingParenthesis; i < content.length(); i++) {
            char c = content.charAt(i);
            if (quote != 0) {
                if (c == '\\' && i + 1 < content.length()) {
                    i++;
                } else if (c == quote) {
                    quote = 0;
                }
            } else if (c == '"' || c == '\'') {
                quote = c;
            } else if (c == '(') {
                depth++;
            } else if (c == ')' && --depth == 0) {
                return i + 1;
            }
        }
        return -1;
    }

    private record TimestampRange(int start, int end) {
    }

    private record AnnotationRange(int start, int end) {
    }

    private record DocumentationText(String value, String firstLinePrefix, Set<String> declarations) {
    }

    private record DirectiveAnnotation(String className, List<String> timestampValues, Set<String> declarations) {
    }

    private record NodeContext(Node<?> node, Node<?> parent, Node<?> grandparent, boolean emittedSchemaNode,
                               boolean emittedDirectiveOwner) {
    }

    private record SchemaText(Set<DocumentationText> documentation, List<DirectiveAnnotation> directiveAnnotations) {
    }

    private static void assertSame(String what, List<GeneratedFile> expected, List<GeneratedFile> actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("The output of " + what + " differs from the first run: "
                    + expected.stream().map(GeneratedFile::path).toList() + " against "
                    + actual.stream().map(GeneratedFile::path).toList());
        }
    }
}

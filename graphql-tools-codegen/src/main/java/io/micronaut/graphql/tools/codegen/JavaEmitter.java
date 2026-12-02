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

import io.micronaut.graphql.tools.codegen.ir.AbstractType;
import io.micronaut.graphql.tools.codegen.ir.Argument;
import io.micronaut.graphql.tools.codegen.ir.ContractMethod;
import io.micronaut.graphql.tools.codegen.ir.EnumType;
import io.micronaut.graphql.tools.codegen.ir.EnumValue;
import io.micronaut.graphql.tools.codegen.ir.Field;
import io.micronaut.graphql.tools.codegen.ir.InputField;
import io.micronaut.graphql.tools.codegen.ir.InputType;
import io.micronaut.graphql.tools.codegen.ir.Ir;
import io.micronaut.graphql.tools.codegen.ir.ModelType;
import io.micronaut.graphql.tools.codegen.ir.NameClass;
import io.micronaut.graphql.tools.codegen.ir.NameConstant;
import io.micronaut.graphql.tools.codegen.ir.ResolverContract;
import io.micronaut.graphql.tools.codegen.ir.client.SelectionSet;
import io.micronaut.graphql.tools.codegen.ir.shared.AppliedDirective;
import io.micronaut.graphql.tools.codegen.ir.shared.ResultShape;
import io.micronaut.graphql.tools.codegen.ir.shared.Docs;
import io.micronaut.graphql.tools.codegen.ir.shared.Names;
import io.micronaut.graphql.tools.codegen.ir.shared.Operation;
import io.micronaut.graphql.tools.codegen.ir.shared.TypeRef;
import io.micronaut.graphql.tools.codegen.ir.shared.Wrapper;
import io.micronaut.sourcegen.javapoet.AnnotationSpec;
import io.micronaut.sourcegen.javapoet.ClassName;
import io.micronaut.sourcegen.javapoet.FieldSpec;
import io.micronaut.sourcegen.javapoet.JavaFile;
import io.micronaut.sourcegen.javapoet.MethodSpec;
import io.micronaut.sourcegen.javapoet.ParameterSpec;
import io.micronaut.sourcegen.javapoet.ParameterizedTypeName;
import io.micronaut.sourcegen.javapoet.TypeName;
import io.micronaut.sourcegen.javapoet.TypeSpec;

import javax.lang.model.element.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The Java emitter: writes the enums, the unions and interfaces (as sealed interfaces where the IR seals them), the object
 * models and the input types (as records) and the name classes of the IR with the JavaPoet fork of sourcegen, and one {@code package-info.java} for each package that holds a generated type. Output is Java 17 source, UTF-8,
 * {@code \n} line endings and one newline at the end. The models of a client mode IR are written by {@link ClientEmitter}.
 *
 * <p>The same class is the Groovy emitter ({@code groovy} set): the files have the extension {@code .groovy}, every type carries
 * {@code @CompileStatic}, an interface declares getters, and the models and inputs are classes with properties
 * ({@link GroovyClasses}).</p>
 */
final class JavaEmitter implements Emitter {

    static final ClassName DEPRECATED = ClassName.get(Deprecated.class);
    static final ClassName INTROSPECTED = ClassName.get("io.micronaut.core.annotation", "Introspected");
    static final ClassName GRAPHQL_TYPE = ClassName.get("io.micronaut.graphql.tools.annotation", "GraphQLType");
    private static final String GENERATOR = "io.micronaut.graphql.tools.codegen";
    private static final ClassName STRING = ClassName.get(String.class);
    private static final ClassName ACCESSORS_STYLE = ClassName.get("io.micronaut.core.annotation", "AccessorsStyle");
    private static final ClassName ARGUMENT_VALUE = ClassName.get("io.micronaut.graphql.tools.input", "ArgumentValue");
    private static final ClassName ENVIRONMENT = ClassName.get("graphql.schema", "DataFetchingEnvironment");
    private static final ClassName COMPILE_STATIC = ClassName.get("groovy.transform", "CompileStatic");
    private static final String JSPECIFY = "org.jspecify.annotations";
    private static final String JAVA_IDENTIFIER = "[\\p{javaJavaIdentifierStart}][\\p{javaJavaIdentifierPart}]*";
    private static final Pattern GROOVY_QUALIFIED_TYPE_ANNOTATION = Pattern.compile(
            "(" + JAVA_IDENTIFIER + "(?:\\." + JAVA_IDENTIFIER + ")*)\\.\\s*"
                    + "(@" + JAVA_IDENTIFIER + "(?:\\." + JAVA_IDENTIFIER + ")*)\\s+"
                    + "(" + JAVA_IDENTIFIER + ")");

    private final boolean groovy;

    JavaEmitter() {
        this(false);
    }

    JavaEmitter(boolean groovy) {
        this.groovy = groovy;
    }

    @Override
    public Language getLanguage() {
        return groovy ? Language.GROOVY : Language.JAVA;
    }

    @Override
    public List<GeneratedFile> emit(Ir ir, Options options) {
        if (options.mode() == Mode.CLIENT) {
            return new ClientEmitter().emit(ir, options);
        }
        Map<String, Set<String>> generatedTypesByPackage = generatedTypesByPackage(ir);
        Map<String, Set<String>> alwaysQualifiedNamesByPackage = alwaysQualifiedNamesByPackage(ir, options, generatedTypesByPackage);
        List<GeneratedFile> files = new ArrayList<>();
        TreeSet<String> packages = new TreeSet<>();
        TreeSet<String> modelPackages = new TreeSet<>();
        for (EnumType type : ir.enums()) {
            Names names = type.names();
            files.add(new GeneratedFile(path(names.packageName(), names.simpleName(), groovy),
                    enumFile(type, options, alwaysQualifiedNamesByPackage)));
            packages.add(names.packageName());
        }
        Set<String> permitted = permittedNames(ir);
        for (AbstractType type : ir.abstractTypes()) {
            Names names = type.names();
            files.add(new GeneratedFile(path(names.packageName(), names.simpleName(), groovy),
                    interfaceFile(type, permitted.contains(qualified(names)), options, alwaysQualifiedNamesByPackage)));
            packages.add(names.packageName());
            modelPackages.add(names.packageName());
        }
        for (ModelType type : ir.models()) {
            Names names = type.names();
            String source = options.modelStyle() == ModelStyle.BEAN
                    ? beanFile(type, options, alwaysQualifiedNamesByPackage) : recordFile(type, options, alwaysQualifiedNamesByPackage);
            files.add(new GeneratedFile(path(names.packageName(), names.simpleName(), groovy), source));
            packages.add(names.packageName());
            modelPackages.add(names.packageName());
        }
        for (InputType type : ir.inputs()) {
            Names names = type.names();
            files.add(new GeneratedFile(path(names.packageName(), names.simpleName(), groovy),
                    inputFile(type, options, alwaysQualifiedNamesByPackage)));
            packages.add(names.packageName());
            modelPackages.add(names.packageName());
        }
        for (ResolverContract contract : ir.contracts()) {
            Names names = contract.names();
            files.add(new GeneratedFile(path(names.packageName(), names.simpleName(), groovy),
                    contractFile(contract, options, alwaysQualifiedNamesByPackage)));
            packages.add(names.packageName());
        }
        for (NameClass nameClass : ir.nameClasses()) {
            files.add(new GeneratedFile(path(nameClass.packageName(), nameClass.simpleName(), groovy),
                    nameClassFile(nameClass, options, alwaysQualifiedNamesByPackage)));
            packages.add(nameClass.packageName());
        }
        for (String packageName : packages) {
            files.add(new GeneratedFile(path(packageName, "package-info", groovy), packageInfo(packageName, modelPackages.contains(packageName), options)));
        }
        files.sort(Comparator.comparing(GeneratedFile::path));
        return files;
    }

    private static String qualified(Names names) {
        return names.packageName() + "." + names.simpleName();
    }

    private static Set<String> permittedNames(Ir ir) {
        Set<String> permitted = new HashSet<>();
        for (AbstractType type : ir.abstractTypes()) {
            if (type.sealed()) {
                type.members().forEach(member -> permitted.add(qualified(member)));
            }
        }
        return permitted;
    }

    private static Map<String, Set<String>> generatedTypesByPackage(Ir ir) {
        Map<String, Set<String>> types = new TreeMap<>();
        ir.enums().forEach(type -> addGeneratedType(types, type.names()));
        ir.abstractTypes().forEach(type -> addGeneratedType(types, type.names()));
        ir.models().forEach(type -> addGeneratedType(types, type.names()));
        ir.inputs().forEach(type -> addGeneratedType(types, type.names()));
        ir.contracts().forEach(type -> addGeneratedType(types, type.names()));
        ir.nameClasses().forEach(type -> addGeneratedType(types, type.packageName(), type.simpleName()));
        return types;
    }

    static Map<String, Set<String>> alwaysQualifiedNamesByPackage(Ir ir, Options options,
            Map<String, Set<String>> generatedTypesByPackage) {
        Set<ClassName> structuredNames = structuredClassNames(ir, options);
        Map<String, Set<String>> namesByPackage = new TreeMap<>();
        generatedTypesByPackage.forEach((packageName, generatedTypes) -> {
            Set<String> alwaysQualified = new TreeSet<>();
            for (String generatedType : generatedTypes) {
                if (isJavaLangType(generatedType)) {
                    alwaysQualified.add(generatedType);
                }
            }
            for (ClassName className : structuredNames) {
                if (!className.packageName().equals("java.lang")) {
                    continue;
                }
                List<String> simpleNames = className.simpleNames();
                if (simpleNames.stream().anyMatch(generatedTypes::contains)) {
                    // SourceGen checks the leaf before registering an owner. Qualifying every component keeps a
                    // nested java.lang type fully qualified even when only an enclosing or leaf name collides.
                    alwaysQualified.addAll(simpleNames);
                }
            }
            if (options.language() == Language.GROOVY && !alwaysQualified.isEmpty() && !options.nullableAnnotation().isEmpty()) {
                // Groovy cannot resolve a simple type-use annotation before a fully-qualified java.lang type.
                alwaysQualified.add(ClassName.bestGuess(options.nullableAnnotation()).simpleName());
            }
            namesByPackage.put(packageName, Set.copyOf(alwaysQualified));
        });
        return namesByPackage;
    }

    private static boolean isJavaLangType(String simpleName) {
        try {
            Class.forName("java.lang." + simpleName, false, null);
            return true;
        } catch (ClassNotFoundException ignored) {
            return false;
        }
    }

    private static Set<ClassName> structuredClassNames(Ir ir, Options options) {
        Set<ClassName> classNames = new HashSet<>();
        ir.scalars().forEach(scalar -> {
            addClassName(classNames, scalar.className());
            addClassName(classNames, scalar.codec());
        });
        ir.abstractTypes().forEach(type -> type.fields().forEach(field -> addTypeRef(classNames, field.type())));
        ir.models().forEach(type -> type.fields().forEach(field -> addTypeRef(classNames, field.type())));
        ir.inputs().forEach(type -> type.fields().forEach(field -> addTypeRef(classNames, field.type())));
        ir.contracts().forEach(contract -> {
            addClassName(classNames, contract.marker());
            addClassName(classNames, contract.source());
            contract.methods().forEach(method -> {
                addTypeRef(classNames, method.returns());
                method.arguments().forEach(argument -> addTypeRef(classNames, argument.type()));
                if (method.wrapper().className() != null) {
                    addClassName(classNames, method.wrapper().className());
                }
            });
        });
        ir.operations().forEach(operation -> {
            operation.variables().forEach(variable -> addTypeRef(classNames, variable.type()));
            addTypeRef(classNames, operation.result());
            addSelectionTypes(classNames, operation.selection());
        });
        ir.fragments().forEach(fragment -> addSelectionTypes(classNames, fragment.selection()));
        addClassName(classNames, options.generatedAnnotation());
        addClassName(classNames, options.nullableAnnotation());
        options.modelAnnotations().forEach(text -> addAnnotationClassName(classNames, text));
        options.contractAnnotations().forEach(text -> addAnnotationClassName(classNames, text));
        options.directiveAnnotations().values().forEach(text -> addAnnotationClassName(classNames, text));
        return classNames;
    }

    private static void addSelectionTypes(Set<ClassName> classNames, SelectionSet selection) {
        if (selection == null) {
            return;
        }
        selection.fields().forEach(field -> {
            addTypeRef(classNames, field.type());
            addSelectionTypes(classNames, field.selection());
        });
        selection.inlineFragments().forEach(fragment -> addSelectionTypes(classNames, fragment.selection()));
    }

    private static void addTypeRef(Set<ClassName> classNames, TypeRef type) {
        if (type instanceof TypeRef.ListOf list) {
            addTypeRef(classNames, list.element());
        } else if (type instanceof TypeRef.Mapped mapped) {
            addClassName(classNames, mapped.className());
        }
    }

    private static void addAnnotationClassName(Set<ClassName> classNames, String text) {
        addClassName(classNames, AnnotationTemplate.parse(text).getClassName());
    }

    private static void addClassName(Set<ClassName> classNames, String name) {
        if (name != null && !name.isEmpty()) {
            classNames.add(ClassName.bestGuess(name));
        }
    }

    private static void addGeneratedType(Map<String, Set<String>> types, Names names) {
        addGeneratedType(types, names.packageName(), names.simpleName());
    }

    private static void addGeneratedType(Map<String, Set<String>> types, String packageName, String simpleName) {
        int nestedType = simpleName.indexOf('.');
        String topLevelName = nestedType < 0 ? simpleName : simpleName.substring(0, nestedType);
        types.computeIfAbsent(packageName, ignored -> new TreeSet<>()).add(topLevelName);
    }

    static String path(String packageName, String simpleName) {
        return path(packageName, simpleName, false);
    }

    private static String path(String packageName, String simpleName, boolean groovy) {
        return packageName.replace('.', '/') + "/" + simpleName + (groovy ? ".groovy" : ".java");
    }

    private String source(String packageName, TypeSpec.Builder spec, Map<String, Set<String>> alwaysQualifiedNamesByPackage) {
        if (groovy) {
            spec.addAnnotation(COMPILE_STATIC);
        }
        return write(packageName, spec, alwaysQualifiedNamesByPackage.getOrDefault(packageName, Set.of()), groovy);
    }

    private String enumFile(EnumType type, Options options, Map<String, Set<String>> alwaysQualifiedNamesByPackage) {
        TypeSpec.Builder spec = TypeSpec.enumBuilder(type.names().simpleName()).addModifiers(Modifier.PUBLIC);
        documentation(spec, type.docs());
        generated(spec, options);
        spec.addAnnotation(INTROSPECTED);
        annotateModel(spec, type.directives(), options);
        for (EnumValue value : type.values()) {
            TypeSpec.Builder constant = TypeSpec.anonymousClassBuilder("");
            documentation(constant, value.docs());
            spec.addEnumConstant(value.name(), constant.build());
        }
        return source(type.names().packageName(), spec, alwaysQualifiedNamesByPackage);
    }

    static String packageInfo(String packageName, boolean holdsModels, Options options) {
        if (holdsModels && options.nullableAnnotation().startsWith(JSPECIFY + ".")) {
            return "@NullMarked\npackage " + packageName + ";\n\nimport " + JSPECIFY + ".NullMarked;\n";
        }
        return "package " + packageName + ";\n";
    }

    private String interfaceFile(AbstractType type, boolean permitted, Options options,
            Map<String, Set<String>> alwaysQualifiedNamesByPackage) {
        Names names = type.names();
        TypeSpec.Builder spec = TypeSpec.interfaceBuilder(names.simpleName()).addModifiers(Modifier.PUBLIC);
        if (type.sealed()) {
            spec.addModifiers(Modifier.SEALED);
            for (Names member : type.members()) {
                spec.addPermittedSubclass(ClassName.get(member.packageName(), member.simpleName()));
            }
        } else if (permitted) {
            spec.addModifiers(Modifier.NON_SEALED);
        }
        documentation(spec, type.docs());
        generated(spec, options);
        annotateModel(spec, type.directives(), options);
        List<Field> accessors = type.fields().stream().filter(field -> field.arguments().isEmpty()).toList();
        boolean bean = options.modelStyle() == ModelStyle.BEAN || groovy;
        if (!accessors.isEmpty()) {
            spec.addAnnotation(INTROSPECTED);
            if (!bean) {
                spec.addAnnotation(AnnotationSpec.builder(ACCESSORS_STYLE).addMember("readPrefixes", "$S", "").build());
            }
        }
        for (Names implemented : type.implemented()) {
            spec.addSuperinterface(ClassName.get(implemented.packageName(), implemented.simpleName()));
        }
        JavaTypes types = new JavaTypes(options.nullableAnnotation());
        for (Field field : accessors) {
            MethodSpec.Builder accessor = MethodSpec.methodBuilder(bean ? getter(field.name()) : field.name())
                    .addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT)
                    .returns(types.component(field));
            documentation(accessor, field.docs());
            directiveAnnotations(field.directives(), options).forEach(accessor::addAnnotation);
            spec.addMethod(accessor.build());
        }
        return source(names.packageName(), spec, alwaysQualifiedNamesByPackage);
    }

    private String recordFile(ModelType type, Options options, Map<String, Set<String>> alwaysQualifiedNamesByPackage) {
        Names names = type.names();
        if (groovy) {
            return source(names.packageName(), GroovyClasses.model(type, options, false), alwaysQualifiedNamesByPackage);
        }
        TypeSpec.Builder spec = TypeSpec.recordBuilder(names.simpleName()).addModifiers(Modifier.PUBLIC);
        generated(spec, options);
        spec.addAnnotation(INTROSPECTED);
        annotateModel(spec, type.directives(), options);
        if (!names.sdlName().equals(names.simpleName())) {
            spec.addAnnotation(AnnotationSpec.builder(GRAPHQL_TYPE).addMember("name", "$S", names.sdlName()).build());
        }
        List<Field> components = type.fields().stream().filter(field -> field.arguments().isEmpty()).toList();
        recordDocumentation(spec, type.docs(), components);
        for (Names implemented : type.implemented()) {
            spec.addSuperinterface(ClassName.get(implemented.packageName(), implemented.simpleName()));
        }
        for (Names member : type.memberOf()) {
            spec.addSuperinterface(ClassName.get(member.packageName(), member.simpleName()));
        }
        JavaTypes types = new JavaTypes(options.nullableAnnotation());
        for (Field field : components) {
            ParameterSpec.Builder component = ParameterSpec.builder(types.component(field), field.name());
            directiveAnnotations(field.directives(), options).forEach(component::addAnnotation);
            if (field.docs().deprecation() != null) {
                component.addAnnotation(DEPRECATED);
            }
            spec.addRecordComponent(component.build());
        }
        return source(names.packageName(), spec, alwaysQualifiedNamesByPackage);
    }

    private static String getter(String name) {
        return "get" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    private static String setter(String name) {
        return "set" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    private String beanFile(ModelType type, Options options, Map<String, Set<String>> alwaysQualifiedNamesByPackage) {
        Names names = type.names();
        if (groovy) {
            return source(names.packageName(), GroovyClasses.model(type, options, true), alwaysQualifiedNamesByPackage);
        }
        TypeSpec.Builder spec = TypeSpec.classBuilder(names.simpleName()).addModifiers(Modifier.PUBLIC, Modifier.FINAL);
        generated(spec, options);
        spec.addAnnotation(INTROSPECTED);
        annotateModel(spec, type.directives(), options);
        if (!names.sdlName().equals(names.simpleName())) {
            spec.addAnnotation(AnnotationSpec.builder(GRAPHQL_TYPE).addMember("name", "$S", names.sdlName()).build());
        }
        documentation(spec, type.docs());
        for (Names implemented : type.implemented()) {
            spec.addSuperinterface(ClassName.get(implemented.packageName(), implemented.simpleName()));
        }
        for (Names member : type.memberOf()) {
            spec.addSuperinterface(ClassName.get(member.packageName(), member.simpleName()));
        }
        JavaTypes types = new JavaTypes(options.nullableAnnotation());
        List<Field> properties = type.fields().stream().filter(field -> field.arguments().isEmpty()).toList();
        for (Field field : properties) {
            spec.addField(FieldSpec.builder(types.component(field), field.name(), Modifier.PRIVATE).build());
        }
        for (Field field : properties) {
            MethodSpec.Builder getter = MethodSpec.methodBuilder(getter(field.name()))
                    .addModifiers(Modifier.PUBLIC, Modifier.FINAL)
                    .returns(types.component(field))
                    .addStatement("return this.$N", field.name());
            documentation(getter, field.docs());
            directiveAnnotations(field.directives(), options).forEach(getter::addAnnotation);
            spec.addMethod(getter.build());
            MethodSpec.Builder setter = MethodSpec.methodBuilder(setter(field.name()))
                    .addModifiers(Modifier.PUBLIC)
                    .addParameter(types.component(field), field.name())
                    .addStatement("this.$N = $N", field.name(), field.name());
            if (field.docs().deprecation() != null) {
                setter.addAnnotation(DEPRECATED);
            }
            spec.addMethod(setter.build());
        }
        ClassName self = ClassName.get(names.packageName(), names.simpleName());
        MethodSpec.Builder equals = MethodSpec.methodBuilder("equals")
                .addAnnotation(Override.class)
                .addModifiers(Modifier.PUBLIC)
                .returns(TypeName.BOOLEAN)
                .addParameter(ClassName.get(Object.class), "other")
                .beginControlFlow("if (this == other)").addStatement("return true").endControlFlow()
                .beginControlFlow("if (!(other instanceof $T that))", self).addStatement("return false").endControlFlow();
        StringBuilder compared = new StringBuilder("return ");
        for (int i = 0; i < properties.size(); i++) {
            String name = properties.get(i).name();
            compared.append(i == 0 ? "" : " && ").append("$T.equals(this.").append(name).append(", that.").append(name).append(")");
        }
        if (properties.isEmpty()) {
            compared.append("true");
        }
        equals.addStatement(compared.toString(), properties.stream().map(f -> (Object) ClassName.get(java.util.Objects.class)).toArray());
        spec.addMethod(equals.build());
        StringBuilder hashed = new StringBuilder("return $T.hash(");
        StringBuilder printed = new StringBuilder("return $S");
        List<Object> printedArguments = new ArrayList<>();
        printedArguments.add(names.simpleName() + "{");
        for (int i = 0; i < properties.size(); i++) {
            String name = properties.get(i).name();
            hashed.append(i == 0 ? "" : ", ").append("this.").append(name);
            printed.append(" + $S + this.").append(name);
            printedArguments.add((i == 0 ? "" : ", ") + name + "=");
        }
        hashed.append(")");
        printed.append(" + $S");
        printedArguments.add("}");
        spec.addMethod(MethodSpec.methodBuilder("hashCode").addAnnotation(Override.class).addModifiers(Modifier.PUBLIC)
                .returns(TypeName.INT).addStatement(hashed.toString(), ClassName.get(java.util.Objects.class)).build());
        spec.addMethod(MethodSpec.methodBuilder("toString").addAnnotation(Override.class).addModifiers(Modifier.PUBLIC)
                .returns(STRING).addStatement(printed.toString(), printedArguments.toArray()).build());
        return source(names.packageName(), spec, alwaysQualifiedNamesByPackage);
    }

    private String inputFile(InputType type, Options options, Map<String, Set<String>> alwaysQualifiedNamesByPackage) {
        Names names = type.names();
        if (groovy) {
            return source(names.packageName(), GroovyClasses.input(type, options), alwaysQualifiedNamesByPackage);
        }
        TypeSpec.Builder spec = TypeSpec.recordBuilder(names.simpleName()).addModifiers(Modifier.PUBLIC);
        generated(spec, options);
        spec.addAnnotation(INTROSPECTED);
        annotateModel(spec, type.directives(), options);
        List<Field> documented = new ArrayList<>(type.fields().size());
        for (InputField field : type.fields()) {
            documented.add(new Field(field.sdlName(), field.name(), field.type(), false, List.of(), field.docs(), field.directives(),
                    field.origin()));
        }
        recordDocumentation(spec, type.docs(), documented);
        JavaTypes types = new JavaTypes(options.nullableAnnotation());
        for (InputField field : type.fields()) {
            TypeName componentType = field.omission() ? omissionValue(types, field.type()) : types.component(field.type(), false);
            ParameterSpec.Builder component = ParameterSpec.builder(componentType, field.name());
            directiveAnnotations(field.directives(), options).forEach(component::addAnnotation);
            if (field.docs().deprecation() != null) {
                component.addAnnotation(DEPRECATED);
            }
            spec.addRecordComponent(component.build());
        }
        return source(names.packageName(), spec, alwaysQualifiedNamesByPackage);
    }

    private String contractFile(ResolverContract contract, Options options, Map<String, Set<String>> alwaysQualifiedNamesByPackage) {
        Names names = contract.names();
        TypeSpec.Builder spec = TypeSpec.interfaceBuilder(names.simpleName()).addModifiers(Modifier.PUBLIC);
        spec.addJavadoc("The resolver contract of $L.\n", names.sdlName().contains(".")
                ? "the field " + names.sdlName()
                : (contract.source() == null ? "the root type " : "the type ") + names.sdlName());
        generated(spec, options);
        options.contractAnnotations().forEach(text -> spec.addAnnotation(annotation(AnnotationTemplate.parse(text), options)));
        TypeName source = contract.source() == null ? null : ClassName.bestGuess(contract.source());
        spec.addSuperinterface(source == null ? ClassName.bestGuess(contract.marker())
                : ParameterizedTypeName.get(ClassName.bestGuess(contract.marker()), source));
        JavaTypes types = new JavaTypes(options.nullableAnnotation());
        for (ContractMethod method : contract.methods()) {
            boolean generic = method.wrapper().shape() == Wrapper.Shape.GENERIC;
            boolean subscription = contract.operation() == Operation.SUBSCRIPTION;
            boolean wrapped = generic || method.result() != ResultShape.NONE || method.optional();
            TypeName returned;
            if (generic) {
                returned = ParameterizedTypeName.get(ClassName.bestGuess(method.wrapper().className()),
                        subscription ? types.wrapped(method.returns()) : types.returned(method));
            } else {
                returned = wrapped ? types.returned(method) : types.component(method.returns(), false);
            }
            MethodSpec.Builder builder = MethodSpec.methodBuilder(method.name())
                    .addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT)
                    .returns(returned);
            documentation(builder, method.docs());
            directiveAnnotations(method.directives(), options).forEach(builder::addAnnotation);
            String sourceName = source == null ? null : parameterName("source", method, null);
            if (source != null) {
                builder.addParameter(source, sourceName);
            }
            for (Argument argument : method.arguments()) {
                builder.addParameter(types.component(argument.type(), false), argument.name());
            }
            if (method.environment()) {
                builder.addParameter(ENVIRONMENT, parameterName("environment", method, sourceName));
            }
            if (method.throwsException()) {
                builder.addException(ClassName.get(Exception.class));
            }
            spec.addMethod(builder.build());
        }
        return source(names.packageName(), spec, alwaysQualifiedNamesByPackage);
    }

    static void annotateModel(TypeSpec.Builder spec, List<AppliedDirective> directives, Options options) {
        options.modelAnnotations().forEach(text -> spec.addAnnotation(annotation(AnnotationTemplate.parse(text), options)));
        directiveAnnotations(directives, options).forEach(spec::addAnnotation);
    }

    static List<AnnotationSpec> directiveAnnotations(List<AppliedDirective> directives, Options options) {
        List<AnnotationSpec> specs = new ArrayList<>();
        for (AppliedDirective directive : directives) {
            String text = options.directiveAnnotations().get(directive.name());
            if (text != null) {
                specs.add(annotation(AnnotationTemplate.parse(text).resolve(directive.arguments()), options));
            }
        }
        return specs;
    }

    private static AnnotationSpec annotation(AnnotationTemplate template, Options options) {
        boolean groovy = options.language() == Language.GROOVY;
        AnnotationSpec.Builder builder = AnnotationSpec.builder(ClassName.bestGuess(template.getClassName()));
        template.getMembers().forEach(member -> builder.addMember(member.name(), "$L",
                groovy ? GroovyAnnotationValue.of(member.value()) : member.value()));
        return builder.build();
    }

    private static String parameterName(String base, ContractMethod method, String taken) {
        String name = base;
        while (true) {
            String candidate = name;
            if (method.arguments().stream().noneMatch(it -> it.name().equals(candidate)) && !candidate.equals(taken)) {
                return candidate;
            }
            name = "_" + name;
        }
    }

    static TypeName omissionValue(JavaTypes types, TypeRef type) {
        TypeName value = type instanceof TypeRef.ListOf list
                ? ParameterizedTypeName.get(ClassName.get(List.class), types.reference(list.element()))
                : types.plain(type);
        return ParameterizedTypeName.get(ARGUMENT_VALUE, value);
    }

    static void recordDocumentation(TypeSpec.Builder spec, Docs docs, List<Field> components) {
        if (docs.description() != null) {
            spec.addJavadoc("$L\n", docs.description());
        }
        boolean separated = docs.description() == null;
        for (Field field : components) {
            String text = componentText(field.docs());
            if (text != null) {
                if (!separated) {
                    spec.addJavadoc("\n");
                    separated = true;
                }
                spec.addJavadoc("@param $L $L\n", field.name(), text);
            }
        }
        if (docs.deprecation() != null) {
            spec.addAnnotation(DEPRECATED);
            if (!separated) {
                spec.addJavadoc("\n");
            }
            spec.addJavadoc("@deprecated $L\n", docs.deprecation().reason());
        }
    }

    private static String componentText(Docs docs) {
        String reason = docs.deprecation() == null ? null : "Deprecated: " + docs.deprecation().reason();
        if (docs.description() == null) {
            return reason;
        }
        return reason == null ? docs.description() : docs.description() + "\n" + reason;
    }

    private String nameClassFile(NameClass nameClass, Options options, Map<String, Set<String>> alwaysQualifiedNamesByPackage) {
        TypeSpec.Builder spec = TypeSpec.classBuilder(nameClass.simpleName()).addModifiers(Modifier.PUBLIC, Modifier.FINAL);
        generated(spec, options);
        for (NameConstant constant : nameClass.constants()) {
            spec.addField(FieldSpec.builder(STRING, constant.name(), Modifier.PUBLIC, Modifier.STATIC, Modifier.FINAL)
                    .initializer("$S", constant.value()).build());
        }
        spec.addMethod(MethodSpec.constructorBuilder().addModifiers(Modifier.PRIVATE).build());
        return source(nameClass.packageName(), spec, alwaysQualifiedNamesByPackage);
    }

    static String write(String packageName, TypeSpec.Builder spec) {
        return write(packageName, spec, Set.of());
    }

    static String write(String packageName, TypeSpec.Builder spec, Set<String> alwaysQualifiedNames) {
        if (!alwaysQualifiedNames.isEmpty()) {
            spec.alwaysQualify(alwaysQualifiedNames.toArray(String[]::new));
        }
        return javaFile(packageName, spec.build(), true).toString();
    }

    private static String write(String packageName, TypeSpec.Builder spec, Set<String> alwaysQualifiedNames, boolean groovy) {
        String source = write(packageName, spec, alwaysQualifiedNames);
        return groovy ? groovyQualifiedTypeAnnotations(source) : source;
    }

    static String groovyQualifiedTypeAnnotations(String source) {
        StringBuilder normalized = new StringBuilder(source.length());
        Matcher matcher = GROOVY_QUALIFIED_TYPE_ANNOTATION.matcher(source);
        boolean inBlockComment = false;
        int index = 0;
        while (index < source.length()) {
            if (inBlockComment) {
                if (source.startsWith("*/", index)) {
                    normalized.append("*/");
                    index += 2;
                    inBlockComment = false;
                } else {
                    normalized.append(source.charAt(index++));
                }
                continue;
            }
            if (source.startsWith("/*", index)) {
                normalized.append("/*");
                index += 2;
                inBlockComment = true;
                continue;
            }
            if (source.startsWith("//", index)) {
                int lineEnd = source.indexOf('\n', index);
                if (lineEnd < 0) {
                    normalized.append(source, index, source.length());
                    break;
                }
                normalized.append(source, index, lineEnd + 1);
                index = lineEnd + 1;
                continue;
            }
            char current = source.charAt(index);
            if (current == '\'' || current == '"') {
                index = appendGroovyQuotedText(source, index, normalized);
                continue;
            }
            matcher.region(index, source.length());
            int previousCodePoint = index == 0 ? -1 : source.codePointBefore(index);
            boolean typeTokenStart = index == 0 || (!Character.isJavaIdentifierPart(previousCodePoint)
                    && previousCodePoint != '.');
            if (typeTokenStart && matcher.lookingAt()) {
                normalized.append(matcher.group(2)).append(' ').append(matcher.group(1)).append('.')
                        .append(matcher.group(3));
                index = matcher.end();
            } else {
                normalized.append(current);
                index++;
            }
        }
        return normalized.toString();
    }

    private static int appendGroovyQuotedText(String source, int start, StringBuilder target) {
        char quote = source.charAt(start);
        boolean tripleQuoted = start + 2 < source.length() && source.charAt(start + 1) == quote
                && source.charAt(start + 2) == quote;
        int delimiterLength = tripleQuoted ? 3 : 1;
        target.append(source, start, start + delimiterLength);
        int index = start + delimiterLength;
        while (index < source.length()) {
            char current = source.charAt(index);
            if (current == '\\' && index + 1 < source.length()) {
                target.append(current).append(source.charAt(index + 1));
                index += 2;
            } else if (current == quote && (!tripleQuoted || source.startsWith(String.valueOf(quote).repeat(3), index))) {
                target.append(source, index, index + delimiterLength);
                return index + delimiterLength;
            } else if (!tripleQuoted && current == '\n') {
                target.append(current);
                return index + 1;
            } else {
                target.append(current);
                index++;
            }
        }
        return index;
    }

    private static JavaFile javaFile(String packageName, TypeSpec spec, boolean skipJavaLangImports) {
        return JavaFile.builder(packageName, spec)
                .indent("    ")
                .skipJavaLangImports(skipJavaLangImports)
                .build();
    }

    static void generated(TypeSpec.Builder spec, Options options) {
        if (!options.generatedAnnotation().isEmpty()) {
            spec.addAnnotation(AnnotationSpec.builder(ClassName.bestGuess(options.generatedAnnotation()))
                    .addMember("value", "$S", GENERATOR).build());
        }
    }

    private static void documentation(MethodSpec.Builder builder, Docs docs) {
        if (docs.description() != null) {
            builder.addJavadoc("$L\n", docs.description());
        }
        if (docs.deprecation() != null) {
            builder.addAnnotation(DEPRECATED);
            if (docs.description() != null) {
                builder.addJavadoc("\n");
            }
            builder.addJavadoc("@deprecated $L\n", docs.deprecation().reason());
        }
    }

    static void documentation(TypeSpec.Builder builder, Docs docs) {
        if (docs.description() != null) {
            builder.addJavadoc("$L\n", docs.description());
        }
        if (docs.deprecation() != null) {
            builder.addAnnotation(DEPRECATED);
            builder.addJavadoc("@deprecated $L\n", docs.deprecation().reason());
        }
    }
}

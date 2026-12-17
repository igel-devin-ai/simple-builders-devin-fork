/*
 * MIT License
 *
 * Copyright (c) 2025-2026 Andreas Igel
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package org.javahelpers.codegen.validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Target;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.javahelpers.codegen.CodeGenerationException;
import org.javahelpers.codegen.enums.AccessModifier;
import org.javahelpers.codegen.model.annotation.AnnotationDto;
import org.javahelpers.codegen.model.annotation.AnnotationDtoBuilder;
import org.javahelpers.codegen.model.annotation.InterfaceName;
import org.javahelpers.codegen.model.core.ClassFieldDto;
import org.javahelpers.codegen.model.core.ClassFieldDtoBuilder;
import org.javahelpers.codegen.model.core.GenerationTargetAnnotationTypeDtoBuilder;
import org.javahelpers.codegen.model.core.GenerationTargetClassDto;
import org.javahelpers.codegen.model.core.GenerationTargetClassDtoBuilder;
import org.javahelpers.codegen.model.core.GenerationTargetEnumDtoBuilder;
import org.javahelpers.codegen.model.core.GenerationTargetInterfaceDtoBuilder;
import org.javahelpers.codegen.model.core.GenerationTargetRecordDtoBuilder;
import org.javahelpers.codegen.model.imports.StaticImport;
import org.javahelpers.codegen.model.method.ConstructorDtoBuilder;
import org.javahelpers.codegen.model.type.GenericParameterDtoBuilder;
import org.javahelpers.codegen.model.type.NestedTypeDto.NestedTypeKind;
import org.javahelpers.codegen.model.type.NestedTypeDtoBuilder;
import org.javahelpers.codegen.model.type.TypeKind;
import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.codegen.model.type.TypeNameArray;
import org.javahelpers.codegen.model.type.TypeNameGeneric;
import org.javahelpers.codegen.model.type.TypeNameNested;
import org.javahelpers.codegen.model.type.TypeNameVariable;
import org.javahelpers.codegen.model.type.TypeNameWildcard;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Tests for backend-independent generation-target validation. */
class GenerationTargetValidatorTest {
  @ParameterizedTest
  @EnumSource(TypeKind.class)
  void emptyTargetOfEveryKindPassesValidation(TypeKind kind) {
    GenerationTargetClassDto target =
        GenerationTargetClassDtoBuilder.create().typeName("com.example", "Target").build();
    target.setKind(kind);

    assertDoesNotThrow(() -> GenerationTargetValidator.validate(target));
  }

  @ParameterizedTest
  @ValueSource(booleans = {false, true})
  void annotationConstantsPassValidation(boolean nested) {
    GenerationTargetClassDto target = annotationWithField(nested, true, true, true);

    assertDoesNotThrow(() -> GenerationTargetValidator.validate(target));
  }

  @ParameterizedTest
  @CsvSource({
    "false,false,false",
    "false,false,true",
    "false,true,false",
    "false,true,true",
    "true,false,false",
    "true,false,true",
    "true,true,false"
  })
  void incompleteAnnotationConstantsAreRejected(
      boolean isStatic, boolean isFinal, boolean initialized) {
    for (boolean nested : List.of(false, true)) {
      assertFailsValidationWithMessage(
          "fields on annotation types must be static, final and initialized",
          annotationWithField(nested, isStatic, isFinal, initialized));
    }
  }

  @Test
  void nullResolverIsRejected() {
    var target = GenerationTargetClassDtoBuilder.create().typeName("test", "Target").build();
    var exception =
        assertThrows(
            NullPointerException.class, () -> GenerationTargetValidator.validate(target, null));
    assertEquals("resolver cannot be null", exception.getMessage());
  }

  @Test
  void validTargetPasses() {
    assertDoesNotThrow(
        () ->
            GenerationTargetValidator.validate(
                GenerationTargetClassDtoBuilder.create()
                    .typeName("com.example", "Target")
                    .classField(
                        f ->
                            f.fieldName("value")
                                .fieldType(String.class)
                                .visibility(AccessModifier.PRIVATE))
                    .method(
                        m ->
                            m.methodName("run")
                                .parameter(
                                    p -> p.parameterName("input").parameterTypeName(String.class)))
                    .build()));
  }

  @Test
  void blankMethodParameterFails() {
    assertFailsValidationWithMessage(
        "Unnamed parameter in method 'run' of com.example.Target",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .method(
                m ->
                    m.methodName("run")
                        .parameter(p -> p.parameterName(" ").parameterTypeName(String.class)))
            .build());
  }

  @Test
  void duplicateParameterNamesFail() {
    assertFailsValidationWithMessage(
        "Duplicate parameter name 'input'",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .method(
                m ->
                    m.methodName("run")
                        .parameter(p -> p.parameterName("input").parameterTypeName(String.class))
                        .parameter(p -> p.parameterName("input").parameterTypeName(Integer.class)))
            .build());
  }

  @Test
  void duplicateMethodSignaturesFail() {
    assertFailsValidationWithMessage(
        "Duplicate method signature",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .method(
                m ->
                    m.methodName("run")
                        .parameter(p -> p.parameterName("a").parameterTypeName(String.class)))
            .method(
                m ->
                    m.methodName("run")
                        .parameter(p -> p.parameterName("b").parameterTypeName(String.class)))
            .build());
  }

  @Test
  void overloadsWithDifferentTypesPass() {
    assertDoesNotThrow(
        () ->
            GenerationTargetValidator.validate(
                GenerationTargetClassDtoBuilder.create()
                    .typeName("com.example", "Target")
                    .method(
                        m ->
                            m.methodName("run")
                                .parameter(
                                    p -> p.parameterName("a").parameterTypeName(String.class)))
                    .method(
                        m ->
                            m.methodName("run")
                                .parameter(
                                    p -> p.parameterName("a").parameterTypeName(Integer.class)))
                    .build()));
  }

  @Test
  void duplicateFieldNamesFail() {
    assertFailsValidationWithMessage(
        "Duplicate field name 'value'",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .classField(f -> f.fieldName("value").fieldType(String.class))
            .classField(f -> f.fieldName("value").fieldType(Integer.class))
            .build());
  }

  @Test
  void duplicateNestedTypeNamesFail() {
    assertFailsValidationWithMessage(
        "Duplicate nested type name 'With'",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .nestedType(n -> n.typeName("With").kind(NestedTypeKind.INTERFACE))
            .nestedType(n -> n.typeName("With").kind(NestedTypeKind.CLASS))
            .build());
  }

  @Test
  void nestedTypeCollidingWithTargetClassFails() {
    assertFailsValidationWithMessage(
        "collides with the target class name",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .nestedType(n -> n.typeName("Target").kind(NestedTypeKind.CLASS))
            .build());
  }

  @Test
  void reservedWordFieldNameFails() {
    assertFailsValidationWithMessage(
        "'class' is a Java reserved word",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .classField(f -> f.fieldName("class").fieldType(String.class))
            .build());
  }

  @Test
  void illegalIdentifierParameterNameFails() {
    assertFailsValidationWithMessage(
        "'1st' is not a legal Java identifier",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .method(
                m ->
                    m.methodName("run")
                        .parameter(p -> p.parameterName("1st").parameterTypeName(String.class)))
            .build());
  }

  /** Type references may share simple names because generators can fully qualify them. */
  @Test
  void simpleNameCollisionOfReferencedTypesPasses() {
    assertDoesNotThrow(
        () ->
            GenerationTargetValidator.validate(
                GenerationTargetClassDtoBuilder.create()
                    .typeName("com.example", "Target")
                    .classField(f -> f.fieldName("utilDate").fieldType("java.util", "Date"))
                    .classField(f -> f.fieldName("sqlDate").fieldType("java.sql", "Date"))
                    .build()));
  }

  @Test
  void allViolationsCollectedInOneException() {
    // multiple violations must be collected into one exception, so this test cannot use the
    // single-message helper
    CodeGenerationException thrown =
        assertThrows(
            CodeGenerationException.class,
            () ->
                GenerationTargetValidator.validate(
                    GenerationTargetClassDtoBuilder.create()
                        .typeName("com.example", "Target")
                        .classField(f -> f.fieldName("value").fieldType(String.class))
                        .classField(f -> f.fieldName("value").fieldType(String.class))
                        .classField(f -> f.fieldName("class").fieldType(String.class))
                        .build()));
    assertTrue(thrown.getMessage().contains("Duplicate field name"));
    assertTrue(thrown.getMessage().contains("reserved word"));
  }

  @Test
  void blankConstructorParameterFails() {
    assertFailsValidationWithMessage(
        "Unnamed parameter in constructor of com.example.Target",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .constructor(c -> c.parameter(p -> p.parameterName("").parameterTypeName(String.class)))
            .build());
  }

  @Test
  void nestedTypeMethodViolationsAreReported() {
    assertFailsValidationWithMessage(
        "Unnamed parameter in method 'with'",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .nestedType(
                n ->
                    n.typeName("With")
                        .kind(NestedTypeKind.INTERFACE)
                        .method(
                            m ->
                                m.methodName("with")
                                    .parameter(
                                        p -> p.parameterName(" ").parameterTypeName(String.class))))
            .build());
  }

  /** Nested interfaces cannot declare constructors in Java. */
  @Test
  void constructorOnNestedInterfaceFails() {
    assertFailsValidationWithMessage(
        "cannot have constructors",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .nestedType(n -> n.typeName("With").kind(NestedTypeKind.INTERFACE).constructor(c -> {}))
            .build());
  }

  /** Interface fields missing constant properties are rejected. */
  @Test
  void fieldOnNestedInterfaceFails() {
    assertFailsValidationWithMessage(
        "must be static, final and initialized",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .nestedType(
                n ->
                    n.typeName("With")
                        .kind(NestedTypeKind.INTERFACE)
                        .classField(f -> f.fieldName("value").fieldType(String.class)))
            .build());
  }

  /** Interface fields missing any constant property are rejected. */
  @ParameterizedTest
  @CsvSource({
    "false,false,false",
    "false,false,true",
    "false,true,false",
    "false,true,true",
    "true,false,false",
    "true,false,true",
    "true,true,false"
  })
  void incompleteInterfaceConstantsFail(boolean isStatic, boolean isFinal, boolean initialized) {
    assertFailsValidationWithMessage(
        "must be static, final and initialized",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .nestedType(
                n ->
                    n.typeName("With")
                        .kind(NestedTypeKind.INTERFACE)
                        .classField(
                            f -> {
                              f.fieldName("value")
                                  .fieldType(String.class)
                                  .isStatic(isStatic)
                                  .isFinal(isFinal);
                              if (initialized) {
                                f.literalInitializer(
                                    """
                                    "hi"
                                    """
                                        .strip());
                              }
                            }))
            .build());
  }

  /** Constants (static, final, initialized) are legal on nested interfaces. */
  @Test
  void constantOnNestedInterfacePasses() {
    assertDoesNotThrow(
        () ->
            GenerationTargetValidator.validate(
                GenerationTargetClassDtoBuilder.create()
                    .typeName("com.example", "Target")
                    .nestedType(
                        n ->
                            n.typeName("With")
                                .kind(NestedTypeKind.INTERFACE)
                                .classField(
                                    f ->
                                        f.fieldName("GREETING")
                                            .fieldType(String.class)
                                            .isStatic()
                                            .isFinal()
                                            .literalInitializer(
                                                """
                                                "hi"
                                                """
                                                    .strip())))
                    .build()));
  }

  /** Enum constants on a nested class are rejected from the nested type's own members. */
  @Test
  void enumConstantsOnNestedClassFail() {
    assertFailsValidationWithMessage(
        "only enums can declare enum constants",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .nestedType(n -> n.typeName("Holder").kind(NestedTypeKind.CLASS).enumConstant("A"))
            .build());
  }

  /** Nested classes may declare fields and constructors; their content is validated recursively. */
  @Test
  void nestedClassMemberViolationsAreReported() {
    assertFailsValidationWithMessage(
        "class",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .nestedType(
                n ->
                    n.typeName("Holder")
                        .kind(NestedTypeKind.CLASS)
                        .classField(f -> f.fieldName("class").fieldType(String.class)))
            .build());
  }

  /** Valid fields and constructors on nested classes pass validation. */
  @Test
  void validNestedClassMembersPass() {
    assertDoesNotThrow(
        () ->
            GenerationTargetValidator.validate(
                GenerationTargetClassDtoBuilder.create()
                    .typeName("com.example", "Target")
                    .nestedType(
                        n ->
                            n.typeName("Holder")
                                .kind(NestedTypeKind.CLASS)
                                .classField(f -> f.fieldName("value").fieldType(String.class))
                                .constructor(
                                    c ->
                                        c.parameter(
                                            p ->
                                                p.parameterName("value")
                                                    .parameterTypeName(String.class))))
                    .build()));
  }

  /** Return type and access modifier are not part of a Java method signature. */
  @Test
  void duplicateSignatureIgnoresReturnTypeAndAccess() {
    assertFailsValidationWithMessage(
        "Duplicate method signature",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .method(
                m ->
                    m.methodName("run")
                        .returnType(String.class)
                        .modifier(AccessModifier.PUBLIC)
                        .parameter(p -> p.parameterName("a").parameterTypeName(String.class)))
            .method(
                m ->
                    m.methodName("run")
                        .returnType(Integer.class)
                        .modifier(AccessModifier.PRIVATE)
                        .parameter(p -> p.parameterName("b").parameterTypeName(String.class)))
            .build());
  }

  /** Generic type arguments are erased and do not make two parameter lists distinct. */
  @Test
  void genericArgumentsDoNotChangeErasedSignature() {
    assertFailsValidationWithMessage(
        "Duplicate method signature",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .method(
                m ->
                    m.methodName("run")
                        .parameter(
                            p ->
                                p.parameterName("a")
                                    .parameterTypeNameGeneric(java.util.List.class, String.class)))
            .method(
                m ->
                    m.methodName("run")
                        .parameter(
                            p ->
                                p.parameterName("b")
                                    .parameterTypeNameGeneric(java.util.List.class, Integer.class)))
            .build());
  }

  /** Varargs and the corresponding array type have the same Java signature. */
  @Test
  void arraySignaturesDoNotConfuseScalarAndArrayTypes() {
    assertFailsValidationWithMessage(
        "java.lang.String[]",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .method(
                m ->
                    m.methodName("run")
                        .parameter(
                            p -> p.parameterName("varargs").parameterTypeNameArray(String.class)))
            .method(
                m ->
                    m.methodName("run")
                        .parameter(
                            p -> p.parameterName("array").parameterTypeNameArray(String.class)))
            .build());

    assertDoesNotThrow(
        () ->
            GenerationTargetValidator.validate(
                GenerationTargetClassDtoBuilder.create()
                    .typeName("com.example", "Target")
                    .method(
                        m ->
                            m.methodName("run")
                                .parameter(
                                    p -> p.parameterName("scalar").parameterTypeName(String.class)))
                    .method(
                        m ->
                            m.methodName("run")
                                .parameter(
                                    p ->
                                        p.parameterName("array")
                                            .parameterTypeNameArray(String.class)))
                    .build()));
  }

  /** Leading and trailing whitespace make an identifier illegal instead of being trimmed away. */
  @Test
  void whitespacePaddedIdentifierFails() {
    assertFailsValidationWithMessage(
        "not a legal Java identifier",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .method(
                m ->
                    m.methodName("run")
                        .parameter(p -> p.parameterName(" input ").parameterTypeName(String.class)))
            .build());
  }

  /** Explicit imports participate in simple-name collision validation. */
  @Test
  void explicitImportCollisionFails() {
    assertFailsValidationWithMessage(
        "Simple name collision",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .importStatement(new TypeName("java.util", "Date"))
            .importStatement(new TypeName("java.sql", "Date"))
            .build());
  }

  /** Two static imports of the same member name from different owners cannot both be used. */
  @Test
  void staticImportCollisionFails() {
    assertFailsValidationWithMessage(
        "Static import collision",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .importStatement(new StaticImport(TypeName.of(String.class), "valueOf"))
            .importStatement(new StaticImport(TypeName.of(Integer.class), "valueOf"))
            .build());
  }

  /** Repeated static imports of the very same member are not a collision. */
  @Test
  void identicalStaticImportsPass() {
    assertDoesNotThrow(
        () ->
            GenerationTargetValidator.validate(
                GenerationTargetClassDtoBuilder.create()
                    .typeName("com.example", "Target")
                    .importStatement(new StaticImport(TypeName.of(String.class), "valueOf"))
                    .importStatement(new StaticImport(TypeName.of(String.class), "valueOf"))
                    .build()));
  }

  /** Method type variables are name-bearing and therefore validated as well. */
  @Test
  void reservedWordMethodTypeVariableFails() {
    assertFailsValidationWithMessage(
        "type variable 'class' is a Java reserved word",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .method(m -> m.methodName("run").genericParameter(g -> g.name("class")))
            .build());
  }

  /** Type-variable names do not matter after erasure; their first bounds do. */
  @Test
  void typeVariableErasureFollowsJavaSignatureRules() {
    assertFailsValidationWithMessage(
        "Duplicate method signature",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .method(
                m ->
                    m.methodName("run")
                        .genericParameter(g -> g.name("T"))
                        .parameter(
                            p -> p.parameterName("a").parameterTypeName(new TypeNameVariable("T"))))
            .method(
                m ->
                    m.methodName("run")
                        .genericParameter(g -> g.name("S"))
                        .parameter(
                            p -> p.parameterName("b").parameterTypeName(new TypeNameVariable("S"))))
            .build());

    assertDoesNotThrow(
        () ->
            GenerationTargetValidator.validate(
                GenerationTargetClassDtoBuilder.create()
                    .typeName("com.example", "Target")
                    .method(
                        m ->
                            m.methodName("run")
                                .genericParameter(g -> g.name("T").upperBound(Number.class))
                                .parameter(
                                    p ->
                                        p.parameterName("a")
                                            .parameterTypeName(new TypeNameVariable("T"))))
                    .method(
                        m ->
                            m.methodName("run")
                                .genericParameter(g -> g.name("T").upperBound(Integer.class))
                                .parameter(
                                    p ->
                                        p.parameterName("b")
                                            .parameterTypeName(new TypeNameVariable("T"))))
                    .build()));
  }

  /** Class type variables are erased using their first bound in member signatures. */
  @Test
  void classTypeVariableErasureFollowsJavaSignatureRules() {
    assertFailsValidationWithMessage(
        "Duplicate method signature",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .generic(g -> g.name("T").upperBound(Number.class))
            .method(
                m ->
                    m.methodName("run")
                        .parameter(
                            p ->
                                p.parameterName("generic")
                                    .parameterTypeName(new TypeNameVariable("T"))))
            .method(
                m ->
                    m.methodName("run")
                        .parameter(p -> p.parameterName("raw").parameterTypeName(Number.class)))
            .build());
  }

  /** Constructor parameter names and access modifiers do not make signatures distinct. */
  @Test
  void duplicateConstructorSignaturesFail() {
    assertFailsValidationWithMessage(
        "Duplicate constructor signature",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .constructor(
                c -> c.parameter(p -> p.parameterName("first").parameterTypeName(String.class)))
            .constructor(
                c -> c.parameter(p -> p.parameterName("second").parameterTypeName(String.class)))
            .build());
  }

  @Test
  void interfaceWithConstructorsIsRejected() {
    CodeGenerationException exception =
        assertThrows(
            CodeGenerationException.class,
            () -> GenerationTargetValidator.validate(interfaceWithConstructor()));
    assertTrue(exception.getMessage().contains("interfaces cannot have constructors"));
  }

  /** Interface fields are legal Java only as complete constants. */
  @Test
  void nonConstantInterfaceFieldIsRejected() {
    CodeGenerationException exception =
        assertThrows(
            CodeGenerationException.class,
            () -> GenerationTargetValidator.validate(interfaceWithField()));
    assertTrue(exception.getMessage().contains("must be static, final and initialized"));
  }

  /** A complete constant on an interface is valid Java. */
  @Test
  void constantOnInterfacePasses() {
    GenerationTargetClassDto dto = interfaceWithField();
    dto.getClassFields().get(0).setStatic(true);
    dto.getClassFields().get(0).setFinal(true);
    dto.getClassFields().get(0).setLiteralInitializer("\"value\"");

    assertDoesNotThrow(() -> GenerationTargetValidator.validate(dto));
  }

  @Test
  void enumWithGenericsIsRejected() {
    CodeGenerationException exception =
        assertThrows(
            CodeGenerationException.class,
            () -> GenerationTargetValidator.validate(enumWithGenerics()));
    assertTrue(exception.getMessage().contains("enums cannot be generic"));
  }

  @Test
  void recordComponentFieldWithInitializerIsRejected() {
    CodeGenerationException exception =
        assertThrows(
            CodeGenerationException.class,
            () ->
                GenerationTargetValidator.validate(
                    GenerationTargetRecordDtoBuilder.create()
                        .typeName("com.example", "Target")
                        .recordComponent(
                            f ->
                                f.fieldName("x")
                                    .fieldType(String.class)
                                    .literalInitializer("\"init\""))
                        .build()));
    assertTrue(exception.getMessage().contains("literal initializer"));
  }

  @Test
  void recordWithPlainComponentFieldsPasses() {
    assertDoesNotThrow(
        () ->
            GenerationTargetValidator.validate(
                GenerationTargetRecordDtoBuilder.create()
                    .typeName("com.example", "Target")
                    .recordComponent(f -> f.fieldName("x").fieldType(String.class))
                    .build()));
  }

  /** Enum constants are legal enum members; rendering limitations are backend concerns. */
  @Test
  void enumConstantsOnEnumPass() {
    assertDoesNotThrow(
        () ->
            GenerationTargetValidator.validate(
                GenerationTargetEnumDtoBuilder.create()
                    .enumConstant("A")
                    .typeName("com.example", "Target")
                    .build()));
  }

  /** Public enum constructors are illegal Java. */
  @Test
  void publicEnumConstructorIsRejected() {
    assertFailsValidationWithMessage(
        "enum constructors cannot be public or protected",
        GenerationTargetEnumDtoBuilder.create()
            .typeName("com.example", "Target")
            .constructor(c -> c.visibility(AccessModifier.PUBLIC))
            .build());
  }

  /** Protected constructors on nested enums are illegal Java. */
  @Test
  void protectedNestedEnumConstructorIsRejected() {
    assertFailsValidationWithMessage(
        "enum constructors cannot be public or protected",
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Target")
            .nestedType(
                n ->
                    n.typeName("Mode")
                        .kind(NestedTypeKind.ENUM)
                        .constructor(c -> c.visibility(AccessModifier.PROTECTED)))
            .build());
  }

  /** Private and package-private enum constructors are legal Java. */
  @Test
  void nonPublicEnumConstructorsPass() {
    assertDoesNotThrow(
        () ->
            GenerationTargetValidator.validate(
                GenerationTargetEnumDtoBuilder.create()
                    .typeName("com.example", "Target")
                    .constructor(c -> c.visibility(AccessModifier.PRIVATE))
                    .constructor(
                        c ->
                            c.visibility(AccessModifier.PACKAGE_PRIVATE)
                                .parameter(
                                    p -> p.parameterName("value").parameterTypeName(String.class)))
                    .build()));
  }

  @Test
  void annotationTypeWithConstructorsIsRejected() {
    CodeGenerationException exception =
        assertThrows(
            CodeGenerationException.class,
            () -> GenerationTargetValidator.validate(annotationTypeWithConstructor()));
    assertTrue(exception.getMessage().contains("annotation types cannot have constructors"));
  }

  @Test
  void annotationElementWithVoidReturnIsRejected() {
    CodeGenerationException exception =
        assertThrows(
            CodeGenerationException.class,
            () ->
                GenerationTargetValidator.validate(
                    GenerationTargetAnnotationTypeDtoBuilder.create()
                        .typeName("com.example", "A")
                        .method(
                            m ->
                                m.methodName("broken")
                                    .returnType(
                                        org.javahelpers.codegen.model.type.TypeNamePrimitive.VOID)
                                    .modifier(AccessModifier.PUBLIC))
                        .build()));
    assertTrue(exception.getMessage().contains("must return a value"));
  }

  @Test
  void genericAnnotationElementIsRejected() {
    CodeGenerationException exception =
        assertThrows(
            CodeGenerationException.class,
            () ->
                GenerationTargetValidator.validate(
                    GenerationTargetAnnotationTypeDtoBuilder.create()
                        .typeName("com.example", "A")
                        .method(
                            m ->
                                m.methodName("broken")
                                    .returnType(String.class)
                                    .modifier(AccessModifier.PUBLIC)
                                    .genericParameter(g -> g.name("T")))
                        .build()));
    assertTrue(exception.getMessage().contains("cannot declare type parameters"));
  }

  @Test
  void nestedAnnotationElementWithParametersIsRejected() {
    CodeGenerationException exception =
        assertThrows(
            CodeGenerationException.class,
            () ->
                GenerationTargetValidator.validate(
                    GenerationTargetClassDtoBuilder.create()
                        .typeName("com.example", "Host")
                        .nestedType(
                            n ->
                                n.typeName("Marker")
                                    .kind(NestedTypeKind.ANNOTATION_TYPE)
                                    .method(
                                        m ->
                                            m.methodName("value")
                                                .returnType(String.class)
                                                .parameter(
                                                    pa ->
                                                        pa.parameterName("illegal")
                                                            .parameterTypeName(String.class))))
                        .build()));
    assertTrue(exception.getMessage().contains("annotation elements cannot have parameters"));
  }

  @Test
  void validEnumAndRecordPass() {
    assertDoesNotThrow(
        () ->
            GenerationTargetValidator.validate(
                GenerationTargetEnumDtoBuilder.create()
                    .typeName("com.example", "SomeEnum")
                    .build()));
    assertDoesNotThrow(
        () ->
            GenerationTargetValidator.validate(
                GenerationTargetRecordDtoBuilder.create()
                    .typeName("com.example", "SomeRecord")
                    .recordComponent(f -> f.fieldName("x").fieldType(String.class))
                    .build()));
  }

  @Test
  void factoryMethodsPresetKind() {
    var enumTarget = GenerationTargetEnumDtoBuilder.create().typeName("com.example", "E").build();
    Assertions.assertEquals(TypeKind.ENUM, enumTarget.getKind());
    var interfaceTarget =
        GenerationTargetInterfaceDtoBuilder.create().typeName("com.example", "I").build();
    Assertions.assertEquals(TypeKind.INTERFACE, interfaceTarget.getKind());
    var recordTarget =
        GenerationTargetRecordDtoBuilder.create().typeName("com.example", "R").build();
    Assertions.assertEquals(TypeKind.RECORD, recordTarget.getKind());
    var annotationTarget =
        GenerationTargetAnnotationTypeDtoBuilder.create().typeName("com.example", "A").build();
    Assertions.assertEquals(TypeKind.ANNOTATION_TYPE, annotationTarget.getKind());
  }

  @Test
  void recordConstructorWithArbitraryParametersPasses() {
    // records allow overloaded constructors with any parameters as long as they delegate to the
    // canonical constructor — delegation is the user's responsibility, not validated here
    assertDoesNotThrow(
        () ->
            GenerationTargetValidator.validate(
                GenerationTargetRecordDtoBuilder.create()
                    .typeName("com.example", "Target")
                    .recordComponent(f -> f.fieldName("x").fieldType(String.class))
                    .constructor(
                        c ->
                            c.parameter(
                                p -> p.parameterName("other").parameterTypeName(String.class)))
                    .build()));
  }

  @Test
  void recordConstructorWithoutParametersPasses() {
    assertDoesNotThrow(
        () ->
            GenerationTargetValidator.validate(
                GenerationTargetRecordDtoBuilder.create()
                    .typeName("com.example", "Target")
                    .recordComponent(f -> f.fieldName("x").fieldType(String.class))
                    .constructor(c -> {})
                    .build()));
  }

  @Test
  void recordConstructorMatchingComponentsPasses() {
    assertDoesNotThrow(
        () ->
            GenerationTargetValidator.validate(
                GenerationTargetRecordDtoBuilder.create()
                    .typeName("com.example", "Target")
                    .recordComponent(f -> f.fieldName("x").fieldType(String.class))
                    .constructor(
                        c -> c.parameter(p -> p.parameterName("x").parameterTypeName(String.class)))
                    .build()));
  }

  /**
   * Asserts that validating the target fails with a {@link CodeGenerationException} containing the
   * expected message.
   *
   * @param expectedMessage expected message fragment
   * @param target generation target to validate
   */
  private static void assertFailsValidationWithMessage(
      String expectedMessage, GenerationTargetClassDto target) {
    CodeGenerationException thrown =
        assertThrows(
            CodeGenerationException.class, () -> GenerationTargetValidator.validate(target));
    assertTrue(thrown.getMessage().contains(expectedMessage));
  }

  // illegal kind states cannot be expressed through the specialized builders (by design) — the
  // negative validation tests construct them through the mutable DTO directly

  private static GenerationTargetClassDto interfaceWithConstructor() {
    GenerationTargetClassDto dto =
        GenerationTargetInterfaceDtoBuilder.create().typeName("com.example", "Target").build();
    dto.addConstructor(ConstructorDtoBuilder.create().build());
    return dto;
  }

  private static GenerationTargetClassDto interfaceWithField() {
    GenerationTargetClassDto dto =
        GenerationTargetInterfaceDtoBuilder.create().typeName("com.example", "Target").build();
    dto.addClassField(ClassFieldDtoBuilder.create().fieldName("x").fieldType(String.class).build());
    return dto;
  }

  private static GenerationTargetClassDto enumWithGenerics() {
    GenerationTargetClassDto dto =
        GenerationTargetEnumDtoBuilder.create().typeName("com.example", "Target").build();
    dto.addGeneric(GenericParameterDtoBuilder.create().name("T").build());
    return dto;
  }

  private static GenerationTargetClassDto annotationTypeWithConstructor() {
    GenerationTargetClassDto dto =
        GenerationTargetAnnotationTypeDtoBuilder.create().typeName("com.example", "Target").build();
    dto.addConstructor(ConstructorDtoBuilder.create().build());
    return dto;
  }

  @Test
  void annotationKindLiteralInitializerIsRejected() {
    GenerationTargetClassDto target =
        GenerationTargetClassDtoBuilder.create()
            .typeName("test", "Target")
            .classField(
                f ->
                    f.fieldName("marker")
                        .fieldType(org.javahelpers.codegen.model.type.TypeName.of(String.class))
                        .literalInitializer(
                            new org.javahelpers.codegen.model.expression.ValueExpression(
                                org.javahelpers.codegen.model.annotation.AnnotationDtoBuilder
                                    .create()
                                    .annotationType("test.anno", "Marker")
                                    .build())))
            .build();

    CodeGenerationException exception =
        assertThrows(
            CodeGenerationException.class, () -> GenerationTargetValidator.validate(target));
    assertTrue(
        exception.getMessage().contains("marker"),
        "violation should name the field: " + exception.getMessage());
  }

  @Nested
  class DuplicateAnnotations {
    @TestFactory
    Stream<DynamicTest> rejectsDuplicatesOnEachElement() {
      var duplicate = annotation(Single.class);
      record Fixture(String element, Consumer<GenerationTargetClassDtoBuilder> configure) {}
      return Stream.of(
              new Fixture("class", b -> b.classAnnotation(duplicate).classAnnotation(duplicate)),
              new Fixture(
                  "method 'run'",
                  b ->
                      b.method(
                          m -> m.methodName("run").annotation(duplicate).annotation(duplicate))),
              new Fixture(
                  "constructor",
                  b -> b.constructor(c -> c.annotation(duplicate).annotation(duplicate))),
              new Fixture(
                  "parameter 'input'",
                  b ->
                      b.method(
                          m ->
                              m.methodName("run")
                                  .parameter(
                                      p ->
                                          p.parameterName("input")
                                              .parameterTypeName(String.class)
                                              .annotation(duplicate)
                                              .annotation(duplicate)))),
              new Fixture(
                  "nested type 'N'",
                  b ->
                      b.nestedType(
                          n -> n.typeName("N").annotation(duplicate).annotation(duplicate))),
              new Fixture(
                  "type-use on field 'data'",
                  b -> b.classField(f -> f.fieldName("data").fieldType(duplicateType()))),
              new Fixture(
                  "interface 'Runnable'",
                  b -> {
                    var type = new InterfaceName("java.lang", "Runnable");
                    type.addAnnotation(duplicate);
                    type.addAnnotation(duplicate);
                    b.interfaceName(type);
                  }))
          .map(
              f ->
                  DynamicTest.dynamicTest(
                      f.element(),
                      () -> {
                        var builder =
                            GenerationTargetClassDtoBuilder.create().typeName("test", "Host");
                        f.configure().accept(builder);
                        var exception =
                            assertThrows(
                                CodeGenerationException.class,
                                () ->
                                    GenerationTargetValidator.validate(
                                        builder.build(), ANNOTATION_TYPES));
                        assertTrue(
                            exception.getMessage().contains(f.element()), exception::getMessage);
                        assertTrue(
                            exception.getMessage().contains(Single.class.getCanonicalName()),
                            exception::getMessage);
                      }));
    }

    @TestFactory
    Stream<DynamicTest> rejectsDuplicatesInsideCompositeTypes() {
      return Stream.<TypeName>of(
              TypeNameArray.of(duplicateType()),
              new TypeNameGeneric(TypeName.of(List.class), duplicateType()),
              new TypeNameNested(duplicateType(), "N"),
              new TypeNameGeneric(
                  TypeName.of(List.class), TypeNameWildcard.extendsBound(duplicateType())))
          .map(
              type ->
                  DynamicTest.dynamicTest(
                      type.getClass().getSimpleName(),
                      () -> {
                        var target =
                            GenerationTargetClassDtoBuilder.create()
                                .typeName("test", "Host")
                                .classField(f -> f.fieldName("data").fieldType(type))
                                .build();
                        assertThrows(
                            CodeGenerationException.class,
                            () -> GenerationTargetValidator.validate(target, ANNOTATION_TYPES));
                      }));
    }

    @Test
    void classAdderAndCopyRetainIdenticalAnnotations() {
      var target =
          GenerationTargetClassDtoBuilder.create()
              .typeName("test", "Host")
              .classAnnotation(annotation(Tag.class))
              .classAnnotation(annotation(Tag.class))
              .build();
      target.addClassAnnotation(annotation(Tag.class));
      assertEquals(3, target.getClassAnnotations().size());
      assertEquals(target.getClassAnnotations(), target.with(b -> {}).getClassAnnotations());
      assertDoesNotThrow(() -> GenerationTargetValidator.validate(target, ANNOTATION_TYPES));
    }

    @Test
    void repeatableAnnotationsWithDifferentMembersAreAllowed() {
      var first = annotation(Tag.class);
      var second = annotation(Tag.class);
      first.addMember("value", "1");
      second.addMember("value", "2");
      var target =
          GenerationTargetClassDtoBuilder.create()
              .typeName("test", "Host")
              .classAnnotation(first)
              .classAnnotation(second)
              .build();
      assertDoesNotThrow(() -> GenerationTargetValidator.validate(target, ANNOTATION_TYPES));
    }

    @Test
    void nonRepeatableAnnotationsWithDifferentMembersAreRejected() {
      var first = annotation(Single.class);
      var second = annotation(Single.class);
      first.addMember("value", "1");
      second.addMember("value", "2");
      var target =
          GenerationTargetClassDtoBuilder.create()
              .typeName("test", "Host")
              .classAnnotation(first)
              .classAnnotation(second)
              .build();
      assertThrows(
          CodeGenerationException.class,
          () -> GenerationTargetValidator.validate(target, ANNOTATION_TYPES));
    }

    @Test
    void differentAnnotationTypesAndSeparateElementsAreAllowed() {
      var target =
          GenerationTargetClassDtoBuilder.create()
              .typeName("test", "Host")
              .classAnnotation(annotation(Single.class))
              .classAnnotation(annotation(Deprecated.class))
              .method(m -> m.methodName("run").annotation(annotation(Single.class)))
              .build();
      assertDoesNotThrow(() -> GenerationTargetValidator.validate(target, ANNOTATION_TYPES));
    }

    @Test
    void unresolvedAnnotationTypesAreNotRejected() {
      var annotation =
          AnnotationDtoBuilder.create().annotationType("not.loadable", "Unknown").build();
      var target =
          GenerationTargetClassDtoBuilder.create()
              .typeName("test", "Host")
              .classAnnotation(annotation)
              .classAnnotation(annotation)
              .build();
      assertEquals(2, target.getClassAnnotations().size());
      assertDoesNotThrow(() -> GenerationTargetValidator.validate(target, ANNOTATION_TYPES));
    }

    @Test
    void emptyAnnotationsAreAllowed() {
      assertDoesNotThrow(
          () ->
              GenerationTargetValidator.validate(
                  GenerationTargetClassDtoBuilder.create().typeName("test", "Host").build(),
                  ANNOTATION_TYPES));
    }

    private static final AnnotationTypeResolver ANNOTATION_TYPES =
        name -> {
          if (name.equals(Single.class.getCanonicalName())
              || name.equals(Deprecated.class.getCanonicalName())) {
            return Optional.of(false);
          }
          if (name.equals(Tag.class.getCanonicalName())) {
            return Optional.of(true);
          }
          return Optional.empty();
        };

    @Target({
      ElementType.TYPE,
      ElementType.METHOD,
      ElementType.CONSTRUCTOR,
      ElementType.PARAMETER,
      ElementType.TYPE_USE
    })
    @interface Single {
      int value() default 0;
    }

    @Repeatable(Tags.class)
    @interface Tag {
      int value() default 0;
    }

    @interface Tags {
      Tag[] value();
    }

    private static AnnotationDto annotation(Class<?> type) {
      return AnnotationDtoBuilder.create()
          .annotationType(TypeName.parse(type.getCanonicalName()))
          .build();
    }

    private static TypeName duplicateType() {
      TypeName type = TypeName.of(String.class);
      type.addAnnotation(annotation(Single.class));
      type.addAnnotation(annotation(Single.class));
      return type;
    }
  }

  private static GenerationTargetClassDto annotationWithField(
      boolean nested, boolean isStatic, boolean isFinal, boolean initialized) {
    ClassFieldDto field =
        ClassFieldDtoBuilder.create()
            .fieldName("VALUE")
            .fieldType(String.class)
            .isStatic(isStatic)
            .isFinal(isFinal)
            .build();
    if (initialized) {
      field.setLiteralInitializer(
          """
          "value"
          """
              .strip());
    }
    GenerationTargetClassDto target =
        GenerationTargetClassDtoBuilder.create().typeName("com.example", "Host").build();
    if (nested) {
      target.addNestedType(
          NestedTypeDtoBuilder.create()
              .typeName("Marker")
              .kind(NestedTypeKind.ANNOTATION_TYPE)
              .classField(field)
              .build());
    } else {
      target.setKind(TypeKind.ANNOTATION_TYPE);
      target.addClassField(field);
    }
    return target;
  }
}

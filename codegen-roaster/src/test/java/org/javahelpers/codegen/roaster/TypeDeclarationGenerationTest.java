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

package org.javahelpers.codegen.roaster;

import static com.google.testing.compile.CompilationSubject.assertThat;
import static org.javahelpers.codegen.testing.ProcessorAsserts.assertNormalizedEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.testing.compile.Compilation;
import com.google.testing.compile.JavaFileObjects;
import java.util.ArrayList;
import java.util.List;
import javax.tools.JavaFileObject;
import org.javahelpers.codegen.CodeGenerationException;
import org.javahelpers.codegen.enums.AccessModifier;
import org.javahelpers.codegen.enums.FormattingMode;
import org.javahelpers.codegen.model.core.GenerationTargetDto;
import org.javahelpers.codegen.model.declaration.AnnotationTypeDeclarationDtoBuilder;
import org.javahelpers.codegen.model.declaration.ClassDeclarationDtoBuilder;
import org.javahelpers.codegen.model.declaration.EnumDeclarationDtoBuilder;
import org.javahelpers.codegen.model.declaration.RecordDeclarationDtoBuilder;
import org.javahelpers.codegen.model.declaration.TypeDeclarationDto;
import org.javahelpers.codegen.model.type.TypeNamePrimitive;
import org.javahelpers.codegen.testing.CodegenTestUtils;
import org.javahelpers.codegen.testing.TestingGenerationEnvironment;
import org.javahelpers.codegen.validation.GenerationTargetValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TypeDeclarationGenerationTest {

  @ParameterizedTest
  @ValueSource(booleans = {false, true})
  void rejectsCompactRecordConstructorsExplicitly(boolean nested) throws Exception {
    GenerationTargetDto target =
        target(
            RecordDeclarationDtoBuilder.create()
                .name("Point")
                .visibility(AccessModifier.PUBLIC)
                .constructor(c -> c.code("x = Math.abs(x);"))
                .build(),
            nested);
    GenerationTargetValidator.validate(target);
    CodeGenerationException error =
        assertThrows(CodeGenerationException.class, () -> generate(target));
    assertEquals(
        "Roaster cannot generate compact constructors for record '%s'"
            .formatted(nested ? "com.example.Host.Point" : "com.example.Point"),
        error.getMessage());
  }

  @ParameterizedTest
  @ValueSource(booleans = {false, true})
  void rejectsRecordStaticFieldsExplicitly(boolean nested) throws Exception {
    GenerationTargetDto target =
        target(
            RecordDeclarationDtoBuilder.create()
                .name("Point")
                .visibility(AccessModifier.PUBLIC)
                .staticField(f -> f.fieldName("count").fieldType(TypeNamePrimitive.INT).isStatic())
                .build(),
            nested);
    GenerationTargetValidator.validate(target);
    CodeGenerationException error =
        assertThrows(CodeGenerationException.class, () -> generate(target));
    assertEquals(
        "Roaster cannot generate static fields for record '%s'"
            .formatted(nested ? "com.example.Host.Point" : "com.example.Point"),
        error.getMessage());
  }

  @ParameterizedTest
  @ValueSource(booleans = {false, true})
  void annotationConstantsAreRejectedAtBothLevels(boolean nested) throws Exception {
    GenerationTargetDto target =
        target(
            AnnotationTypeDeclarationDtoBuilder.create()
                .name("Marker")
                .visibility(AccessModifier.PUBLIC)
                .constantField(
                    f ->
                        f.fieldName("COUNT")
                            .fieldType(TypeNamePrimitive.INT)
                            .isStatic()
                            .isFinal()
                            .literalInitializer("1"))
                .build(),
            nested);
    GenerationTargetValidator.validate(target);
    CodeGenerationException error =
        assertThrows(CodeGenerationException.class, () -> generate(target));
    assertEquals(
        "Roaster cannot generate annotation constants for annotation type '%s'"
            .formatted(nested ? "com.example.Host.Marker" : "com.example.Marker"),
        error.getMessage());
  }

  @Test
  void rejectsNestedAnnotationConstantsInsteadOfDroppingThem() throws Exception {
    GenerationTargetDto target =
        target(
            "com.example",
            ClassDeclarationDtoBuilder.create()
                .name("Host")
                .nestedAnnotationType(
                    n ->
                        n.name("Marker")
                            .visibility(AccessModifier.PUBLIC)
                            .constantField(
                                f ->
                                    f.fieldName("VALUE")
                                        .fieldType(String.class)
                                        .isStatic()
                                        .isFinal()
                                        .literalInitializer(
                                            """
                                        "value"
                                        """
                                                .strip())))
                .build());
    GenerationTargetValidator.validate(target);

    CodeGenerationException error =
        assertThrows(CodeGenerationException.class, () -> generate(target));

    assertEquals(
        """
        Roaster cannot generate annotation constants for annotation type 'com.example.Host.Marker'""",
        error.getMessage());
  }

  /** A constructor declared without parameters is not silently rewritten to the canonical form. */
  @Test
  void rejectsParameterlessRecordConstructorAsCompactForm() throws Exception {
    GenerationTargetDto classDef =
        target(
            "com.example",
            ClassDeclarationDtoBuilder.create()
                .name("Dto")
                .nestedRecord(
                    n ->
                        n.name("Point")
                            .visibility(AccessModifier.PUBLIC)
                            .component(f -> f.fieldName("x").fieldType(TypeNamePrimitive.INT))
                            .component(f -> f.fieldName("y").fieldType(TypeNamePrimitive.INT))
                            .constructor(
                                c ->
                                    c.code(
                                        """
                                    int sum = x + y;
                                    """)))
                .build());

    // a parameterless constructor on a record is the compact constructor (records cannot declare
    // a no-arg constructor); Roaster cannot render the compact form and must reject explicitly
    CodeGenerationException error =
        assertThrows(CodeGenerationException.class, () -> generate(classDef));
    assertEquals(
        "Roaster cannot generate compact constructors for record 'com.example.Dto.Point'",
        error.getMessage());
  }

  /** A consumer can use every supported annotation element type in an annotation instance. */
  private static GenerationTargetDto target(TypeDeclarationDto declaration, boolean nested) {
    return target(
        "com.example",
        nested
            ? ClassDeclarationDtoBuilder.create()
                .name("Host")
                .visibility(AccessModifier.PUBLIC)
                .nestedType(declaration)
                .build()
            : declaration);
  }

  @Test
  void rendersTopLevelEnumConstantBodyAsTextBlock() throws Exception {
    GenerationTargetDto classDef =
        target(
            "com.example",
            EnumDeclarationDtoBuilder.create()
                .name("Speed")
                .visibility(AccessModifier.PUBLIC)
                .constant(
                    c ->
                        c.name("FAST")
                            .argument("100")
                            .field(f -> f.fieldName("cache").fieldType(TypeNamePrimitive.INT))
                            .method(
                                m ->
                                    m.methodName("speed")
                                        .modifier(AccessModifier.PUBLIC)
                                        .returnType(TypeNamePrimitive.INT)
                                        .code("return 100;")))
                .constant(c -> c.name("SLOW").argument("10"))
                .constructor(
                    cn ->
                        cn.visibility(AccessModifier.PRIVATE)
                            .parameter(
                                p ->
                                    p.parameterName("velocity")
                                        .parameterTypeName(TypeNamePrimitive.INT)))
                .build());

    String generated = generate(classDef);
    assertNormalizedEquals(
        """
        package com.example;
        public enum Speed {
          FAST(100) {
            private int cache;
            public int speed() {
              return 100;
            }
          },
          SLOW(10);

          private Speed(int velocity) {
          }
        }
        """,
        generated,
        "generated enum must match the expected source");
    assertCompilesAs("com.example.Speed", generated);
  }

  @Test
  void rendersDeeplyNestedTypesAtDepthThree() throws Exception {
    GenerationTargetDto classDef =
        target(
            "com.example",
            ClassDeclarationDtoBuilder.create()
                .name("Dto")
                .visibility(AccessModifier.PUBLIC)
                .nestedClass(
                    n ->
                        n.name("Middle")
                            .visibility(AccessModifier.PUBLIC)
                            .isStatic(true)
                            .nestedEnum(
                                e ->
                                    e.name("Inner")
                                        .visibility(AccessModifier.PUBLIC)
                                        .constant("ONE")
                                        .constant("TWO"))
                            .nestedRecord(
                                r ->
                                    r.name("Point")
                                        .visibility(AccessModifier.PUBLIC)
                                        .component(
                                            c ->
                                                c.fieldName("x").fieldType(TypeNamePrimitive.INT))))
                .build());

    String generated = generate(classDef);
    assertTrue(generated.contains("class Middle"), generated);
    assertTrue(generated.contains("enum Inner"), generated);
    assertTrue(generated.contains("record Point"), generated);
    assertCompiles(generated);
  }

  private static String generate(GenerationTargetDto classDef) throws Exception {
    TestingGenerationEnvironment env = TestingGenerationEnvironment.create();
    new RoasterCodeGenerator(env)
        .generateClass(classDef, new RoasterSourceFormatter(env.getLogger(), FormattingMode.NONE));
    return env.generatedSource();
  }

  /** Generates {@code classDef} and compares the complete emitted source with {@code expected}. */
  private static void assertGeneratedSource(String expected, GenerationTargetDto classDef)
      throws Exception {
    assertNormalizedEquals(
        expected,
        generate(classDef),
        "generated " + classDef.getTypeName().getClassName() + " must match the expected source");
  }

  /** Compiles generated source and optional consumers with the shared compile-testing support. */
  private static void assertCompiles(String source, String... consumers) {
    assertCompilesAs("com.example.Dto", source, consumers);
  }

  private static void assertCompilesAs(String typeName, String source, String... consumers) {
    List<JavaFileObject> files = new ArrayList<>();
    files.add(JavaFileObjects.forSourceString(typeName, source));
    for (String consumer : consumers) {
      files.add(CodegenTestUtils.forSource(consumer));
    }
    Compilation compilation = CodegenTestUtils.createCompiler().compile(files);
    assertThat(compilation).succeeded();
  }

  private static GenerationTargetDto target(String packageName, TypeDeclarationDto declaration) {
    GenerationTargetDto target = new GenerationTargetDto();
    target.setPackageName(packageName);
    target.setDeclaration(declaration);
    return target;
  }

  private static GenerationTargetDto target(
      String packageName, TypeDeclarationDto declaration, FormattingMode formattingMode) {
    GenerationTargetDto target = target(packageName, declaration);
    target.setFormattingMode(formattingMode);
    return target;
  }
}

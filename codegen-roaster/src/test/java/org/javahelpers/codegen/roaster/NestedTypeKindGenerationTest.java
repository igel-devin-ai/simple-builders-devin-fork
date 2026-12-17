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
import static org.javahelpers.codegen.model.type.NestedTypeDto.NestedTypeKind.ANNOTATION_TYPE;
import static org.javahelpers.codegen.model.type.NestedTypeDto.NestedTypeKind.CLASS;
import static org.javahelpers.codegen.model.type.NestedTypeDto.NestedTypeKind.ENUM;
import static org.javahelpers.codegen.model.type.NestedTypeDto.NestedTypeKind.RECORD;
import static org.javahelpers.codegen.testing.ProcessorAsserts.assertNormalizedEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.testing.compile.Compilation;
import com.google.testing.compile.JavaFileObjects;
import java.util.ArrayList;
import java.util.List;
import javax.tools.JavaFileObject;
import org.javahelpers.codegen.ClassCodeGenerator;
import org.javahelpers.codegen.CodeGenerationException;
import org.javahelpers.codegen.enums.AccessModifier;
import org.javahelpers.codegen.enums.FormattingMode;
import org.javahelpers.codegen.model.annotation.AnnotationDtoBuilder;
import org.javahelpers.codegen.model.core.GenerationTargetAnnotationTypeDtoBuilder;
import org.javahelpers.codegen.model.core.GenerationTargetClassDto;
import org.javahelpers.codegen.model.core.GenerationTargetClassDtoBuilder;
import org.javahelpers.codegen.model.core.GenerationTargetEnumDtoBuilder;
import org.javahelpers.codegen.model.expression.ValueExpression;
import org.javahelpers.codegen.model.type.TypeKind;
import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.codegen.model.type.TypeNameArray;
import org.javahelpers.codegen.model.type.TypeNamePrimitive;
import org.javahelpers.codegen.testing.CodegenTestUtils;
import org.javahelpers.codegen.testing.TestingGenerationEnvironment;
import org.javahelpers.codegen.validation.GenerationTargetValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class NestedTypeKindGenerationTest {

  @ParameterizedTest
  @EnumSource(value = TypeKind.class, names = "CLASS", mode = EnumSource.Mode.EXCLUDE)
  void rejectsUnsupportedTopLevelKindsThroughPublicSpi(TypeKind kind) throws Exception {
    GenerationTargetClassDto target =
        GenerationTargetClassDtoBuilder.create().typeName("com.example", "Target").build();
    target.setKind(kind);
    GenerationTargetValidator.validate(target);
    TestingGenerationEnvironment env = TestingGenerationEnvironment.create();
    ClassCodeGenerator generator = new RoasterCodeGenerator(env);

    CodeGenerationException error =
        assertThrows(
            CodeGenerationException.class,
            () ->
                generator.generateClass(
                    target, new RoasterSourceFormatter(env.getLogger(), FormattingMode.NONE)));

    assertEquals(
        """
        Roaster cannot generate top-level %s 'com.example.Target': only CLASS is supported at the top level"""
            .formatted(kind),
        error.getMessage());
  }

  @Test
  void rejectsTopLevelEnumConstantsInBackendNotCore() throws Exception {
    GenerationTargetClassDto target =
        GenerationTargetEnumDtoBuilder.create()
            .typeName("com.example", "Mode")
            .enumConstant("FAST")
            .build();
    GenerationTargetValidator.validate(target);

    CodeGenerationException error =
        assertThrows(CodeGenerationException.class, () -> generate(target));

    assertEquals(
        """
        Roaster cannot generate top-level ENUM 'com.example.Mode': only CLASS is supported at the top level""",
        error.getMessage());
  }

  @Test
  void rejectsNestedAnnotationConstantsInsteadOfDroppingThem() throws Exception {
    GenerationTargetClassDto target =
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Host")
            .nestedType(
                n ->
                    n.typeName("Marker")
                        .kind(ANNOTATION_TYPE)
                        .classField(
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
            .build();
    GenerationTargetValidator.validate(target);

    CodeGenerationException error =
        assertThrows(CodeGenerationException.class, () -> generate(target));

    assertEquals(
        """
        Roaster cannot generate annotation constants for nested annotation type 'com.example.Host.Marker'""",
        error.getMessage());
  }

  @Test
  void rendersNestedEnumWithConstants() throws Exception {
    GenerationTargetClassDto classDef =
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Dto")
            .nestedType(
                n -> n.typeName("Mode").kind(ENUM).enumConstant("FAST").enumConstant("SLOW"))
            .build();

    assertGeneratedSource(
        """
        package com.example;
        class Dto {
          public enum Mode {
            FAST, SLOW
          }
        }
        """,
        classDef);
  }

  @Test
  void rendersNestedRecordWithComponents() throws Exception {
    GenerationTargetClassDto classDef =
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Dto")
            .nestedType(
                n ->
                    n.typeName("Point")
                        .kind(RECORD)
                        .classField(f -> f.fieldName("x").fieldType(TypeNamePrimitive.INT))
                        .classField(f -> f.fieldName("y").fieldType(TypeNamePrimitive.INT)))
            .build();

    assertGeneratedSource(
        """
        package com.example;
        class Dto {
          public record Point(int x, int y) {
          }
        }
        """,
        classDef);
  }

  /** Record constructors render with exactly the parameters supplied by the model. */
  @Test
  void rendersRecordConstructorAsDeclared() throws Exception {
    GenerationTargetClassDto classDef =
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Dto")
            .nestedType(
                n ->
                    n.typeName("Point")
                        .kind(RECORD)
                        .classField(f -> f.fieldName("x").fieldType(TypeNamePrimitive.INT))
                        .constructor(
                            c ->
                                c.visibility(AccessModifier.PUBLIC)
                                    .parameter(
                                        p ->
                                            p.parameterName("x")
                                                .parameterTypeName(TypeNamePrimitive.INT))
                                    .code(
                                        """
                                        if (x < 0) {
                                          throw new IllegalArgumentException();
                                        }
                                        this.x = x;""")))
            .build();

    assertGeneratedSource(
        """
        package com.example;
        class Dto {
          public record Point(int x) {
            public Point(int x) {
              if (x < 0) {
                throw new IllegalArgumentException();
              }
              this.x = x;
            }
          }
        }
        """,
        classDef);
    assertCompiles(generate(classDef));
  }

  @Test
  void rendersNestedAnnotationType() throws Exception {
    GenerationTargetClassDto classDef =
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Dto")
            .nestedType(
                n ->
                    n.typeName("Marker")
                        .kind(ANNOTATION_TYPE)
                        .method(m -> m.methodName("value").returnType(String.class)))
            .build();

    assertGeneratedSource(
        """
        package com.example;
        class Dto {
          public @interface Marker {
            String value();
          }
        }
        """,
        classDef);
  }

  /** Element Javadoc and annotations are rendered on the annotation element. */
  @Test
  void annotationElementsPreserveJavadocAndAnnotations() throws Exception {
    GenerationTargetClassDto classDef =
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Dto")
            .nestedType(
                n ->
                    n.typeName("Marker")
                        .kind(ANNOTATION_TYPE)
                        .method(
                            m ->
                                m.methodName("value")
                                    .returnType(String.class)
                                    .javadoc(
                                        j ->
                                            j.description(
                                                "the marker value, see the owning annotation"))
                                    .annotation(
                                        AnnotationDtoBuilder.create()
                                            .annotationType(TypeName.of(Deprecated.class))
                                            .build())))
            .build();

    assertGeneratedSource(
        """
        package com.example;
        class Dto {
          public @interface Marker {
            /**
             * the marker value, see the owning annotation
             */
            @Deprecated
            String value();
          }
        }
        """,
        classDef);
    assertCompiles(generate(classDef));
  }

  /** A constructor declared without parameters is not silently rewritten to the canonical form. */
  @Test
  void rendersParameterlessRecordConstructorAsDeclared() throws Exception {
    GenerationTargetClassDto classDef =
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Dto")
            .nestedType(
                n ->
                    n.typeName("Point")
                        .kind(RECORD)
                        .classField(f -> f.fieldName("x").fieldType(TypeNamePrimitive.INT))
                        .classField(f -> f.fieldName("y").fieldType(TypeNamePrimitive.INT))
                        .constructor(
                            c ->
                                c.code(
                                    """
                                    int sum = x + y;
                                    """)))
            .build();

    assertGeneratedSource(
        """
        package com.example;
        class Dto {
          public record Point(int x, int y) {
            Point() {
              int sum = x + y;
            }
          }
        }
        """,
        classDef);
  }

  @Test
  void rendersNestedEnumConstantsWithConstructorArguments() throws Exception {
    GenerationTargetClassDto classDef = speedEnumDefinition();

    assertGeneratedSource(
        """
        package com.example;
        class Dto {
          public enum Speed {
            FAST(100), SLOW(10);

            private int velocity;

            Speed(int velocity) {
              this.velocity = velocity;
            }
          }
        }
        """,
        classDef);
  }

  @Test
  void rendersEnumConstantTypedArgumentsWithImports() throws Exception {
    GenerationTargetClassDto classDef =
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Dto")
            .nestedType(
                n ->
                    n.typeName("Mode")
                        .kind(ENUM)
                        .enumConstant(
                            "FAST",
                            new ValueExpression(
                                "RetentionPolicy.RUNTIME",
                                TypeName.of(java.lang.annotation.RetentionPolicy.class),
                                ValueExpression.Kind.ENUM_CONSTANT)))
            .build();

    assertGeneratedSource(
        """
        package com.example;
        import java.lang.annotation.RetentionPolicy;
        class Dto {
          public enum Mode {
            FAST(RetentionPolicy.RUNTIME)
          }
        }
        """,
        classDef);
  }

  /**
   * Generic records compile as generic types while their Javadoc and literal body are preserved.
   */
  @Test
  void genericNestedRecordPreservesLiteralAndJavadocText() throws Exception {
    GenerationTargetClassDto classDef =
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Dto")
            .classAccessModifier(AccessModifier.PUBLIC)
            .nestedType(
                n ->
                    n.typeName("Box")
                        .kind(RECORD)
                        .genericParameter(g -> g.name("T"))
                        .classField(f -> f.fieldName("value").fieldType(new TypeName(null, "T")))
                        .javadoc(j -> j.description("A record Box holds a value."))
                        .method(
                            m ->
                                m.methodName("label")
                                    .returnType(String.class)
                                    .code(
                                        """
                                        return "record Box";
                                        """)))
            .build();

    GenerationTargetValidator.validate(classDef);
    assertGeneratedSource(
        """
        package com.example;
        public class Dto {
          /**
           * A record Box holds a value.
           */
          public record Box<T>(T value) {
            public String label() {
              return "record Box";
            }
          }
        }
        """,
        classDef);
    assertCompiles(
        generate(classDef),
        """
        package consumer;
        public class Usage {
          public static String label() {
            return new com.example.Dto.Box<>("value").label();
          }
        }
        """);
  }

  /** Type-variable bounds of sibling records do not leak into one another. */
  @Test
  void genericRecordBoundsAreScopedToTheirDeclaration() throws Exception {
    GenerationTargetClassDto target =
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Dto")
            .classAccessModifier(AccessModifier.PUBLIC)
            .nestedType(
                n ->
                    n.typeName("Box")
                        .kind(RECORD)
                        .genericParameter(g -> g.name("T").upperBound(Number.class))
                        .classField(f -> f.fieldName("value").fieldType(new TypeName(null, "T"))))
            .nestedType(
                n ->
                    n.typeName("Boxed")
                        .kind(RECORD)
                        .genericParameter(g -> g.name("T").upperBound(CharSequence.class))
                        .classField(f -> f.fieldName("value").fieldType(new TypeName(null, "T"))))
            .build();

    GenerationTargetValidator.validate(target);
    assertGeneratedSource(
        """
        package com.example;
        public class Dto {
          public record Box<T extends Number>(T value) {
          }
          public record Boxed<T extends CharSequence>(T value) {
          }
        }
        """,
        target);
    assertCompiles(
        generate(target),
        """
        package consumer;
        public class Usage {
          com.example.Dto.Box<Integer> number = new com.example.Dto.Box<>(1);
          com.example.Dto.Boxed<String> text = new com.example.Dto.Boxed<>("value");
        }
        """);
  }

  /** A consumer can use every supported annotation element type in an annotation instance. */
  @Test
  void nestedAnnotationCanAnnotateAConsumer() throws Exception {
    GenerationTargetClassDto target =
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Dto")
            .classAccessModifier(AccessModifier.PUBLIC)
            .nestedType(
                n ->
                    n.typeName("Marker")
                        .kind(ANNOTATION_TYPE)
                        .annotation(
                            AnnotationDtoBuilder.create()
                                .annotationType(java.lang.annotation.Retention.class)
                                .addMemberEnum(
                                    "value", java.lang.annotation.RetentionPolicy.RUNTIME)
                                .build())
                        .javadoc(j -> j.description("A usable marker."))
                        .method(
                            m ->
                                m.methodName("value")
                                    .returnType(String.class)
                                    .annotation(Deprecated.class)
                                    .javadoc(j -> j.description("Marker text.")))
                        .method(m -> m.methodName("count").returnType(TypeNamePrimitive.INT))
                        .method(m -> m.methodName("type").returnType(Class.class))
                        .method(
                            m ->
                                m.methodName("policy")
                                    .returnType(java.lang.annotation.RetentionPolicy.class))
                        .method(
                            m ->
                                m.methodName("names")
                                    .returnType(new TypeNameArray(TypeName.of(String.class)))))
            .build();

    GenerationTargetValidator.validate(target);
    assertGeneratedSource(
        """
        package com.example;
        import java.lang.annotation.Retention;
        import java.lang.annotation.RetentionPolicy;
        public class Dto {
          /**
           * A usable marker.
           */
          @Retention(RetentionPolicy.RUNTIME)
          public @interface Marker {
            /**
             * Marker text.
             */
            @Deprecated
            String value();

            int count();

            Class type();

            RetentionPolicy policy();

            String[] names();
          }
        }
        """,
        target);
    assertCompiles(
        generate(target),
        """
        package consumer;
        @com.example.Dto.Marker(value = "kept", count = 2, type = String.class,
            policy = java.lang.annotation.RetentionPolicy.CLASS, names = {"one", "two"})
        public class Usage {}
        """);
  }

  @Test
  void annotationTargetBuilderPreservesMembersButTopLevelRenderingIsDeferred() throws Exception {
    GenerationTargetClassDto target =
        GenerationTargetAnnotationTypeDtoBuilder.create()
            .typeName("com.example", "Marker")
            .classJavadoc("Marker documentation.")
            .classAnnotation(Deprecated.class)
            .method(m -> m.methodName("value").returnType(String.class))
            .nestedType(
                n ->
                    n.typeName("Helper")
                        .kind(CLASS)
                        .method(
                            m ->
                                m.methodName("label")
                                    .returnType(String.class)
                                    .code(
                                        """
                                        return "helper";
                                        """)))
            .build();
    GenerationTargetValidator.validate(target);
    assertEquals("value", target.getMethods().get(0).getMethodName());
    assertEquals("Helper", target.getNestedTypes().get(0).getTypeName());
    assertEquals("label", target.getNestedTypes().get(0).getMethods().get(0).getMethodName());
    CodeGenerationException error =
        assertThrows(CodeGenerationException.class, () -> generate(target));
    assertEquals(
        """
        Roaster cannot generate top-level ANNOTATION_TYPE 'com.example.Marker': only CLASS is supported at the top level""",
        error.getMessage());
  }

  @Test
  void unsupportedNestedGenericKindsFailWithGenerationException() {
    GenerationTargetClassDto target =
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Dto")
            .nestedType(n -> n.typeName("Mode").kind(ENUM).genericParameter(g -> g.name("T")))
            .build();
    CodeGenerationException error =
        assertThrows(CodeGenerationException.class, () -> generate(target));
    assertEquals(
        """
        Type variables are not supported for nested ENUM 'Mode'""",
        error.getMessage());
  }

  @Test
  void generatedEnumCompiles() throws Exception {
    assertCompiles(generate(speedEnumDefinition()));
  }

  @Test
  void generatedRecordCompiles() throws Exception {
    GenerationTargetClassDto classDef =
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Dto")
            .nestedType(
                n ->
                    n.typeName("Point")
                        .kind(RECORD)
                        .classField(f -> f.fieldName("x").fieldType(TypeNamePrimitive.INT)))
            .build();

    assertCompiles(generate(classDef));
  }

  private static String generate(GenerationTargetClassDto classDef) throws Exception {
    TestingGenerationEnvironment env = TestingGenerationEnvironment.create();
    new RoasterCodeGenerator(env)
        .generateClass(classDef, new RoasterSourceFormatter(env.getLogger(), FormattingMode.NONE));
    return env.generatedSource();
  }

  /** Generates {@code classDef} and compares the complete emitted source with {@code expected}. */
  private static void assertGeneratedSource(String expected, GenerationTargetClassDto classDef)
      throws Exception {
    assertNormalizedEquals(
        expected,
        generate(classDef),
        "generated " + classDef.getTypeName().getClassName() + " must match the expected source");
  }

  /** Compiles generated source and optional consumers with the shared compile-testing support. */
  private static void assertCompiles(String source, String... consumers) {
    List<JavaFileObject> files = new ArrayList<>();
    files.add(JavaFileObjects.forSourceString("com.example.Dto", source));
    for (String consumer : consumers) {
      files.add(CodegenTestUtils.forSource(consumer));
    }
    Compilation compilation = CodegenTestUtils.createCompiler().compile(files);
    assertThat(compilation).succeeded();
  }

  private static GenerationTargetClassDto speedEnumDefinition() {
    return GenerationTargetClassDtoBuilder.create()
        .typeName("com.example", "Dto")
        .nestedType(
            n ->
                n.typeName("Speed")
                    .kind(ENUM)
                    .enumConstant("FAST", "100")
                    .enumConstant("SLOW", "10")
                    .classField(f -> f.fieldName("velocity").fieldType(TypeNamePrimitive.INT))
                    .constructor(
                        c ->
                            c.parameter(
                                    p ->
                                        p.parameterName("velocity")
                                            .parameterTypeName(TypeNamePrimitive.INT))
                                .code(
                                    """
                                    this.velocity = velocity;
                                    """)))
        .build();
  }
}

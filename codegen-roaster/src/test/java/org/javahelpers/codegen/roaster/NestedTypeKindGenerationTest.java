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

import static org.javahelpers.codegen.model.type.NestedTypeDto.NestedTypeKind.ANNOTATION_TYPE;
import static org.javahelpers.codegen.model.type.NestedTypeDto.NestedTypeKind.CLASS;
import static org.javahelpers.codegen.model.type.NestedTypeDto.NestedTypeKind.ENUM;
import static org.javahelpers.codegen.model.type.NestedTypeDto.NestedTypeKind.RECORD;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.javahelpers.codegen.CodeGenerationException;
import org.javahelpers.codegen.enums.AccessModifier;
import org.javahelpers.codegen.enums.FormattingMode;
import org.javahelpers.codegen.model.annotation.AnnotationDtoBuilder;
import org.javahelpers.codegen.model.core.GenerationTargetAnnotationTypeDtoBuilder;
import org.javahelpers.codegen.model.core.GenerationTargetClassDto;
import org.javahelpers.codegen.model.core.GenerationTargetClassDtoBuilder;
import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.codegen.model.type.TypeNameArray;
import org.javahelpers.codegen.model.type.TypeNamePrimitive;
import org.javahelpers.codegen.testing.TestingGenerationEnvironment;
import org.javahelpers.codegen.validation.GenerationTargetValidator;
import org.junit.jupiter.api.Test;

class NestedTypeKindGenerationTest {

  private static String generate(GenerationTargetClassDto classDef) throws Exception {
    TestingGenerationEnvironment env = TestingGenerationEnvironment.create();
    new RoasterCodeGenerator(env)
        .generateClass(classDef, new RoasterSourceFormatter(env.getLogger(), FormattingMode.NONE));
    return env.generatedSource();
  }

  @Test
  void rendersNestedEnumWithConstants() throws Exception {
    GenerationTargetClassDto classDef =
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Dto")
            .nestedType(
                n -> n.typeName("Mode").kind(ENUM).enumConstant("FAST").enumConstant("SLOW"))
            .build();

    String result = generate(classDef);
    assertTrue(
        result.contains(
            """
        enum Mode"""),
        () -> result);
    assertTrue(
        result.contains(
            """
        FAST"""),
        () -> result);
    assertTrue(
        result.contains(
            """
        SLOW"""),
        () -> result);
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
                        .classField(
                            f ->
                                f.fieldName("x")
                                    .fieldType(
                                        org.javahelpers.codegen.model.type.TypeNamePrimitive.INT))
                        .classField(
                            f ->
                                f.fieldName("y")
                                    .fieldType(
                                        org.javahelpers.codegen.model.type.TypeNamePrimitive.INT)))
            .build();

    String result = generate(classDef);
    assertTrue(
        result.contains(
            """
        record Point"""),
        () -> result);
    assertTrue(
        result.contains(
            """
        int x"""),
        () -> result);
    assertTrue(
        result.contains(
            """
        int y"""),
        () -> result);
  }

  @Test
  void rendersRecordConstructorAsCanonicalConstructor() throws Exception {
    GenerationTargetClassDto classDef =
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Dto")
            .nestedType(
                n ->
                    n.typeName("Point")
                        .kind(RECORD)
                        .classField(
                            f ->
                                f.fieldName("x")
                                    .fieldType(
                                        org.javahelpers.codegen.model.type.TypeNamePrimitive.INT))
                        .constructor(
                            c ->
                                c.visibility(org.javahelpers.codegen.enums.AccessModifier.PUBLIC)
                                    .parameter(
                                        p ->
                                            p.parameterName("x")
                                                .parameterTypeName(
                                                    org.javahelpers.codegen.model.type
                                                        .TypeNamePrimitive.INT))
                                    .methodCodeDto(
                                        code ->
                                            code.codeFormat(
                                                """
                                                if (x < 0) {
                                                throw new IllegalArgumentException();
                                                }
                                                this.x = x;"""))))
            .build();

    String result = generate(classDef);
    // constructors render exactly as declared - no parameter auto-completion, no synthetic
    // component assignments (the compact form cannot be rendered by Roaster, forge/roaster#275)
    assertTrue(
        result.contains(
            """
        Point(int x)"""),
        () -> result);
    assertTrue(
        result.contains(
            """
        throw new IllegalArgumentException()"""),
        () -> result);
    assertTrue(
        result.contains(
            """
        this.x = x;"""),
        () -> result);
    assertCompiles(result, "Dto");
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

    String result = generate(classDef);
    assertTrue(
        result.contains(
            """
        @interface Marker"""),
        () -> result);
  }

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
                                        org.javahelpers.codegen.model.annotation
                                            .AnnotationDtoBuilder.create()
                                            .annotationType(
                                                org.javahelpers.codegen.model.type.TypeName.of(
                                                    Deprecated.class))
                                            .build())))
            .build();

    // element metadata must survive rendering: javadoc is attached to the element and element
    // annotations are emitted instead of being silently dropped
    String result = generate(classDef);
    assertTrue(
        result.contains(
            """
        the marker value"""),
        () -> result);
    assertTrue(
        result.contains(
            """
        @Deprecated"""),
        () -> result);
    assertCompiles(result, "Dto");
  }

  @Test
  void autoCompletesRecordConstructorParametersFromComponents() throws Exception {
    GenerationTargetClassDto classDef =
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Dto")
            .nestedType(
                n ->
                    n.typeName("Point")
                        .kind(RECORD)
                        .classField(
                            f ->
                                f.fieldName("x")
                                    .fieldType(
                                        org.javahelpers.codegen.model.type.TypeNamePrimitive.INT))
                        .classField(
                            f ->
                                f.fieldName("y")
                                    .fieldType(
                                        org.javahelpers.codegen.model.type.TypeNamePrimitive.INT))
                        .constructor(
                            c ->
                                c.methodCodeDto(
                                    code ->
                                        code.codeFormat(
                                            """
                                int sum = x + y;
                                """))))
            .build();

    String result = generate(classDef);
    assertTrue(
        result.contains(
            """
        Point(int x, int y)"""),
        () -> result);
    assertTrue(
        result.contains(
            """
        int sum = x + y;"""),
        () -> result);
  }

  @Test
  void rendersNestedEnumConstantsWithConstructorArguments() throws Exception {
    GenerationTargetClassDto classDef =
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Dto")
            .nestedType(
                n ->
                    n.typeName("Speed")
                        .kind(ENUM)
                        .enumConstant("FAST", "100")
                        .enumConstant("SLOW", "10")
                        .classField(
                            f ->
                                f.fieldName("velocity")
                                    .fieldType(
                                        org.javahelpers.codegen.model.type.TypeNamePrimitive.INT))
                        .constructor(
                            c ->
                                c.parameter(
                                        p ->
                                            p.parameterName("velocity")
                                                .parameterTypeName(
                                                    org.javahelpers.codegen.model.type
                                                        .TypeNamePrimitive.INT))
                                    .methodCodeDto(
                                        code ->
                                            code.codeFormat(
                                                """
                                            this.velocity = velocity;
                                            """))))
            .build();

    String result = generate(classDef);
    assertTrue(
        result.contains(
            """
        FAST(100)"""),
        () -> result);
    assertTrue(
        result.contains(
            """
        SLOW(10)"""),
        () -> result);
    // constructor arguments bind to the rendered members: without field and constructor the
    // constants are uncompilable
    assertTrue(
        result.contains(
            """
        int velocity"""),
        () -> result);
    assertTrue(
        result.contains(
            """
        this.velocity = velocity;"""),
        () -> result);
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
                            new org.javahelpers.codegen.model.expression.ValueExpression(
                                "RetentionPolicy.RUNTIME",
                                org.javahelpers.codegen.model.type.TypeName.of(
                                    java.lang.annotation.RetentionPolicy.class),
                                org.javahelpers.codegen.model.expression.ValueExpression.Kind
                                    .ENUM_CONSTANT)))
            .build();

    String result = generate(classDef);
    assertTrue(
        result.contains(
            """
        FAST(RetentionPolicy.RUNTIME)"""),
        () -> result);
    assertTrue(
        result.contains(
            """
        import java.lang.annotation.RetentionPolicy;"""),
        () -> result);
  }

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
                                    .methodCodeDto(
                                        code ->
                                            code.codeFormat(
                                                """
                                    return "record Box";
                                    """))))
            .build();

    GenerationTargetValidator.validate(classDef);
    String result = generate(classDef);
    assertTrue(
        result.contains(
            """
        record Box<T>(T value)"""),
        () -> result);
    Path classes =
        assertCompiles(
            result,
            "Dto",
            """
        package consumer;
        public class Usage0 {
          public static String label() {
            return new com.example.Dto.Box<>("value").label();
          }
        }
        """);
    try (URLClassLoader loader = new URLClassLoader(new URL[] {classes.toUri().toURL()})) {
      assertEquals(
          "record Box", loader.loadClass("consumer.Usage0").getMethod("label").invoke(null));
    }
    assertTrue(
        result.contains(
            """
        A record Box holds a value."""),
        () -> result);
  }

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
    String result = generate(target);
    assertTrue(
        result.contains(
            """
        record Box<T extends Number>(T value)"""),
        () -> result);
    assertTrue(
        result.contains(
            """
        record Boxed<T extends CharSequence>(T value)"""),
        () -> result);
    assertCompiles(
        result,
        "Dto",
        """
        package consumer;
        public class Usage0 {
          com.example.Dto.Box<Integer> number = new com.example.Dto.Box<>(1);
          com.example.Dto.Boxed<String> text = new com.example.Dto.Boxed<>("value");
        }
        """);
  }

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
    Path classes =
        assertCompiles(
            generate(target),
            "Dto",
            """
        package consumer;
        @com.example.Dto.Marker(value = "kept", count = 2, type = String.class,
            policy = java.lang.annotation.RetentionPolicy.CLASS, names = {"one", "two"})
        public class Usage0 {}
        """);
    try (URLClassLoader loader = new URLClassLoader(new URL[] {classes.toUri().toURL()})) {
      var annotation = loader.loadClass("consumer.Usage0").getAnnotations()[0];
      assertEquals("kept", annotation.annotationType().getMethod("value").invoke(annotation));
      assertEquals(2, annotation.annotationType().getMethod("count").invoke(annotation));
      assertEquals(String.class, annotation.annotationType().getMethod("type").invoke(annotation));
      assertEquals(
          java.lang.annotation.RetentionPolicy.CLASS,
          annotation.annotationType().getMethod("policy").invoke(annotation));
      assertEquals(
          List.of("one", "two"),
          List.of((String[]) annotation.annotationType().getMethod("names").invoke(annotation)));
    }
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
                                    .methodCodeDto(
                                        code ->
                                            code.codeFormat(
                                                """
                    return "helper";
                    """))))
            .build();
    GenerationTargetValidator.validate(target);
    assertEquals("value", target.getMethods().get(0).getMethodName());
    assertEquals("Helper", target.getNestedTypes().get(0).getTypeName());
    assertEquals("label", target.getNestedTypes().get(0).getMethods().get(0).getMethodName());
    CodeGenerationException error =
        assertThrows(CodeGenerationException.class, () -> generate(target));
    assertEquals(
        """
        Top-level ANNOTATION_TYPE generation is not supported yet (deferred to stage 2 of type kinds); only CLASS is supported at the top level""",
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
    GenerationTargetClassDto classDef =
        GenerationTargetClassDtoBuilder.create()
            .typeName("com.example", "Dto")
            .nestedType(
                n ->
                    n.typeName("Speed")
                        .kind(ENUM)
                        .enumConstant("FAST", "100")
                        .enumConstant("SLOW", "10")
                        .classField(
                            f ->
                                f.fieldName("velocity")
                                    .fieldType(
                                        org.javahelpers.codegen.model.type.TypeNamePrimitive.INT))
                        .constructor(
                            c ->
                                c.parameter(
                                        p ->
                                            p.parameterName("velocity")
                                                .parameterTypeName(
                                                    org.javahelpers.codegen.model.type
                                                        .TypeNamePrimitive.INT))
                                    .methodCodeDto(
                                        code ->
                                            code.codeFormat(
                                                """
                                            this.velocity = velocity;
                                            """))))
            .build();

    assertCompiles(generate(classDef), "Dto");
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
                        .classField(
                            f ->
                                f.fieldName("x")
                                    .fieldType(
                                        org.javahelpers.codegen.model.type.TypeNamePrimitive.INT)))
            .build();

    assertCompiles(generate(classDef), "Dto");
  }

  private static Path assertCompiles(String source, String className, String... consumers)
      throws Exception {
    java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("compile-probe");
    java.nio.file.Path sourceFile = dir.resolve("%s.java".formatted(className));
    java.nio.file.Files.writeString(sourceFile, source);
    List<java.io.File> files = new ArrayList<>();
    files.add(sourceFile.toFile());
    for (int i = 0; i < consumers.length; i++) {
      Path consumer = dir.resolve("Usage%d.java".formatted(i));
      java.nio.file.Files.writeString(consumer, consumers[i]);
      files.add(consumer.toFile());
    }
    javax.tools.JavaCompiler compiler = javax.tools.ToolProvider.getSystemJavaCompiler();
    javax.tools.DiagnosticCollector<javax.tools.JavaFileObject> diagnostics =
        new javax.tools.DiagnosticCollector<>();
    boolean ok;
    try (javax.tools.StandardJavaFileManager fileManager =
        compiler.getStandardFileManager(diagnostics, null, null)) {
      ok =
          compiler
              .getTask(
                  null,
                  fileManager,
                  diagnostics,
                  List.of("--release", "17", "-proc:none", "-d", dir.toString()),
                  null,
                  fileManager.getJavaFileObjectsFromFiles(files))
              .call();
    }
    assertTrue(
        ok,
        () ->
            """
            %s
            --- source ---
            %s"""
                .formatted(
                    diagnostics.getDiagnostics().stream()
                        .map(Object::toString)
                        .collect(java.util.stream.Collectors.joining("\n")),
                    source));
    return dir;
  }
}

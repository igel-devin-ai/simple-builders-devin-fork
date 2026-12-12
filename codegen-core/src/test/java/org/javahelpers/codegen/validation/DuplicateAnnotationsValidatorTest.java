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
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.javahelpers.codegen.CodeGenerationException;
import org.javahelpers.codegen.model.annotation.AnnotationDto;
import org.javahelpers.codegen.model.annotation.AnnotationDtoBuilder;
import org.javahelpers.codegen.model.annotation.InterfaceName;
import org.javahelpers.codegen.model.core.GenerationTargetClassDtoBuilder;
import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.codegen.model.type.TypeNameArray;
import org.javahelpers.codegen.model.type.TypeNameGeneric;
import org.javahelpers.codegen.model.type.TypeNameNested;
import org.javahelpers.codegen.model.type.TypeNameWildcard;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

class DuplicateAnnotationsValidatorTest {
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

  @TestFactory
  Stream<DynamicTest> rejectsDuplicatesOnEachElement() {
    var duplicate = annotation(Single.class);
    record Fixture(String element, Consumer<GenerationTargetClassDtoBuilder> configure) {}
    return Stream.of(
            new Fixture(
                "class 'test.Host'", b -> b.classAnnotation(duplicate).classAnnotation(duplicate)),
            new Fixture(
                "method 'run'",
                b ->
                    b.method(m -> m.methodName("run").annotation(duplicate).annotation(duplicate))),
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
                    b.nestedType(n -> n.typeName("N").annotation(duplicate).annotation(duplicate))),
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
                              () -> GenerationTargetValidator.validate(builder.build()));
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
                          () -> GenerationTargetValidator.validate(target));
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
    assertDoesNotThrow(() -> GenerationTargetValidator.validate(target));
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
    assertDoesNotThrow(() -> GenerationTargetValidator.validate(target));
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
    assertThrows(CodeGenerationException.class, () -> GenerationTargetValidator.validate(target));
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
    assertDoesNotThrow(() -> GenerationTargetValidator.validate(target));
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
    assertDoesNotThrow(() -> GenerationTargetValidator.validate(target));
  }

  @Test
  void emptyAnnotationsAreAllowed() {
    assertDoesNotThrow(
        () ->
            GenerationTargetValidator.validate(
                GenerationTargetClassDtoBuilder.create().typeName("test", "Host").build()));
  }
}

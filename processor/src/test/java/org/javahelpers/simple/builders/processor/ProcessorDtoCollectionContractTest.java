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
package org.javahelpers.simple.builders.processor;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.javahelpers.codegen.model.annotation.AnnotationDtoBuilder;
import org.javahelpers.codegen.model.method.MethodParameterDtoBuilder;
import org.javahelpers.codegen.model.type.GenericParameterDtoBuilder;
import org.javahelpers.simple.builders.processor.model.core.BuilderFieldDtoBuilder;
import org.javahelpers.simple.builders.processor.model.method.BuilderMethodDtoBuilder;
import org.javahelpers.simple.builders.processor.model.type.BuilderNestedInterfaceDtoBuilder;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/**
 * Verifies the collection contract of processor DTOs: defensive copies on setters and getters and
 * null-rejection of collection-valued properties.
 */
class ProcessorDtoCollectionContractTest {

  @TestFactory
  Stream<DynamicTest> collectionsKeepDefaultsRejectNullAndCopy() {
    return Stream.of(
            BuilderFieldDtoBuilder.class,
            BuilderMethodDtoBuilder.class,
            BuilderNestedInterfaceDtoBuilder.class)
        .flatMap(
            type ->
                Arrays.stream(type.getDeclaredMethods())
                    .filter(
                        method ->
                            method.getParameterCount() == 1
                                && method.getParameterTypes()[0] == List.class)
                    .filter(
                        method ->
                            List.of("methods", "parameters", "annotations", "genericParameters")
                                .contains(method.getName()))
                    .map(
                        property ->
                            DynamicTest.dynamicTest(
                                type.getSimpleName() + "." + property.getName(),
                                () -> assertCollectionContract(type, property))));
  }

  private static void assertCollectionContract(Class<?> type, Method property) throws Exception {
    Object builder = type.getMethod("create").invoke(null);
    Method build = type.getMethod("build");
    Object emptyDto = build.invoke(builder);
    Method getter =
        emptyDto
            .getClass()
            .getMethod(
                "get"
                    + Character.toUpperCase(property.getName().charAt(0))
                    + property.getName().substring(1));
    assertEquals(List.of(), getter.invoke(emptyDto));
    String field =
        property.getName().equals("methods") && type == BuilderFieldDtoBuilder.class
            ? "fieldSetterMethodsList"
            : property.getName();
    assertTrue(Modifier.isFinal(emptyDto.getClass().getDeclaredField(field).getModifiers()));

    Object element =
        switch (property.getName()) {
          case "methods" -> BuilderMethodDtoBuilder.create().methodName("run").build();
          case "parameters" ->
              MethodParameterDtoBuilder.create()
                  .parameterName("value")
                  .parameterTypeName(String.class)
                  .build();
          case "annotations" ->
              AnnotationDtoBuilder.create().annotationType(Deprecated.class).build();
          case "genericParameters" -> GenericParameterDtoBuilder.create().name("T").build();
          default -> throw new AssertionError(property);
        };
    List<?> expected = List.of(element);
    List<?> input = new ArrayList<>(expected);
    property.invoke(builder, input);
    Object dto = build.invoke(builder);
    Object fromInstance = type.getConstructor(dto.getClass()).newInstance(dto);
    Object copy = build.invoke(fromInstance);
    Method with = dto.getClass().getMethod("with", Consumer.class);
    Object withCopy = with.invoke(dto, (Consumer<Object>) ignored -> {});
    Object copyBuilder = dto.getClass().getMethod("with").invoke(dto);
    Object withBuilderCopy = build.invoke(copyBuilder);
    input.clear();
    assertEquals(expected, getter.invoke(dto));
    assertEquals(expected, getter.invoke(copy));
    assertEquals(expected, getter.invoke(withCopy));
    assertNotSame(getter.invoke(dto), getter.invoke(copy));
    assertNotSame(getter.invoke(dto), getter.invoke(withCopy));
    assertEquals(expected, getter.invoke(withBuilderCopy));
    assertNotSame(getter.invoke(dto), getter.invoke(withBuilderCopy));

    property.invoke(builder, getter.invoke(dto));
    Object selfCopy = build.invoke(builder);
    assertEquals(expected, getter.invoke(selfCopy));
    assertNotSame(getter.invoke(dto), getter.invoke(selfCopy));
    property.invoke(builder, input);
    assertEquals(List.of(), getter.invoke(build.invoke(builder)));
    assertEquals(expected, getter.invoke(dto));

    InvocationTargetException explicitNull =
        assertThrows(InvocationTargetException.class, () -> buildWithNull(type, property, false));
    assertInstanceOf(NullPointerException.class, explicitNull.getCause());
    InvocationTargetException suppliedNull =
        assertThrows(InvocationTargetException.class, () -> buildWithNull(type, property, true));
    assertInstanceOf(NullPointerException.class, suppliedNull.getCause());

    String addMethod =
        switch (property.getName()) {
          case "methods" -> "addMethod";
          case "parameters" -> "addParameter";
          case "annotations" -> "addAnnotation";
          case "genericParameters" -> "addGenericParameter";
          default -> throw new AssertionError(property);
        };
    Method add = dto.getClass().getMethod(addMethod, element.getClass());
    for (Object independentCopy : List.of(copy, withCopy, withBuilderCopy)) {
      add.invoke(independentCopy, element);
      assertEquals(List.of(element, element), getter.invoke(independentCopy));
      assertEquals(expected, getter.invoke(dto));
    }
    add.invoke(dto, element);
    add.invoke(dto, element);
    assertEquals(List.of(element, element, element), getter.invoke(dto));
    for (Object independentCopy : List.of(copy, withCopy, withBuilderCopy)) {
      assertEquals(List.of(element, element), getter.invoke(independentCopy));
    }
  }

  private static void buildWithNull(Class<?> type, Method property, boolean supplied)
      throws Exception {
    Object builder = type.getMethod("create").invoke(null);
    if (supplied) {
      type.getMethod(property.getName(), Supplier.class)
          .invoke(builder, (Supplier<Object>) () -> null);
    } else {
      property.invoke(builder, new Object[] {null});
    }
    type.getMethod("build").invoke(builder);
  }
}

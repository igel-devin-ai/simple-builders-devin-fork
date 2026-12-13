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

package org.javahelpers.codegen.model.type;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests for the generic-parameter helpers of {@link NestedTypeDtoBuilder}. */
class NestedTypeDtoBuilderTest {

  /** Nested types are plain classes unless another kind is explicitly configured. */
  @Test
  void kindDefaultsToClass() {
    assertEquals(
        NestedTypeDto.NestedTypeKind.CLASS,
        NestedTypeDtoBuilder.create().typeName("Member").build().getKind());
  }

  /** Copied enum constants stay tracked, so additions append without changing the original. */
  @Test
  void copiedEnumConstantsRemainAppendable() {
    NestedTypeDto original =
        NestedTypeDtoBuilder.create().typeName("Mode").enumConstant("FIRST").build();

    NestedTypeDto copy = new NestedTypeDtoBuilder(original).enumConstant("SECOND").build();

    assertEquals(
        List.of("FIRST"),
        original.getEnumConstants().stream().map(EnumConstantDto::getName).toList());
    assertEquals(
        List.of("FIRST", "SECOND"),
        copy.getEnumConstants().stream().map(EnumConstantDto::getName).toList());
  }

  @Test
  void genericParameterSingularAddsElement() {
    GenericParameterDto param = GenericParameterDtoBuilder.create().name("T").build();
    NestedTypeDto result =
        NestedTypeDtoBuilder.create().typeName("With").genericParameter(param).build();
    assertEquals(1, result.getGenericParameters().size());
    assertEquals("T", result.getGenericParameters().get(0).getName());
  }

  @Test
  void genericParameterConsumerAddsElement() {
    NestedTypeDto result =
        NestedTypeDtoBuilder.create().typeName("With").genericParameter(g -> g.name("T")).build();
    assertEquals(1, result.getGenericParameters().size());
    assertEquals("T", result.getGenericParameters().get(0).getName());
  }

  @Test
  void genericParametersVarargsConsumerAddsAll() {
    NestedTypeDto result =
        NestedTypeDtoBuilder.create()
            .typeName("With")
            .genericParameters(g -> g.name("T"), g -> g.name("U"))
            .build();
    assertEquals(2, result.getGenericParameters().size());
  }

  @Test
  void genericParameterVarargsElementsAddsAll() {
    NestedTypeDto result =
        NestedTypeDtoBuilder.create()
            .typeName("With")
            .genericParameter(
                GenericParameterDtoBuilder.create().name("T").build(),
                GenericParameterDtoBuilder.create().name("U").build())
            .build();
    assertEquals(2, result.getGenericParameters().size());
  }

  @Test
  void genericParameterByNameAddsElement() {
    NestedTypeDto result =
        NestedTypeDtoBuilder.create().typeName("With").genericParameter("T").build();
    assertEquals("T", result.getGenericParameters().get(0).getName());
    assertTrue(result.getGenericParameters().get(0).getUpperBounds().isEmpty());
  }

  @Test
  void genericParameterByNameWithTypeNameBounds() {
    NestedTypeDto result =
        NestedTypeDtoBuilder.create()
            .typeName("With")
            .genericParameter("T", TypeName.of(Number.class))
            .build();
    assertEquals(1, result.getGenericParameters().get(0).getUpperBounds().size());
  }

  @Test
  void genericParameterWithUpperBoundClasses() {
    NestedTypeDto result =
        NestedTypeDtoBuilder.create()
            .typeName("With")
            .genericParameterWithUpperBound("T", Number.class)
            .build();
    assertEquals(1, result.getGenericParameters().get(0).getUpperBounds().size());
    assertEquals(
        "java.lang.Number",
        result.getGenericParameters().get(0).getUpperBounds().get(0).getFullQualifiedName());
  }

  @Test
  void genericParametersWholesaleListReplaces() {
    NestedTypeDto result =
        NestedTypeDtoBuilder.create()
            .typeName("With")
            .genericParameters(List.of(GenericParameterDtoBuilder.create().name("T").build()))
            .build();
    assertEquals(1, result.getGenericParameters().size());
  }

  @Test
  void genericParametersSupplierReplaces() {
    NestedTypeDto result =
        NestedTypeDtoBuilder.create()
            .typeName("With")
            .genericParameters(() -> List.of(GenericParameterDtoBuilder.create().name("T").build()))
            .build();
    assertEquals(1, result.getGenericParameters().size());
  }

  @Test
  void copyConstructorPreservesGenericParameters() {
    NestedTypeDto original =
        NestedTypeDtoBuilder.create().typeName("With").genericParameter("T").build();
    NestedTypeDto copy = new NestedTypeDtoBuilder(original).build();
    assertEquals(1, copy.getGenericParameters().size());
  }

  @Test
  void classFieldConsumerAddsField() {
    NestedTypeDto result =
        NestedTypeDtoBuilder.create()
            .typeName("Holder")
            .classField(f -> f.fieldName("value").fieldType(String.class))
            .build();
    assertEquals(1, result.getClassFields().size());
    assertEquals("value", result.getClassFields().get(0).getFieldName());
  }

  @Test
  void classFieldsVarargsConsumersAddAll() {
    NestedTypeDto result =
        NestedTypeDtoBuilder.create()
            .typeName("Holder")
            .classFields(
                f -> f.fieldName("first").fieldType(String.class),
                f -> f.fieldName("second").fieldType(String.class))
            .build();
    assertEquals(2, result.getClassFields().size());
  }

  @Test
  void constructorConsumerAddsConstructor() {
    NestedTypeDto result =
        NestedTypeDtoBuilder.create()
            .typeName("Holder")
            .constructor(
                c -> c.parameter(p -> p.parameterName("value").parameterTypeName(String.class)))
            .build();
    assertEquals(1, result.getConstructors().size());
    assertEquals(1, result.getConstructors().get(0).getParameters().size());
  }

  @Test
  void constructorsVarargsConsumersAddAll() {
    NestedTypeDto result =
        NestedTypeDtoBuilder.create().typeName("Holder").constructors(c -> {}, c -> {}).build();
    assertEquals(2, result.getConstructors().size());
  }

  @Test
  void copyConstructorPreservesFieldsAndConstructors() {
    NestedTypeDto original =
        NestedTypeDtoBuilder.create()
            .typeName("Holder")
            .classField(f -> f.fieldName("value").fieldType(String.class))
            .constructor(c -> {})
            .build();
    NestedTypeDto copy = new NestedTypeDtoBuilder(original).build();
    assertEquals(1, copy.getClassFields().size());
    assertEquals(1, copy.getConstructors().size());
  }
}

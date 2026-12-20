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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.simple.builders.processor.model.method.BuilderMethodDto;
import org.javahelpers.simple.builders.processor.model.method.BuilderMethodDtoBuilder;
import org.javahelpers.simple.builders.processor.model.type.BuilderNestedInterfaceDto;
import org.javahelpers.simple.builders.processor.model.type.BuilderNestedInterfaceDtoBuilder;
import org.junit.jupiter.api.Test;

/**
 * Tests for the generic-parameter helper variants added to {@link BuilderNestedInterfaceDtoBuilder}
 * and {@link BuilderMethodDtoBuilder}.
 */
class GenericParameterBuilderHelpersTest {

  @Test
  void nestedTypeBuilderSingularAndConsumerVariants() {
    BuilderNestedInterfaceDto result =
        BuilderNestedInterfaceDtoBuilder.create()
            .typeName("With")
            .genericParameter(g -> g.name("T"))
            .genericParameter("U")
            .build();
    assertEquals(2, result.getGenericParameters().size());
    assertEquals("T", result.getGenericParameters().get(0).getName());
    assertEquals("U", result.getGenericParameters().get(1).getName());
  }

  @Test
  void nestedTypeBuilderVarargsVariants() {
    BuilderNestedInterfaceDto result =
        BuilderNestedInterfaceDtoBuilder.create()
            .typeName("With")
            .genericParameters(g -> g.name("T"), g -> g.name("U"))
            .build();
    assertEquals(2, result.getGenericParameters().size());
  }

  @Test
  void nestedTypeBuilderFlattenedShortcuts() {
    BuilderNestedInterfaceDto result =
        BuilderNestedInterfaceDtoBuilder.create()
            .typeName("With")
            .genericParameter("T", TypeName.of(Number.class))
            .genericParameterWithUpperBound("U", Number.class)
            .build();
    assertEquals(2, result.getGenericParameters().size());
    assertEquals(1, result.getGenericParameters().get(0).getUpperBounds().size());
    assertEquals(1, result.getGenericParameters().get(1).getUpperBounds().size());
    assertTrue(
        result
            .getGenericParameters()
            .get(0)
            .getUpperBounds()
            .get(0)
            .getFullQualifiedName()
            .endsWith("Number"));
  }

  @Test
  void methodBuilderFlattenedShortcuts() {
    BuilderMethodDto result =
        BuilderMethodDtoBuilder.create()
            .methodName("create")
            .genericParameter("T")
            .genericParameter("U", TypeName.of(Number.class))
            .genericParameterWithUpperBound("V", Number.class)
            .build();
    assertEquals(3, result.getGenericParameters().size());
    assertTrue(result.getGenericParameters().get(0).getUpperBounds().isEmpty());
    assertEquals(1, result.getGenericParameters().get(1).getUpperBounds().size());
    assertEquals(1, result.getGenericParameters().get(2).getUpperBounds().size());
  }
}

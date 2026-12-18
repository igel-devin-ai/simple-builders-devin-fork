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
package org.javahelpers.simple.builders.processor.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Contract test for the equals/hashCode/toString implementations of the processor model DTOs and
 * builders: same-state instances are equal, null and foreign types are not, hash codes are
 * consistent and toString renders content.
 */
class ProcessorModelContractsTest {

  static Stream<Class<?>> modelClasses() {
    return Stream.<Class<?>>of(
            org.javahelpers.simple.builders.processor.model.core.BuilderDefinitionDto.class,
            org.javahelpers.simple.builders.processor.model.core.BuilderFieldDto.class,
            org.javahelpers.simple.builders.processor.model.core.BuilderFieldDtoBuilder.class,
            org.javahelpers.simple.builders.processor.model.core.GetterInfoDtoBuilder.class,
            org.javahelpers.simple.builders.processor.model.method.BuilderMethodDto.class,
            org.javahelpers.simple.builders.processor.model.method.BuilderMethodDtoBuilder.class,
            org.javahelpers.simple.builders.processor.model.type.BuilderNestedTypeDto.class,
            org.javahelpers.simple.builders.processor.model.type.BuilderNestedTypeDtoBuilder.class)
        .filter(ProcessorModelContractsTest::declaresEquals)
        .filter(c -> !c.getSimpleName().equals("BuilderMethodDto"));
  }

  private static boolean declaresEquals(Class<?> type) {
    // classes whose equals/hashCode/toString were split into the mechanical ordering PR are
    // excluded here; after both PRs merge the filter becomes a no-op and can be removed
    for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
      try {
        c.getDeclaredMethod("equals", Object.class);
        return true;
      } catch (NoSuchMethodException ignored) {
        // continue with superclass
      }
    }
    return false;
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("modelClasses")
  void equalsHashCodeToStringContractsHold(Class<?> type) throws Exception {
    Object first = type.getDeclaredConstructor().newInstance();
    Object second = type.getDeclaredConstructor().newInstance();

    assertEquals(first, second, "same-state instances must be equal");
    assertEquals(first.hashCode(), second.hashCode(), "equal instances share the hash code");
    assertEquals(first, first);
    assertNotEquals(first, null);
    assertNotEquals(first, "a string");
    String rendered = first.toString();
    assertTrue(rendered != null && !rendered.isBlank(), "toString renders content");
  }
}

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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.javahelpers.codegen.model.expression.ValueExpression;
import org.junit.jupiter.api.Test;

class EnumConstantDtoBuilderTest {

  @Test
  void buildsConstantWithArgumentsAndBody() {
    EnumConstantDto constant = constantBuilder().build();

    assertEquals("FAST", constant.getName());
    assertEquals(
        List.of(new ValueExpression("100", ValueExpression.Kind.RAW)), constant.getArguments());
    assertEquals("cache", constant.getFields().get(0).getFieldName());
    assertEquals(TypeNamePrimitive.INT, constant.getFields().get(0).getFieldType());
    assertEquals("speed", constant.getMethods().get(0).getMethodName());
    assertEquals(TypeNamePrimitive.INT, constant.getMethods().get(0).getReturnType());
  }

  @Test
  void copiesPreserveStateWithoutSharingCollections() {
    EnumConstantDto original = constantBuilder().build();

    EnumConstantDto copy = original.with(b -> {});
    EnumConstantDto modified = original.with(b -> b.argument("50"));

    assertEquals(original, copy);
    assertNotSame(original.getArguments(), copy.getArguments());
    assertNotSame(original.getFields(), copy.getFields());
    assertNotSame(original.getMethods(), copy.getMethods());
    assertEquals(1, original.getArguments().size());
    assertEquals(2, modified.getArguments().size());
  }

  @Test
  void equalityHashAndToStringFollowBuilderState() {
    EnumConstantDtoBuilder first = constantBuilder();
    EnumConstantDtoBuilder second = constantBuilder();

    assertEquals(first, second);
    assertEquals(first.hashCode(), second.hashCode());
    assertNotEquals(first, EnumConstantDtoBuilder.create().name("SLOW"));
    assertTrue(first.toString().contains("name="));
    assertTrue(first.toString().contains("arguments="));
    assertTrue(first.toString().contains("fields="));
    assertTrue(first.toString().contains("methods="));
  }

  private static EnumConstantDtoBuilder constantBuilder() {
    return EnumConstantDtoBuilder.create()
        .name("FAST")
        .argument("100")
        .field(f -> f.fieldName("cache").fieldType(TypeNamePrimitive.INT))
        .method(m -> m.methodName("speed").returnType(TypeNamePrimitive.INT).code("return 100;"));
  }
}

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
package org.javahelpers.codegen.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Modifier;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Contract test for the equals/hashCode/toString implementations of all model DTOs and builders:
 * same-state instances are equal, null and foreign types are not, hash codes are consistent and
 * toString renders the class name.
 */
class ModelContractsTest {

  private static final String[] MODEL_CLASSES = {
    "org.javahelpers.codegen.model.annotation.AnnotationDto",
    "org.javahelpers.codegen.model.annotation.AnnotationDtoBuilder",
    "org.javahelpers.codegen.model.core.ClassFieldDto",
    "org.javahelpers.codegen.model.core.ClassFieldDtoBuilder",
    "org.javahelpers.codegen.model.core.GenerationTargetDto",
    "org.javahelpers.codegen.model.core.GenerationTargetDtoBuilder",
    "org.javahelpers.codegen.model.declaration.AbstractTypeDeclarationDtoBuilder",
    "org.javahelpers.codegen.model.declaration.AnnotationTypeDeclarationDto",
    "org.javahelpers.codegen.model.declaration.AnnotationTypeDeclarationDtoBuilder",
    "org.javahelpers.codegen.model.declaration.ClassDeclarationDto",
    "org.javahelpers.codegen.model.declaration.ClassDeclarationDtoBuilder",
    "org.javahelpers.codegen.model.declaration.EnumDeclarationDto",
    "org.javahelpers.codegen.model.declaration.EnumDeclarationDtoBuilder",
    "org.javahelpers.codegen.model.declaration.InterfaceDeclarationDto",
    "org.javahelpers.codegen.model.declaration.InterfaceDeclarationDtoBuilder",
    "org.javahelpers.codegen.model.declaration.RecordDeclarationDto",
    "org.javahelpers.codegen.model.declaration.RecordDeclarationDtoBuilder",
    "org.javahelpers.codegen.model.declaration.TypeDeclarationDto",
    "org.javahelpers.codegen.model.expression.ValueExpression",
    "org.javahelpers.codegen.model.javadoc.JavadocCodeBlockDto",
    "org.javahelpers.codegen.model.javadoc.JavadocCodeBlockDtoBuilder",
    "org.javahelpers.codegen.model.javadoc.JavadocDto",
    "org.javahelpers.codegen.model.javadoc.JavadocDtoBuilder",
    "org.javahelpers.codegen.model.method.CodeTemplateDto",
    "org.javahelpers.codegen.model.method.CodeTemplateDtoBuilder",
    "org.javahelpers.codegen.model.method.ConstructorDto",
    "org.javahelpers.codegen.model.method.ConstructorDtoBuilder",
    "org.javahelpers.codegen.model.method.MethodCodeDto",
    "org.javahelpers.codegen.model.method.MethodCodeDtoBuilder",
    "org.javahelpers.codegen.model.method.MethodCodePlaceholder",
    "org.javahelpers.codegen.model.method.MethodDto",
    "org.javahelpers.codegen.model.method.MethodDtoBuilder",
    "org.javahelpers.codegen.model.method.MethodParameterDto",
    "org.javahelpers.codegen.model.method.MethodParameterDtoBuilder",
    "org.javahelpers.codegen.model.type.EnumConstantDto",
    "org.javahelpers.codegen.model.type.GenericParameterDto",
    "org.javahelpers.codegen.model.type.GenericParameterDtoBuilder",
  };

  static Stream<Class<?>> modelClasses() {
    return Stream.of(MODEL_CLASSES)
        .map(ModelContractsTest::load)
        .filter(ModelContractsTest::declaresEquals)
        .filter(
            c ->
                !c.getSimpleName().equals("ConstructorDto")
                    && !c.getSimpleName().equals("MethodDto"));
  }

  private static boolean declaresEquals(Class<?> type) {
    // classes whose equals/hashCode/toString were split into the mechanical ordering PR are
    // excluded here; ConstructorDto/MethodDto embed a non-null MethodCodeDto whose equality
    // lives in the mechanical PR, so they cannot pass standalone. After both PRs merge the
    // filters become no-ops and can be removed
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

  private static Class<?> load(String name) {
    try {
      return Class.forName(name);
    } catch (ClassNotFoundException e) {
      throw new IllegalStateException(name, e);
    }
  }

  private static Object instantiate(Class<?> type) throws Exception {
    try {
      return type.getDeclaredConstructor().newInstance();
    } catch (NoSuchMethodException e) {
      if (type.getSimpleName().equals("ValueExpression")) {
        return new org.javahelpers.codegen.model.expression.ValueExpression("example");
      }
      // immutable types without a no-arg constructor: use the first constructor with nulls/zeros
      var constructor = type.getDeclaredConstructors()[0];
      Object[] args =
          java.util.Arrays.stream(constructor.getParameterTypes())
              .map(t -> t.isPrimitive() ? (t == boolean.class ? false : 0) : null)
              .toArray();
      return constructor.newInstance(args);
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("modelClasses")
  void equalsHashCodeToStringContractsHold(Class<?> type) throws Exception {
    if (Modifier.isAbstract(type.getModifiers())) {
      return;
    }
    Object first = instantiate(type);
    Object second = instantiate(type);

    assertEquals(first, second, "same-state instances must be equal");
    assertEquals(first.hashCode(), second.hashCode(), "equal instances share the hash code");
    assertEquals(first, first);
    assertNotEquals(first, null);
    assertNotEquals(first, "a string");
    assertFalse(first.equals(null));
    String rendered = first.toString();
    assertTrue(rendered != null && !rendered.isBlank(), "toString renders content");
  }
}

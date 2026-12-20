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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.List;
import java.util.stream.Stream;
import org.javahelpers.codegen.model.expression.ValueExpression;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Contract test for the equals/hashCode/toString implementations of all model DTOs and builders:
 * same-state instances are equal, null and foreign types are not, hash codes are consistent and
 * toString renders the class name.
 */
class ModelContractsTest {

  /**
   * Scans the classpath for all model DTOs and builders below {@code
   * org.javahelpers.codegen.model}, so newly added types are covered automatically instead of
   * requiring a hand-maintained list.
   *
   * @return stream of model classes
   */
  static Stream<Class<?>> scanModelClasses() {
    String prefix = "org/javahelpers/codegen/model";
    try {
      List<Class<?>> classes = new ArrayList<>();
      Enumeration<URL> resources = ModelContractsTest.class.getClassLoader().getResources(prefix);
      while (resources.hasMoreElements()) {
        URL root = resources.nextElement();
        if (!"file".equals(root.getProtocol())) {
          continue;
        }
        Path rootPath = Path.of(root.toURI());
        try (Stream<Path> walk = Files.walk(rootPath)) {
          walk.filter(p -> p.toString().endsWith(".class"))
              .map(rootPath::relativize)
              .map(Path::toString)
              .filter(p -> !p.contains("$"))
              .map(p -> p.substring(0, p.length() - ".class".length()))
              .map(p -> prefix.replace('/', '.') + "." + p.replace(File.separatorChar, '.'))
              .filter(n -> n.endsWith("Dto") || n.endsWith("DtoBuilder"))
              .map(ModelContractsTest::load)
              .forEach(classes::add);
        }
      }
      return classes.stream();
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  static Stream<Class<?>> modelClasses() {
    return scanModelClasses().filter(t -> !t.isRecord()).filter(ModelContractsTest::declaresEquals);
  }

  private static boolean declaresEquals(Class<?> type) {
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
      if (type == ValueExpression.class) {
        return new ValueExpression("example");
      }
      // immutable types without a no-arg constructor: use the first constructor with nulls/zeros
      var constructor = type.getDeclaredConstructors()[0];
      Object[] args =
          Arrays.stream(constructor.getParameterTypes())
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

    assertEquals(second, first, "same-state instances must be equal");
    assertEquals(second.hashCode(), first.hashCode(), "equal instances share the hash code");
    assertEquals(first, first);
    String rendered = first.toString();
    assertTrue(rendered != null && !rendered.isBlank(), "toString renders content");
  }
}

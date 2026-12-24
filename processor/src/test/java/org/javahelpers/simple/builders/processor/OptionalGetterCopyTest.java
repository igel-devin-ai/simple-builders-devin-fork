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

import static com.google.testing.compile.CompilationSubject.assertThat;
import static org.javahelpers.simple.builders.processor.testing.ProcessorTestUtils.loadGeneratedSource;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.testing.compile.Compilation;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.javahelpers.codegen.testing.ProcessorAsserts;
import org.javahelpers.simple.builders.processor.testing.ProcessorTestUtils;
import org.junit.jupiter.api.Test;

/** Copy construction of properties whose getters return {@code Optional} of the property type. */
class OptionalGetterCopyTest {

  /** Optional getters are unwrapped into initial values, with empty meaning unset. */
  @Test
  void optionalGetterIsCopied() {
    Compilation compilation =
        ProcessorTestUtils.compile(
            ProcessorTestUtils.simpleBuilderClass(
                "test",
                "OptionalGetterDto",
                """
                    private String value;
                    public java.util.Optional<String> getValue() { return java.util.Optional.ofNullable(value); }
                    public void setValue(String value) { this.value = value; }
                """));

    assertThat(compilation).succeededWithoutWarnings();
    ProcessorAsserts.assertContaining(
        loadGeneratedSource(compilation, "OptionalGetterDtoBuilder"),
        """
        this.value = initialValueOf(instance.getValue());""");
  }

  /** Runtime copy fidelity: an Optional-carrying getter preserves the value through the copy. */
  @Test
  void optionalGetterCopyPreservesValueAtRuntime() throws Exception {
    ClassLoader loader =
        ProcessorTestUtils.compileToClassLoader(
            ProcessorTestUtils.forSource(
                """
                package test;
                import org.javahelpers.simple.builders.core.annotations.SimpleBuilder;
                @SimpleBuilder
                public class OptionalCopyDto implements OptionalCopyDtoBuilder.With {
                    private String value;
                    public java.util.Optional<String> getValue() { return java.util.Optional.ofNullable(value); }
                    public void setValue(String value) { this.value = value; }
                }
                """));

    Class<?> dtoClass = loader.loadClass("test.OptionalCopyDto");
    Object dto = dtoClass.getConstructor().newInstance();
    dtoClass.getMethod("setValue", String.class).invoke(dto, "kept");
    Class<?> builderClass = loader.loadClass("test.OptionalCopyDtoBuilder");
    Object builder = builderClass.getConstructor(dtoClass).newInstance(dto);
    Object copy = builderClass.getMethod("build").invoke(builder);

    assertEquals(
        java.util.Optional.of("kept"),
        dtoClass.getMethod("getValue").invoke(copy),
        () -> "copied instance lost the Optional-carried value");
    assertWithCopies(dto, "getValue", Optional.of("kept"));
  }

  /** Runtime copy fidelity: inherited generic Optional getters copy the substituted value. */
  @Test
  void inheritedGenericOptionalGetterCopyPreservesValueAtRuntime() throws Exception {
    ClassLoader loader =
        ProcessorTestUtils.compileToClassLoader(
            ProcessorTestUtils.forSource(
                """
                package test;
                public class Base<T> {
                  protected T value;
                  public java.util.Optional<T> getValue() { return java.util.Optional.ofNullable(value); }
                }
                """),
            ProcessorTestUtils.forSource(
                """
                package test;
                import org.javahelpers.simple.builders.core.annotations.SimpleBuilder;
                @SimpleBuilder
                public class ChildDto extends Base<String> implements ChildDtoBuilder.With {
                  public void setValue(String value) { this.value = value; }
                }
                """));

    Class<?> dtoClass = loader.loadClass("test.ChildDto");
    Object dto = dtoClass.getConstructor().newInstance();
    dtoClass.getMethod("setValue", String.class).invoke(dto, "kept");
    Class<?> builderClass = loader.loadClass("test.ChildDtoBuilder");
    Object builder = builderClass.getConstructor(dtoClass).newInstance(dto);
    Object copy = builderClass.getMethod("build").invoke(builder);

    assertEquals(
        java.util.Optional.of("kept"),
        dtoClass.getMethod("getValue").invoke(copy),
        () -> "inherited generic Optional getter lost the value during copy");
    assertWithCopies(dto, "getValue", Optional.of("kept"));
  }

  /** Runtime copy fidelity: an empty Optional getter result keeps the builder default. */
  @Test
  void emptyOptionalGetterKeepsBuilderDefault() throws Exception {
    ClassLoader loader =
        ProcessorTestUtils.compileToClassLoader(
            ProcessorTestUtils.forSource(
                """
                package test;
                import org.javahelpers.simple.builders.core.annotations.Default;
                import org.javahelpers.simple.builders.core.annotations.SimpleBuilder;
                @SimpleBuilder
                public class EmptyOptionalDto implements EmptyOptionalDtoBuilder.With {
                    @Default("fallback") private String value;
                    public java.util.Optional<String> getValue() { return java.util.Optional.ofNullable(value); }
                    public void setValue(String value) { this.value = value; }
                }
                """));

    Class<?> dtoClass = loader.loadClass("test.EmptyOptionalDto");
    Object dto = dtoClass.getConstructor().newInstance();
    Class<?> builderClass = loader.loadClass("test.EmptyOptionalDtoBuilder");
    Object builder = builderClass.getConstructor(dtoClass).newInstance(dto);
    Object copy = builderClass.getMethod("build").invoke(builder);

    assertEquals(
        java.util.Optional.of("fallback"),
        dtoClass.getMethod("getValue").invoke(copy),
        () -> "empty Optional getter must keep the builder default");
  }

  /** Properties whose type itself is Optional keep the existing direct copy. */
  @Test
  void optionalPropertyIsCopiedDirectly() {
    Compilation compilation =
        ProcessorTestUtils.compile(
            ProcessorTestUtils.simpleBuilderClass(
                "test",
                "OptionalPropertyDto",
                """
                    private java.util.Optional<String> value = java.util.Optional.empty();
                    public java.util.Optional<String> getValue() { return value; }
                    public void setValue(java.util.Optional<String> value) { this.value = value; }
                """));

    assertThat(compilation).succeededWithoutWarnings();
    String generated = loadGeneratedSource(compilation, "OptionalPropertyDtoBuilder");
    ProcessorAsserts.assertContaining(
        generated,
        """
        this.value = initialValue(instance.getValue());""");
    ProcessorAsserts.assertNotContaining(
        generated,
        """
        initialValueOf(instance.getValue())""");
  }

  private static void assertWithCopies(Object original, String getter, Object expected)
      throws Exception {
    Class<?> type = original.getClass();
    Object copy =
        type.getMethod("with", Consumer.class).invoke(original, (Consumer<Object>) ignored -> {});
    Object builder = type.getMethod("with").invoke(original);
    Object built = builder.getClass().getMethod("build").invoke(builder);
    for (Object result : List.of(copy, built)) {
      assertEquals(expected, type.getMethod(getter).invoke(result));
    }
  }
}

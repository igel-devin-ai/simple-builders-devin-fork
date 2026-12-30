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
import static org.javahelpers.simple.builders.processor.testing.ProcessorTestUtils.compile;
import static org.javahelpers.simple.builders.processor.testing.ProcessorTestUtils.loadGeneratedSource;

import com.google.testing.compile.Compilation;
import org.javahelpers.codegen.testing.ProcessorAsserts;
import org.javahelpers.simple.builders.processor.testing.ProcessorTestUtils;
import org.junit.jupiter.api.Test;

/** Inherited generic members must be resolved with the receiver's type arguments (#505). */
class InheritedGenericSetterTest {

  /**
   * Regression for issue #505: an inherited generic setter must be scanned with the receiver's
   * substituted type — before the fix the type variable leaked into the builder, which did not
   * compile at all.
   */
  @Test
  void inheritedGenericSetterCompilesWithSubstitutedType() {
    Compilation compilation =
        compile(
            ProcessorTestUtils.forSource(
                """
                package test;
                public class SetterBase<T> {
                  protected T value;
                  public void setValue(T value) { this.value = value; }
                  public T getValue() { return value; }
                }
                """),
            ProcessorTestUtils.forSource(
                """
                package test;
                import org.javahelpers.simple.builders.core.annotations.SimpleBuilder;
                @SimpleBuilder
                public class SetterChildDto extends SetterBase<String> {
                }
                """));

    assertThat(compilation).succeededWithoutWarnings();
    String generated = loadGeneratedSource(compilation, "SetterChildDtoBuilder");
    // the builder method must take the substituted String, not the type variable T
    ProcessorAsserts.assertContaining(
        generated,
        """
        public SetterChildDtoBuilder value(String value) {
          this.value = changedValue(value);
          return this;
        }""",
        """
        public SetterChildDtoBuilder(SetterChildDto instance) {
          this.value = initialValue(instance.getValue());
        }""");
  }

  /**
   * An inherited generic Optional getter copies through initialValueOf with the substituted type.
   */
  @Test
  void inheritedGenericOptionalGetterIsCopiedWithSubstitution() {
    Compilation compilation =
        compile(
            ProcessorTestUtils.forSource(
                """
                package test;
                public class Base<T> {
                  protected T value;
                  public java.util.Optional<T> getValue() { return java.util.Optional.ofNullable(value); }
                  public void setValue(T value) { this.value = value; }
                }
                """),
            ProcessorTestUtils.forSource(
                """
                package test;
                import org.javahelpers.simple.builders.core.annotations.SimpleBuilder;
                @SimpleBuilder
                public class ChildDto extends Base<String> {
                }
                """));

    assertThat(compilation).succeededWithoutWarnings();
    ProcessorAsserts.assertContaining(
        loadGeneratedSource(compilation, "ChildDtoBuilder"),
        "this.value = initialValueOf(instance.getValue());");
  }
}

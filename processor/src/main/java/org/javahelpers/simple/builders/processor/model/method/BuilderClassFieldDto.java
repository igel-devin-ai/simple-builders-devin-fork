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
package org.javahelpers.simple.builders.processor.model.method;

import org.javahelpers.codegen.model.core.ClassFieldDto;

/**
 * A field of the generated builder in the builder domain (issue #580): the core shell - name, type,
 * visibility, javadoc - plus the literal initializer authored as builder-domain {@link
 * CodeBlockDto}. The conversion of the initializer into the core template happens only where the
 * compilation unit is created, in {@code BuilderToGenerationTypeMapper}, so definition extraction
 * never touches core templates.
 */
public class BuilderClassFieldDto {

  private final ClassFieldDto classField;
  private final CodeBlockDto initializer;

  /**
   * Creates a builder-domain class field without an initializer.
   *
   * @param classField the core field shell
   */
  public BuilderClassFieldDto(ClassFieldDto classField) {
    this(classField, null);
  }

  /**
   * Creates a builder-domain class field with an initializer authored in the builder domain.
   *
   * @param classField the core field shell
   * @param initializer the initializer authored in the builder domain, or {@code null}
   */
  public BuilderClassFieldDto(ClassFieldDto classField, CodeBlockDto initializer) {
    this.classField = classField;
    this.initializer = initializer;
  }

  /**
   * The core field shell, without the initializer template.
   *
   * @return the field shell
   */
  public ClassFieldDto getClassField() {
    return classField;
  }

  /**
   * The initializer authored in the builder domain.
   *
   * @return the initializer, or {@code null} when the field has none
   */
  public CodeBlockDto getInitializer() {
    return initializer;
  }
}

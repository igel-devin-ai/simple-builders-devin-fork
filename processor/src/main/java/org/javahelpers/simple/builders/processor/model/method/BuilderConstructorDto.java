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

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.javahelpers.codegen.model.method.ConstructorDto;

/**
 * A constructor of the generated builder in the builder domain (issue #580): the core shell -
 * visibility, parameters, javadoc, annotations - plus the body authored as builder-domain {@link
 * CodeBlockDto}. The conversion of the body into core method code happens only where the
 * compilation unit is created, in {@code BuilderToGenerationTypeMapper}, so enhancers never touch
 * core method code.
 */
public class BuilderConstructorDto {

  private final ConstructorDto constructor;
  private final CodeBlockDto codeBlock;

  /**
   * Creates a builder-domain constructor without a body.
   *
   * @param constructor the core constructor shell, carrying visibility, parameters and javadoc
   */
  public BuilderConstructorDto(ConstructorDto constructor) {
    this(constructor, null);
  }

  /**
   * Creates a builder-domain constructor with a body.
   *
   * @param constructor the core constructor shell, carrying visibility, parameters and javadoc
   * @param codeBlock the body authored in the builder domain, or {@code null} for a bodyless
   *     constructor
   */
  public BuilderConstructorDto(ConstructorDto constructor, CodeBlockDto codeBlock) {
    this.constructor = constructor;
    this.codeBlock = codeBlock;
  }

  /**
   * The core constructor shell, without method code.
   *
   * @return the constructor shell
   */
  public ConstructorDto getConstructor() {
    return constructor;
  }

  /**
   * The body authored in the builder domain.
   *
   * @return the body, or {@code null} when the constructor has none
   */
  public CodeBlockDto getCodeBlock() {
    return codeBlock;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    BuilderConstructorDto that = (BuilderConstructorDto) o;
    return new EqualsBuilder()
        .append(constructor, that.constructor)
        .append(codeBlock, that.codeBlock)
        .isEquals();
  }

  @Override
  public int hashCode() {
    return new HashCodeBuilder(17, 37).append(constructor).append(codeBlock).toHashCode();
  }

  @Override
  public String toString() {
    return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
        .append("constructor", constructor)
        .append("codeBlock", codeBlock)
        .toString();
  }
}

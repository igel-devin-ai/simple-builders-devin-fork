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

package org.javahelpers.codegen.model.annotation;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.javahelpers.codegen.model.type.TypeName;

/**
 * One annotation member value: the Java source expression plus the type it references for import
 * handling, if any. For example the member {@code type = String.class} has the source expression
 * {@code String.class} and references {@code java.lang.String}; a plain string member like {@code
 * text = "abc"} references no type.
 */
public class AnnotationMember {

  /** The member value as Java source expression (e.g. {@code "\"abc\""}, {@code String.class}). */
  private final String value;

  /** Type referenced by this member for import handling, or {@code null} if none. */
  private final TypeName referencedType;

  /**
   * Creates a member without a referenced type.
   *
   * @param value member value as Java source expression
   */
  public AnnotationMember(String value) {
    this(value, null);
  }

  /**
   * Creates a member.
   *
   * @param value member value as Java source expression
   * @param referencedType type referenced by this member for import handling, or {@code null}
   */
  public AnnotationMember(String value, TypeName referencedType) {
    if (value == null) {
      throw new IllegalArgumentException("value cannot be null");
    }
    this.value = value;
    this.referencedType = referencedType;
  }

  public String getValue() {
    return value;
  }

  public TypeName getReferencedType() {
    return referencedType;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    AnnotationMember that = (AnnotationMember) o;
    return new EqualsBuilder()
        .append(value, that.value)
        .append(referencedType, that.referencedType)
        .isEquals();
  }

  @Override
  public int hashCode() {
    return new HashCodeBuilder(17, 37).append(value).append(referencedType).toHashCode();
  }
}

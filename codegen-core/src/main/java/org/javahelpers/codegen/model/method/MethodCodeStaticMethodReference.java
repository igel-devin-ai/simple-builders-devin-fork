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

package org.javahelpers.codegen.model.method;

import static java.util.Objects.requireNonNull;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.javahelpers.codegen.model.type.TypeName;

/** Static method reference used as the value of a {@code :T} placeholder. */
public final class MethodCodeStaticMethodReference extends MethodCodeTypePlaceholder {

  private final String methodName;

  /**
   * Creates a reference with a label derived from the owner simple name and method name.
   *
   * @param qualifiedMethod qualified owner type followed by the method name
   * @throws IllegalArgumentException if the owner or method name is missing
   */
  public MethodCodeStaticMethodReference(String qualifiedMethod) {
    this(
        parseOwner(qualifiedMethod),
        qualifiedMethod.substring(qualifiedMethod.lastIndexOf('.') + 1));
  }

  private MethodCodeStaticMethodReference(TypeName owner, String methodName) {
    this(owner.getSimpleName() + "." + methodName, owner, methodName);
  }

  /**
   * Creates a reference to a static method.
   *
   * @param label name of placeholder
   * @param owner type declaring the static method
   * @param methodName name of the static method
   */
  public MethodCodeStaticMethodReference(String label, TypeName owner, String methodName) {
    super(label, requireNonNull(owner, "owner"));
    this.methodName = requireNonNull(methodName, "methodName");
  }

  /**
   * Creates a reference from a qualified method name such as {@code
   * java.util.Collections.emptyList}.
   *
   * @param label name of placeholder
   * @param qualifiedMethod qualified owner type followed by the method name
   * @throws IllegalArgumentException if the owner or method name is missing
   */
  public MethodCodeStaticMethodReference(String label, String qualifiedMethod) {
    this(
        label,
        parseOwner(qualifiedMethod),
        qualifiedMethod.substring(qualifiedMethod.lastIndexOf('.') + 1));
  }

  private static TypeName parseOwner(String qualifiedMethod) {
    requireNonNull(qualifiedMethod, "qualifiedMethod");
    int separator = qualifiedMethod.lastIndexOf('.');
    if (separator <= 0
        || separator == qualifiedMethod.length() - 1
        || qualifiedMethod.startsWith(".")
        || qualifiedMethod.contains("..")) {
      throw new IllegalArgumentException(
          "Expected a qualified static method name: " + qualifiedMethod);
    }
    return TypeName.parse(qualifiedMethod.substring(0, separator));
  }

  /**
   * Returns the referenced static method name.
   *
   * @return static method name
   */
  public String getMethodName() {
    return methodName;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    MethodCodeStaticMethodReference that = (MethodCodeStaticMethodReference) o;
    return new EqualsBuilder()
        .appendSuper(super.equals(o))
        .append(methodName, that.methodName)
        .isEquals();
  }

  @Override
  public int hashCode() {
    return new HashCodeBuilder(17, 37)
        .appendSuper(super.hashCode())
        .append(methodName)
        .toHashCode();
  }

  @Override
  public String toString() {
    return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
        .appendSuper(super.toString())
        .append("methodName", methodName)
        .toString();
  }
}

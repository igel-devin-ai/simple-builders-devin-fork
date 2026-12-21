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

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.javahelpers.codegen.model.type.TypeName;

/**
 * Placeholder for a reference to a static member of a type, rendered as {@code $label:M}: backends
 * render the plain member name when the generated unit statically imports it, otherwise the
 * qualified {@code Owner.member} reference with the usual collision qualification of the owner.
 */
public class MethodCodeStaticMemberPlaceholder extends MethodCodePlaceholder<TypeName> {

  private final String member;

  /**
   * Constructor for placeholders.
   *
   * @param label name of placeholder
   * @param value owner type of the static member
   * @param member simple name of the static member
   */
  public MethodCodeStaticMemberPlaceholder(String label, TypeName value, String member) {
    super(label, value);
    this.member = member;
  }

  /**
   * Getter for the static member name.
   *
   * @return simple member name
   */
  public String getMember() {
    return member;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    MethodCodeStaticMemberPlaceholder that = (MethodCodeStaticMemberPlaceholder) o;
    return new EqualsBuilder().appendSuper(super.equals(o)).append(member, that.member).isEquals();
  }

  @Override
  public int hashCode() {
    return new HashCodeBuilder(17, 37).appendSuper(super.hashCode()).append(member).toHashCode();
  }

  @Override
  public String toString() {
    return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
        .append("member", member)
        .toString();
  }
}

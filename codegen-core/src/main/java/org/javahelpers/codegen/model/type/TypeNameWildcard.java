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

import java.util.Objects;
import java.util.Optional;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/** A wildcard type argument, optionally bounded above or below by another type. */
public final class TypeNameWildcard extends TypeName {

  private final BoundKind boundKind;

  private final TypeName bound;

  /** Creates an unbounded wildcard. */
  public TypeNameWildcard() {
    super("", "?");
    boundKind = BoundKind.UNBOUNDED;
    bound = null;
  }

  private TypeNameWildcard(BoundKind boundKind, TypeName bound) {
    super("", "?");
    this.boundKind = boundKind;
    this.bound = Objects.requireNonNull(bound, "bound");
  }

  public Optional<TypeName> getBound() {
    return Optional.ofNullable(bound);
  }

  public BoundKind getBoundKind() {
    return boundKind;
  }

  /**
   * Creates an upper-bounded wildcard.
   *
   * @param bound the non-null upper bound
   * @return the wildcard
   */
  public static TypeNameWildcard extendsBound(TypeName bound) {
    return new TypeNameWildcard(BoundKind.EXTENDS, bound);
  }

  /**
   * Creates a wildcard with an upper (extends) bound of the given class.
   *
   * @param bound upper bound class
   * @return wildcard with extends bound
   */
  public static TypeNameWildcard extendsBound(Class<?> bound) {
    return extendsBound(TypeName.of(bound));
  }

  @Override
  public String getFullQualifiedName() {
    return switch (boundKind) {
      case UNBOUNDED -> "?";
      case EXTENDS -> "? extends " + bound.getFullQualifiedName();
      case SUPER -> "? super " + bound.getFullQualifiedName();
    };
  }

  /**
   * Creates a lower-bounded wildcard.
   *
   * @param bound the non-null lower bound
   * @return the wildcard
   */
  public static TypeNameWildcard superBound(TypeName bound) {
    return new TypeNameWildcard(BoundKind.SUPER, bound);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }

    if (o == null || getClass() != o.getClass()) {
      return false;
    }

    TypeNameWildcard that = (TypeNameWildcard) o;

    return new EqualsBuilder()
        .appendSuper(super.equals(o))
        .append(boundKind, that.boundKind)
        .append(bound, that.bound)
        .isEquals();
  }

  @Override
  public int hashCode() {
    return new HashCodeBuilder(17, 37)
        .appendSuper(super.hashCode())
        .append(boundKind)
        .append(bound)
        .toHashCode();
  }

  @Override
  public String toString() {
    return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
        .append("boundKind", boundKind)
        .append("bound", bound)
        .toString();
  }

  public enum BoundKind {
    UNBOUNDED,
    EXTENDS,
    SUPER
  }
}

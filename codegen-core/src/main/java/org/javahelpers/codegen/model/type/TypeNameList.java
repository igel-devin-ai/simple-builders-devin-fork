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

import java.util.List;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * Represents a type that implements the {@code java.util.List} interface.
 *
 * <p>This includes the List interface itself as well as any concrete implementations like
 * ArrayList, LinkedList, Vector, Stack, or custom List implementations.
 *
 * <p>The concrete class name (e.g., "ArrayList") is preserved in the package and class name fields,
 * while this subclass indicates that the type implements the List interface.
 *
 * <p>Examples:
 *
 * <ul>
 *   <li>{@code List<String>} -&gt; TypeNameList with 1 inner type argument
 *   <li>{@code ArrayList<Person>} -&gt; TypeNameList with 1 inner type argument
 *   <li>{@code List} (raw type) -&gt; TypeNameList with 0 inner type arguments
 * </ul>
 */
public class TypeNameList extends TypeNameCollection {

  /**
   * Creates a {@code TypeNameList} based on another {@code TypeName} as outer type and a list of
   * inner type arguments.
   *
   * @param outerType the outer type to use for package and class name (the concrete List
   *     implementation)
   * @param innerTypeArguments the list of generic type arguments (all class type parameters)
   * @param elementType the actual List element type (extracted from List interface)
   */
  public TypeNameList(TypeName outerType, List<TypeName> innerTypeArguments, TypeName elementType) {
    super(outerType, innerTypeArguments, elementType, "List");
  }

  /**
   * Creates a {@code TypeNameList} for the {@code java.util.List} interface parameterized with the
   * given element type.
   *
   * @param elementType the list element type
   * @return a {@code TypeNameList} representing {@code List<elementType>}
   */
  public static TypeNameList of(TypeName elementType) {
    return new TypeNameList(TypeName.of(List.class), List.of(elementType), elementType);
  }

  /**
   * Creates a {@code TypeNameList} for the {@code java.util.List} interface parameterized with the
   * given element class.
   *
   * @param elementClass the list element class
   * @return a {@code TypeNameList} representing {@code List<elementClass>}
   */
  public static TypeNameList of(Class<?> elementClass) {
    return of(TypeName.of(elementClass));
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    TypeNameList that = (TypeNameList) o;
    return new EqualsBuilder().appendSuper(super.equals(o)).isEquals();
  }

  @Override
  public int hashCode() {
    return new HashCodeBuilder(17, 37).appendSuper(super.hashCode()).toHashCode();
  }

  @Override
  public String toString() {
    return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE).toString();
  }
}

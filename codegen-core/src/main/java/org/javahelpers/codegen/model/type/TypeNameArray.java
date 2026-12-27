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

import java.util.Optional;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/** TypeName is a specific array type. Holding name of class and package of inner type. */
public class TypeNameArray extends TypeName {

  private final TypeName typeOfArray;

  /**
   * Creates an array type with the given element type.
   *
   * @param innerType the array element type
   * @return array of {@code innerType}
   */
  public static TypeNameArray of(TypeName innerType) {
    return new TypeNameArray(innerType);
  }

  /**
   * Creates an array type with the given element class.
   *
   * @param innerClass the array element class
   * @return array of {@code innerClass}
   */
  public static TypeNameArray of(Class<?> innerClass) {
    return new TypeNameArray(TypeName.of(innerClass));
  }

  /**
   * Constructor for simple classes.
   *
   * @param packageName name of package
   * @param simpleName simple name of class, could not be null and must not contain {@code '.'}
   */
  public TypeNameArray(String packageName, String simpleName) {
    super(packageName, simpleName);
    this.typeOfArray = new TypeName(packageName, simpleName);
  }

  /**
   * Constructor with innerType.
   *
   * @param innerType name of package
   */
  public TypeNameArray(TypeName innerType) {
    super(innerType.getPackageName(), innerType.getSimpleName());
    this.typeOfArray = innerType;
  }

  @Override
  public String getFullQualifiedName() {
    return typeOfArray.getFullQualifiedName() + "[]";
  }

  /**
   * Helper function to hold a specific inner type.Is empty if this is a class without generic parts
   * or a class has multiple generics.
   *
   * @return {@code java.util.Optional<TypeName>} if there is a single inner generic type, otherwise
   *     {@code java.util.Optional.EMPTY}
   */
  @Override
  public Optional<TypeName> getInnerType() {
    return Optional.of(typeOfArray);
  }

  @Override
  public String getRawQualifiedName() {
    return typeOfArray.getRawQualifiedName() + "[]";
  }

  @Override
  public String getClassName() {
    return typeOfArray.getClassName();
  }

  /**
   * Helper function to return the type of objects in array.
   *
   * @return the TypeName of the array element type
   */
  public TypeName getTypeOfArray() {
    return typeOfArray;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }

    if (o == null || getClass() != o.getClass()) {
      return false;
    }

    TypeNameArray that = (TypeNameArray) o;

    return new EqualsBuilder()
        .appendSuper(super.equals(o))
        .append(typeOfArray, that.typeOfArray)
        .isEquals();
  }

  @Override
  public int hashCode() {
    return new HashCodeBuilder(17, 37)
        .appendSuper(super.hashCode())
        .append(typeOfArray)
        .toHashCode();
  }

  @Override
  public String toString() {
    return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
        .append("typeOfArray", typeOfArray)
        .toString();
  }
}

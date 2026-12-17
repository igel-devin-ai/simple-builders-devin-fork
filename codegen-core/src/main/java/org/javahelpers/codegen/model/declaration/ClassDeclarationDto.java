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

package org.javahelpers.codegen.model.declaration;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.javahelpers.codegen.model.annotation.InterfaceName;
import org.javahelpers.codegen.model.core.ClassFieldDto;
import org.javahelpers.codegen.model.method.ConstructorDto;
import org.javahelpers.codegen.model.type.GenericParameterDto;
import org.javahelpers.codegen.model.type.TypeName;

/** A Java class declaration. */
public final class ClassDeclarationDto extends TypeDeclarationDto
    implements ClassDeclarationDtoBuilder.With {
  @Override
  public <R> R accept(TypeDeclarationVisitor<R> visitor) {
    return visitor.visitClass(this);
  }

  private final List<GenericParameterDto> generics = new ArrayList<>();

  public List<GenericParameterDto> getGenerics() {
    return generics;
  }

  public void addGenericParameter(GenericParameterDto value) {
    generics.add(Objects.requireNonNull(value));
  }

  private TypeName superType;

  public TypeName getSuperType() {
    return superType;
  }

  public void setSuperType(TypeName value) {
    this.superType = value;
  }

  private final List<InterfaceName> interfaces = new ArrayList<>();

  public List<InterfaceName> getInterfaces() {
    return interfaces;
  }

  public void addInterfaceType(InterfaceName value) {
    interfaces.add(Objects.requireNonNull(value));
  }

  private final List<ClassFieldDto> fields = new ArrayList<>();

  public List<ClassFieldDto> getFields() {
    return fields;
  }

  public void addField(ClassFieldDto value) {
    fields.add(Objects.requireNonNull(value));
  }

  private final List<ConstructorDto> constructors = new ArrayList<>();

  public List<ConstructorDto> getConstructors() {
    return constructors;
  }

  public void addConstructor(ConstructorDto value) {
    constructors.add(Objects.requireNonNull(value));
  }

  private boolean isStatic;

  public boolean isStatic() {
    return isStatic;
  }

  public void setStatic(boolean value) {
    this.isStatic = value;
  }

  private boolean isFinal;

  public boolean isFinal() {
    return isFinal;
  }

  public void setFinal(boolean value) {
    this.isFinal = value;
  }
}

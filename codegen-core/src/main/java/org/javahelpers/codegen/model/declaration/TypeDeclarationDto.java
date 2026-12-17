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
import org.javahelpers.codegen.enums.AccessModifier;
import org.javahelpers.codegen.model.annotation.AnnotationDto;
import org.javahelpers.codegen.model.javadoc.JavadocDto;
import org.javahelpers.codegen.model.method.MethodDto;

/** Shared Java declaration metadata, independent of its position in a compilation unit. */
public abstract sealed class TypeDeclarationDto
    permits ClassDeclarationDto,
        InterfaceDeclarationDto,
        EnumDeclarationDto,
        RecordDeclarationDto,
        AnnotationTypeDeclarationDto {
  public abstract <R> R accept(TypeDeclarationVisitor<R> visitor);

  private String name;

  public String getName() {
    return name;
  }

  public void setName(String value) {
    this.name = value;
  }

  private AccessModifier visibility;

  public AccessModifier getVisibility() {
    return visibility;
  }

  public void setVisibility(AccessModifier value) {
    this.visibility = value;
  }

  private JavadocDto javadoc;

  public JavadocDto getJavadoc() {
    return javadoc;
  }

  public void setJavadoc(JavadocDto value) {
    this.javadoc = value;
  }

  private final List<AnnotationDto> annotations = new ArrayList<>();

  public List<AnnotationDto> getAnnotations() {
    return annotations;
  }

  public void addAnnotation(AnnotationDto value) {
    annotations.add(Objects.requireNonNull(value));
  }

  private final List<MethodDto> methods = new ArrayList<>();

  public List<MethodDto> getMethods() {
    return methods;
  }

  public void addMethod(MethodDto value) {
    methods.add(Objects.requireNonNull(value));
  }

  private final List<TypeDeclarationDto> nestedTypes = new ArrayList<>();

  public List<TypeDeclarationDto> getNestedTypes() {
    return nestedTypes;
  }

  public void addNestedType(TypeDeclarationDto value) {
    nestedTypes.add(Objects.requireNonNull(value));
  }
}

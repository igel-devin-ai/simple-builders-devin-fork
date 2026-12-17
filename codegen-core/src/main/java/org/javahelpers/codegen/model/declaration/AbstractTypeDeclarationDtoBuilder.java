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

import static org.javahelpers.codegen.builders.TrackedValue.changedValue;
import static org.javahelpers.codegen.builders.TrackedValue.initialValue;
import static org.javahelpers.codegen.builders.TrackedValue.unsetValue;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.javahelpers.codegen.builders.IBuilderBase;
import org.javahelpers.codegen.builders.TrackedValue;
import org.javahelpers.codegen.enums.AccessModifier;
import org.javahelpers.codegen.model.annotation.AnnotationDto;
import org.javahelpers.codegen.model.annotation.AnnotationDtoBuilder;
import org.javahelpers.codegen.model.javadoc.JavadocDto;
import org.javahelpers.codegen.model.javadoc.JavadocDtoBuilder;
import org.javahelpers.codegen.model.method.MethodDto;
import org.javahelpers.codegen.model.method.MethodDtoBuilder;

/** Fluent helpers shared by every legal Java type declaration. */
public abstract class AbstractTypeDeclarationDtoBuilder<
        T extends TypeDeclarationDto, B extends AbstractTypeDeclarationDtoBuilder<T, B>>
    implements IBuilderBase<T> {
  private TrackedValue<String> name = unsetValue();
  private TrackedValue<AccessModifier> visibility = unsetValue();
  private TrackedValue<JavadocDto> javadoc = unsetValue();
  private TrackedValue<List<AnnotationDto>> annotations = unsetValue();
  private TrackedValue<List<MethodDto>> methods = unsetValue();
  private TrackedValue<List<TypeDeclarationDto>> nestedTypes = unsetValue();

  protected AbstractTypeDeclarationDtoBuilder() {}

  protected AbstractTypeDeclarationDtoBuilder(T instance) {
    this.name = initialValue(instance.getName());
    this.visibility = initialValue(instance.getVisibility());
    this.javadoc = initialValue(instance.getJavadoc());
    this.annotations = initialValue(new ArrayList<>(instance.getAnnotations()));
    this.methods = initialValue(new ArrayList<>(instance.getMethods()));
    this.nestedTypes = initialValue(new ArrayList<>(instance.getNestedTypes()));
  }

  protected abstract B self();

  protected abstract T newDeclaration();

  protected void applyKindMembers(T result) {}

  public B name(String value) {
    this.name = changedValue(value);
    return self();
  }

  public B visibility(AccessModifier value) {
    this.visibility = changedValue(value);
    return self();
  }

  public B javadoc(JavadocDto value) {
    this.javadoc = changedValue(value);
    return self();
  }

  public B annotations(List<AnnotationDto> values) {
    this.annotations = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return self();
  }

  public B annotation(AnnotationDto value) {
    List<AnnotationDto> values = new ArrayList<>(annotations.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.annotations = changedValue(values);
    return self();
  }

  public B annotation(Consumer<AnnotationDtoBuilder> consumer) {
    AnnotationDtoBuilder builder = AnnotationDtoBuilder.create();
    consumer.accept(builder);
    return annotation(builder.build());
  }

  public B methods(List<MethodDto> values) {
    this.methods = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return self();
  }

  public B method(MethodDto value) {
    List<MethodDto> values = new ArrayList<>(methods.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.methods = changedValue(values);
    return self();
  }

  public B method(Consumer<MethodDtoBuilder> consumer) {
    MethodDtoBuilder builder = MethodDtoBuilder.create();
    consumer.accept(builder);
    return method(builder.build());
  }

  public B nestedTypes(List<TypeDeclarationDto> values) {
    this.nestedTypes = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return self();
  }

  public B nestedType(TypeDeclarationDto value) {
    List<TypeDeclarationDto> values = new ArrayList<>(nestedTypes.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.nestedTypes = changedValue(values);
    return self();
  }

  public B annotation(Class<?> type) {
    return annotation(AnnotationDtoBuilder.create().annotationType(type).build());
  }

  public B javadoc(Consumer<JavadocDtoBuilder> consumer) {
    JavadocDtoBuilder builder = JavadocDtoBuilder.create();
    consumer.accept(builder);
    return javadoc(builder.build());
  }

  public B nestedClass(Consumer<ClassDeclarationDtoBuilder> consumer) {
    ClassDeclarationDtoBuilder builder = ClassDeclarationDtoBuilder.create();
    consumer.accept(builder);
    return nestedType(builder.build());
  }

  public B nestedInterface(Consumer<InterfaceDeclarationDtoBuilder> consumer) {
    InterfaceDeclarationDtoBuilder builder = InterfaceDeclarationDtoBuilder.create();
    consumer.accept(builder);
    return nestedType(builder.build());
  }

  public B nestedEnum(Consumer<EnumDeclarationDtoBuilder> consumer) {
    EnumDeclarationDtoBuilder builder = EnumDeclarationDtoBuilder.create();
    consumer.accept(builder);
    return nestedType(builder.build());
  }

  public B nestedRecord(Consumer<RecordDeclarationDtoBuilder> consumer) {
    RecordDeclarationDtoBuilder builder = RecordDeclarationDtoBuilder.create();
    consumer.accept(builder);
    return nestedType(builder.build());
  }

  public B nestedAnnotationType(Consumer<AnnotationTypeDeclarationDtoBuilder> consumer) {
    AnnotationTypeDeclarationDtoBuilder builder = AnnotationTypeDeclarationDtoBuilder.create();
    consumer.accept(builder);
    return nestedType(builder.build());
  }

  public B annotations(Supplier<List<AnnotationDto>> values) {
    return annotations(values.get());
  }

  public B methods(Supplier<List<MethodDto>> values) {
    return methods(values.get());
  }

  public B nestedTypes(Supplier<List<TypeDeclarationDto>> values) {
    return nestedTypes(values.get());
  }

  @SafeVarargs
  public final B annotations(Consumer<AnnotationDtoBuilder>... consumers) {
    for (Consumer<AnnotationDtoBuilder> consumer : consumers) annotation(consumer);
    return self();
  }

  @SafeVarargs
  public final B methods(Consumer<MethodDtoBuilder>... consumers) {
    for (Consumer<MethodDtoBuilder> consumer : consumers) method(consumer);
    return self();
  }

  public B javadoc(String description) {
    return javadoc(j -> j.description(description));
  }

  @Override
  public T build() {
    if (!name.isSet() || name.valueOr(null) == null || name.value().isBlank())
      throw new IllegalStateException("Required field 'name' must be set before calling build()");
    T result = newDeclaration();
    name.ifSet(result::setName);
    visibility.ifSet(result::setVisibility);
    javadoc.ifSet(result::setJavadoc);
    annotations.ifSet(values -> result.getAnnotations().addAll(values));
    methods.ifSet(values -> result.getMethods().addAll(values));
    nestedTypes.ifSet(values -> result.getNestedTypes().addAll(values));
    applyKindMembers(result);
    return result;
  }
}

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
import org.javahelpers.codegen.builders.TrackedValue;
import org.javahelpers.codegen.model.core.ClassFieldDto;
import org.javahelpers.codegen.model.core.ClassFieldDtoBuilder;
import org.javahelpers.codegen.model.method.MethodDto;
import org.javahelpers.codegen.model.method.MethodDtoBuilder;

/** Builder exposing the members of a AnnotationTypeDeclarationDto. */
public final class AnnotationTypeDeclarationDtoBuilder
    extends AbstractTypeDeclarationDtoBuilder<
        AnnotationTypeDeclarationDto, AnnotationTypeDeclarationDtoBuilder> {
  private TrackedValue<List<ClassFieldDto>> constantFields = unsetValue();

  public AnnotationTypeDeclarationDtoBuilder() {}

  public AnnotationTypeDeclarationDtoBuilder(AnnotationTypeDeclarationDto instance) {
    super(instance);
    this.constantFields = initialValue(new ArrayList<>(instance.getConstantFields()));
  }

  public static AnnotationTypeDeclarationDtoBuilder create() {
    return new AnnotationTypeDeclarationDtoBuilder();
  }

  @Override
  protected AnnotationTypeDeclarationDtoBuilder self() {
    return this;
  }

  @Override
  protected AnnotationTypeDeclarationDto newDeclaration() {
    return new AnnotationTypeDeclarationDto();
  }

  public AnnotationTypeDeclarationDtoBuilder constantFields(List<ClassFieldDto> values) {
    this.constantFields = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  public AnnotationTypeDeclarationDtoBuilder constantField(ClassFieldDto value) {
    List<ClassFieldDto> values = new ArrayList<>(constantFields.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.constantFields = changedValue(values);
    return this;
  }

  public AnnotationTypeDeclarationDtoBuilder constantField(
      Consumer<ClassFieldDtoBuilder> consumer) {
    ClassFieldDtoBuilder builder = ClassFieldDtoBuilder.create();
    consumer.accept(builder);
    return constantField(builder.build());
  }

  public AnnotationTypeDeclarationDtoBuilder element(MethodDto value) {
    return method(value);
  }

  public AnnotationTypeDeclarationDtoBuilder element(Consumer<MethodDtoBuilder> consumer) {
    return method(consumer);
  }

  public AnnotationTypeDeclarationDtoBuilder elements(List<MethodDto> values) {
    return methods(values);
  }

  public AnnotationTypeDeclarationDtoBuilder constantFields(Supplier<List<ClassFieldDto>> values) {
    return constantFields(values.get());
  }

  public AnnotationTypeDeclarationDtoBuilder elements(Supplier<List<MethodDto>> values) {
    return elements(values.get());
  }

  @SafeVarargs
  public final AnnotationTypeDeclarationDtoBuilder constantFields(
      Consumer<ClassFieldDtoBuilder>... consumers) {
    for (Consumer<ClassFieldDtoBuilder> consumer : consumers) constantField(consumer);
    return this;
  }

  @Override
  protected void applyKindMembers(AnnotationTypeDeclarationDto result) {
    constantFields.ifSet(values -> result.getConstantFields().addAll(values));
  }

  public interface With {
    default AnnotationTypeDeclarationDtoBuilder with() {
      return new AnnotationTypeDeclarationDtoBuilder((AnnotationTypeDeclarationDto) this);
    }

    default AnnotationTypeDeclarationDto with(
        Consumer<AnnotationTypeDeclarationDtoBuilder> consumer) {
      AnnotationTypeDeclarationDtoBuilder builder = with();
      consumer.accept(builder);
      return builder.build();
    }
  }
}

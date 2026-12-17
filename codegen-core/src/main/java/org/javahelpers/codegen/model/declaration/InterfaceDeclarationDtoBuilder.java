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
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.javahelpers.codegen.builders.TrackedValue;
import org.javahelpers.codegen.model.annotation.InterfaceName;
import org.javahelpers.codegen.model.core.ClassFieldDto;
import org.javahelpers.codegen.model.core.ClassFieldDtoBuilder;
import org.javahelpers.codegen.model.type.GenericParameterDto;
import org.javahelpers.codegen.model.type.GenericParameterDtoBuilder;
import org.javahelpers.codegen.model.type.TypeName;

/** Builder exposing the members of a InterfaceDeclarationDto. */
public final class InterfaceDeclarationDtoBuilder
    extends AbstractTypeDeclarationDtoBuilder<
        InterfaceDeclarationDto, InterfaceDeclarationDtoBuilder> {
  private TrackedValue<List<GenericParameterDto>> generics = unsetValue();
  private TrackedValue<List<InterfaceName>> extendedInterfaces = unsetValue();
  private TrackedValue<List<ClassFieldDto>> constantFields = unsetValue();

  public InterfaceDeclarationDtoBuilder() {}

  public InterfaceDeclarationDtoBuilder(InterfaceDeclarationDto instance) {
    super(instance);
    this.generics = initialValue(new ArrayList<>(instance.getGenerics()));
    this.extendedInterfaces = initialValue(new ArrayList<>(instance.getExtendedInterfaces()));
    this.constantFields = initialValue(new ArrayList<>(instance.getConstantFields()));
  }

  public static InterfaceDeclarationDtoBuilder create() {
    return new InterfaceDeclarationDtoBuilder();
  }

  @Override
  protected InterfaceDeclarationDtoBuilder self() {
    return this;
  }

  @Override
  protected InterfaceDeclarationDto newDeclaration() {
    return new InterfaceDeclarationDto();
  }

  public InterfaceDeclarationDtoBuilder generics(List<GenericParameterDto> values) {
    this.generics = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  public InterfaceDeclarationDtoBuilder genericParameter(Supplier<GenericParameterDto> value) {
    return genericParameter(value.get());
  }

  public InterfaceDeclarationDtoBuilder genericParameter(GenericParameterDto... values) {
    for (GenericParameterDto value : values) genericParameter(value);
    return this;
  }

  public InterfaceDeclarationDtoBuilder genericParameter(GenericParameterDto value) {
    List<GenericParameterDto> values = new ArrayList<>(generics.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.generics = changedValue(values);
    return this;
  }

  public InterfaceDeclarationDtoBuilder genericParameter(
      Consumer<GenericParameterDtoBuilder> consumer) {
    GenericParameterDtoBuilder builder = GenericParameterDtoBuilder.create();
    consumer.accept(builder);
    return genericParameter(builder.build());
  }

  public InterfaceDeclarationDtoBuilder extendedInterfaces(List<InterfaceName> values) {
    this.extendedInterfaces = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  public InterfaceDeclarationDtoBuilder extendedInterface(InterfaceName value) {
    List<InterfaceName> values = new ArrayList<>(extendedInterfaces.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.extendedInterfaces = changedValue(values);
    return this;
  }

  public InterfaceDeclarationDtoBuilder constantFields(List<ClassFieldDto> values) {
    this.constantFields = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  public InterfaceDeclarationDtoBuilder constantField(ClassFieldDto value) {
    List<ClassFieldDto> values = new ArrayList<>(constantFields.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.constantFields = changedValue(values);
    return this;
  }

  public InterfaceDeclarationDtoBuilder constantField(Consumer<ClassFieldDtoBuilder> consumer) {
    ClassFieldDtoBuilder builder = ClassFieldDtoBuilder.create();
    consumer.accept(builder);
    return constantField(builder.build());
  }

  public InterfaceDeclarationDtoBuilder extendedInterface(Class<?> type) {
    return extendedInterface(new InterfaceName(type.getPackageName(), type.getSimpleName()));
  }

  public InterfaceDeclarationDtoBuilder generics(Supplier<List<GenericParameterDto>> values) {
    return generics(values.get());
  }

  public InterfaceDeclarationDtoBuilder extendedInterfaces(Supplier<List<InterfaceName>> values) {
    return extendedInterfaces(values.get());
  }

  public InterfaceDeclarationDtoBuilder constantFields(Supplier<List<ClassFieldDto>> values) {
    return constantFields(values.get());
  }

  @SafeVarargs
  public final InterfaceDeclarationDtoBuilder generics(
      Consumer<GenericParameterDtoBuilder>... consumers) {
    for (Consumer<GenericParameterDtoBuilder> consumer : consumers) genericParameter(consumer);
    return this;
  }

  @SafeVarargs
  public final InterfaceDeclarationDtoBuilder constantFields(
      Consumer<ClassFieldDtoBuilder>... consumers) {
    for (Consumer<ClassFieldDtoBuilder> consumer : consumers) constantField(consumer);
    return this;
  }

  public InterfaceDeclarationDtoBuilder genericParameter(String name, TypeName... bounds) {
    return genericParameter(g -> g.name(name).upperBounds(Arrays.asList(bounds)));
  }

  public InterfaceDeclarationDtoBuilder genericParameterWithUpperBound(
      String name, Class<?>... bounds) {
    return genericParameter(name, Arrays.stream(bounds).map(TypeName::of).toArray(TypeName[]::new));
  }

  @Override
  protected void applyKindMembers(InterfaceDeclarationDto result) {
    generics.ifSet(values -> result.getGenerics().addAll(values));
    extendedInterfaces.ifSet(values -> result.getExtendedInterfaces().addAll(values));
    constantFields.ifSet(values -> result.getConstantFields().addAll(values));
  }

  public interface With {
    default InterfaceDeclarationDtoBuilder with() {
      return new InterfaceDeclarationDtoBuilder((InterfaceDeclarationDto) this);
    }

    default InterfaceDeclarationDto with(Consumer<InterfaceDeclarationDtoBuilder> consumer) {
      InterfaceDeclarationDtoBuilder builder = with();
      consumer.accept(builder);
      return builder.build();
    }
  }
}

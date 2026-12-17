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
import org.javahelpers.codegen.model.annotation.InterfaceName;
import org.javahelpers.codegen.model.core.ClassFieldDto;
import org.javahelpers.codegen.model.core.ClassFieldDtoBuilder;
import org.javahelpers.codegen.model.method.ConstructorDto;
import org.javahelpers.codegen.model.method.ConstructorDtoBuilder;
import org.javahelpers.codegen.model.type.EnumConstantDto;

/** Builder exposing the members of a EnumDeclarationDto. */
public final class EnumDeclarationDtoBuilder
    extends AbstractTypeDeclarationDtoBuilder<EnumDeclarationDto, EnumDeclarationDtoBuilder> {
  private TrackedValue<List<EnumConstantDto>> constants = unsetValue();
  private TrackedValue<List<InterfaceName>> interfaces = unsetValue();
  private TrackedValue<List<ClassFieldDto>> fields = unsetValue();
  private TrackedValue<List<ConstructorDto>> constructors = unsetValue();

  public EnumDeclarationDtoBuilder() {}

  public EnumDeclarationDtoBuilder(EnumDeclarationDto instance) {
    super(instance);
    this.constants = initialValue(new ArrayList<>(instance.getConstants()));
    this.interfaces = initialValue(new ArrayList<>(instance.getInterfaces()));
    this.fields = initialValue(new ArrayList<>(instance.getFields()));
    this.constructors = initialValue(new ArrayList<>(instance.getConstructors()));
  }

  public static EnumDeclarationDtoBuilder create() {
    return new EnumDeclarationDtoBuilder();
  }

  @Override
  protected EnumDeclarationDtoBuilder self() {
    return this;
  }

  @Override
  protected EnumDeclarationDto newDeclaration() {
    return new EnumDeclarationDto();
  }

  public EnumDeclarationDtoBuilder constants(List<EnumConstantDto> values) {
    this.constants = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  public EnumDeclarationDtoBuilder constant(EnumConstantDto value) {
    List<EnumConstantDto> values = new ArrayList<>(constants.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.constants = changedValue(values);
    return this;
  }

  public EnumDeclarationDtoBuilder interfaces(List<InterfaceName> values) {
    this.interfaces = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  public EnumDeclarationDtoBuilder interfaceType(InterfaceName value) {
    List<InterfaceName> values = new ArrayList<>(interfaces.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.interfaces = changedValue(values);
    return this;
  }

  public EnumDeclarationDtoBuilder fields(List<ClassFieldDto> values) {
    this.fields = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  public EnumDeclarationDtoBuilder field(ClassFieldDto value) {
    List<ClassFieldDto> values = new ArrayList<>(fields.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.fields = changedValue(values);
    return this;
  }

  public EnumDeclarationDtoBuilder field(Consumer<ClassFieldDtoBuilder> consumer) {
    ClassFieldDtoBuilder builder = ClassFieldDtoBuilder.create();
    consumer.accept(builder);
    return field(builder.build());
  }

  public EnumDeclarationDtoBuilder constructors(List<ConstructorDto> values) {
    this.constructors = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  public EnumDeclarationDtoBuilder constructor(ConstructorDto value) {
    List<ConstructorDto> values = new ArrayList<>(constructors.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.constructors = changedValue(values);
    return this;
  }

  public EnumDeclarationDtoBuilder constructor(Consumer<ConstructorDtoBuilder> consumer) {
    ConstructorDtoBuilder builder = ConstructorDtoBuilder.create();
    consumer.accept(builder);
    return constructor(builder.build());
  }

  public EnumDeclarationDtoBuilder constant(String name) {
    EnumConstantDto value = new EnumConstantDto();
    value.setName(name);
    return constant(value);
  }

  public EnumDeclarationDtoBuilder interfaceType(Class<?> type) {
    return interfaceType(new InterfaceName(type.getPackageName(), type.getSimpleName()));
  }

  public EnumDeclarationDtoBuilder constants(Supplier<List<EnumConstantDto>> values) {
    return constants(values.get());
  }

  public EnumDeclarationDtoBuilder interfaces(Supplier<List<InterfaceName>> values) {
    return interfaces(values.get());
  }

  public EnumDeclarationDtoBuilder fields(Supplier<List<ClassFieldDto>> values) {
    return fields(values.get());
  }

  public EnumDeclarationDtoBuilder constructors(Supplier<List<ConstructorDto>> values) {
    return constructors(values.get());
  }

  @SafeVarargs
  public final EnumDeclarationDtoBuilder fields(Consumer<ClassFieldDtoBuilder>... consumers) {
    for (Consumer<ClassFieldDtoBuilder> consumer : consumers) field(consumer);
    return this;
  }

  @SafeVarargs
  public final EnumDeclarationDtoBuilder constructors(
      Consumer<ConstructorDtoBuilder>... consumers) {
    for (Consumer<ConstructorDtoBuilder> consumer : consumers) constructor(consumer);
    return this;
  }

  @Override
  protected void applyKindMembers(EnumDeclarationDto result) {
    constants.ifSet(values -> result.getConstants().addAll(values));
    interfaces.ifSet(values -> result.getInterfaces().addAll(values));
    fields.ifSet(values -> result.getFields().addAll(values));
    constructors.ifSet(values -> result.getConstructors().addAll(values));
  }

  public interface With {
    default EnumDeclarationDtoBuilder with() {
      return new EnumDeclarationDtoBuilder((EnumDeclarationDto) this);
    }

    default EnumDeclarationDto with(Consumer<EnumDeclarationDtoBuilder> consumer) {
      EnumDeclarationDtoBuilder builder = with();
      consumer.accept(builder);
      return builder.build();
    }
  }
}

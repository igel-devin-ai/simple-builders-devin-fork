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
import org.javahelpers.codegen.model.method.ConstructorDto;
import org.javahelpers.codegen.model.method.ConstructorDtoBuilder;
import org.javahelpers.codegen.model.type.GenericParameterDto;
import org.javahelpers.codegen.model.type.GenericParameterDtoBuilder;
import org.javahelpers.codegen.model.type.TypeName;

/** Builder exposing the members of a RecordDeclarationDto. */
public final class RecordDeclarationDtoBuilder
    extends AbstractTypeDeclarationDtoBuilder<RecordDeclarationDto, RecordDeclarationDtoBuilder> {
  private TrackedValue<List<GenericParameterDto>> generics = unsetValue();
  private TrackedValue<List<ClassFieldDto>> components = unsetValue();
  private TrackedValue<List<InterfaceName>> interfaces = unsetValue();
  private TrackedValue<List<ConstructorDto>> constructors = unsetValue();
  private TrackedValue<List<ClassFieldDto>> staticFields = unsetValue();

  public RecordDeclarationDtoBuilder() {}

  public RecordDeclarationDtoBuilder(RecordDeclarationDto instance) {
    super(instance);
    this.generics = initialValue(new ArrayList<>(instance.getGenerics()));
    this.components = initialValue(new ArrayList<>(instance.getComponents()));
    this.interfaces = initialValue(new ArrayList<>(instance.getInterfaces()));
    this.constructors = initialValue(new ArrayList<>(instance.getConstructors()));
    this.staticFields = initialValue(new ArrayList<>(instance.getStaticFields()));
  }

  public static RecordDeclarationDtoBuilder create() {
    return new RecordDeclarationDtoBuilder();
  }

  @Override
  protected RecordDeclarationDtoBuilder self() {
    return this;
  }

  @Override
  protected RecordDeclarationDto newDeclaration() {
    return new RecordDeclarationDto();
  }

  public RecordDeclarationDtoBuilder generics(List<GenericParameterDto> values) {
    this.generics = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  public RecordDeclarationDtoBuilder genericParameter(Supplier<GenericParameterDto> value) {
    return genericParameter(value.get());
  }

  public RecordDeclarationDtoBuilder genericParameter(GenericParameterDto... values) {
    for (GenericParameterDto value : values) genericParameter(value);
    return this;
  }

  public RecordDeclarationDtoBuilder genericParameter(GenericParameterDto value) {
    List<GenericParameterDto> values = new ArrayList<>(generics.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.generics = changedValue(values);
    return this;
  }

  public RecordDeclarationDtoBuilder genericParameter(
      Consumer<GenericParameterDtoBuilder> consumer) {
    GenericParameterDtoBuilder builder = GenericParameterDtoBuilder.create();
    consumer.accept(builder);
    return genericParameter(builder.build());
  }

  public RecordDeclarationDtoBuilder components(List<ClassFieldDto> values) {
    this.components = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  public RecordDeclarationDtoBuilder component(ClassFieldDto value) {
    List<ClassFieldDto> values = new ArrayList<>(components.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.components = changedValue(values);
    return this;
  }

  public RecordDeclarationDtoBuilder component(Consumer<ClassFieldDtoBuilder> consumer) {
    ClassFieldDtoBuilder builder = ClassFieldDtoBuilder.create();
    consumer.accept(builder);
    return component(builder.build());
  }

  public RecordDeclarationDtoBuilder interfaces(List<InterfaceName> values) {
    this.interfaces = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  public RecordDeclarationDtoBuilder interfaceType(InterfaceName value) {
    List<InterfaceName> values = new ArrayList<>(interfaces.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.interfaces = changedValue(values);
    return this;
  }

  public RecordDeclarationDtoBuilder constructors(List<ConstructorDto> values) {
    this.constructors = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  public RecordDeclarationDtoBuilder constructor(ConstructorDto value) {
    List<ConstructorDto> values = new ArrayList<>(constructors.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.constructors = changedValue(values);
    return this;
  }

  public RecordDeclarationDtoBuilder constructor(Consumer<ConstructorDtoBuilder> consumer) {
    ConstructorDtoBuilder builder = ConstructorDtoBuilder.create();
    consumer.accept(builder);
    return constructor(builder.build());
  }

  public RecordDeclarationDtoBuilder staticFields(List<ClassFieldDto> values) {
    this.staticFields = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  public RecordDeclarationDtoBuilder staticField(ClassFieldDto value) {
    List<ClassFieldDto> values = new ArrayList<>(staticFields.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.staticFields = changedValue(values);
    return this;
  }

  public RecordDeclarationDtoBuilder staticField(Consumer<ClassFieldDtoBuilder> consumer) {
    ClassFieldDtoBuilder builder = ClassFieldDtoBuilder.create();
    consumer.accept(builder);
    return staticField(builder.build());
  }

  public RecordDeclarationDtoBuilder interfaceType(Class<?> type) {
    return interfaceType(new InterfaceName(type.getPackageName(), type.getSimpleName()));
  }

  public RecordDeclarationDtoBuilder generics(Supplier<List<GenericParameterDto>> values) {
    return generics(values.get());
  }

  public RecordDeclarationDtoBuilder components(Supplier<List<ClassFieldDto>> values) {
    return components(values.get());
  }

  public RecordDeclarationDtoBuilder interfaces(Supplier<List<InterfaceName>> values) {
    return interfaces(values.get());
  }

  public RecordDeclarationDtoBuilder constructors(Supplier<List<ConstructorDto>> values) {
    return constructors(values.get());
  }

  public RecordDeclarationDtoBuilder staticFields(Supplier<List<ClassFieldDto>> values) {
    return staticFields(values.get());
  }

  @SafeVarargs
  public final RecordDeclarationDtoBuilder generics(
      Consumer<GenericParameterDtoBuilder>... consumers) {
    for (Consumer<GenericParameterDtoBuilder> consumer : consumers) genericParameter(consumer);
    return this;
  }

  @SafeVarargs
  public final RecordDeclarationDtoBuilder components(Consumer<ClassFieldDtoBuilder>... consumers) {
    for (Consumer<ClassFieldDtoBuilder> consumer : consumers) component(consumer);
    return this;
  }

  @SafeVarargs
  public final RecordDeclarationDtoBuilder constructors(
      Consumer<ConstructorDtoBuilder>... consumers) {
    for (Consumer<ConstructorDtoBuilder> consumer : consumers) constructor(consumer);
    return this;
  }

  @SafeVarargs
  public final RecordDeclarationDtoBuilder staticFields(
      Consumer<ClassFieldDtoBuilder>... consumers) {
    for (Consumer<ClassFieldDtoBuilder> consumer : consumers) staticField(consumer);
    return this;
  }

  public RecordDeclarationDtoBuilder genericParameter(String name, TypeName... bounds) {
    return genericParameter(g -> g.name(name).upperBounds(Arrays.asList(bounds)));
  }

  public RecordDeclarationDtoBuilder genericParameterWithUpperBound(
      String name, Class<?>... bounds) {
    return genericParameter(name, Arrays.stream(bounds).map(TypeName::of).toArray(TypeName[]::new));
  }

  @Override
  protected void applyKindMembers(RecordDeclarationDto result) {
    generics.ifSet(values -> result.getGenerics().addAll(values));
    components.ifSet(values -> result.getComponents().addAll(values));
    interfaces.ifSet(values -> result.getInterfaces().addAll(values));
    constructors.ifSet(values -> result.getConstructors().addAll(values));
    staticFields.ifSet(values -> result.getStaticFields().addAll(values));
  }

  public interface With {
    default RecordDeclarationDtoBuilder with() {
      return new RecordDeclarationDtoBuilder((RecordDeclarationDto) this);
    }

    default RecordDeclarationDto with(Consumer<RecordDeclarationDtoBuilder> consumer) {
      RecordDeclarationDtoBuilder builder = with();
      consumer.accept(builder);
      return builder.build();
    }
  }
}

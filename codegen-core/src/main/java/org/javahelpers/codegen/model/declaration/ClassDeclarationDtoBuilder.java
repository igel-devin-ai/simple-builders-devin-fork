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

/** Builder exposing the members of a ClassDeclarationDto. */
public final class ClassDeclarationDtoBuilder
    extends AbstractTypeDeclarationDtoBuilder<ClassDeclarationDto, ClassDeclarationDtoBuilder> {
  private TrackedValue<List<GenericParameterDto>> generics = unsetValue();
  private TrackedValue<TypeName> superType = unsetValue();
  private TrackedValue<List<InterfaceName>> interfaces = unsetValue();
  private TrackedValue<List<ClassFieldDto>> fields = unsetValue();
  private TrackedValue<List<ConstructorDto>> constructors = unsetValue();
  private TrackedValue<Boolean> isStatic = unsetValue();
  private TrackedValue<Boolean> isFinal = unsetValue();

  public ClassDeclarationDtoBuilder() {}

  public ClassDeclarationDtoBuilder(ClassDeclarationDto instance) {
    super(instance);
    this.generics = initialValue(new ArrayList<>(instance.getGenerics()));
    this.superType = initialValue(instance.getSuperType());
    this.interfaces = initialValue(new ArrayList<>(instance.getInterfaces()));
    this.fields = initialValue(new ArrayList<>(instance.getFields()));
    this.constructors = initialValue(new ArrayList<>(instance.getConstructors()));
    this.isStatic = initialValue(instance.isStatic());
    this.isFinal = initialValue(instance.isFinal());
  }

  public static ClassDeclarationDtoBuilder create() {
    return new ClassDeclarationDtoBuilder();
  }

  @Override
  protected ClassDeclarationDtoBuilder self() {
    return this;
  }

  @Override
  protected ClassDeclarationDto newDeclaration() {
    return new ClassDeclarationDto();
  }

  public ClassDeclarationDtoBuilder generics(List<GenericParameterDto> values) {
    this.generics = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  public ClassDeclarationDtoBuilder genericParameter(Supplier<GenericParameterDto> value) {
    return genericParameter(value.get());
  }

  public ClassDeclarationDtoBuilder genericParameter(GenericParameterDto... values) {
    for (GenericParameterDto value : values) genericParameter(value);
    return this;
  }

  public ClassDeclarationDtoBuilder genericParameter(GenericParameterDto value) {
    List<GenericParameterDto> values = new ArrayList<>(generics.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.generics = changedValue(values);
    return this;
  }

  public ClassDeclarationDtoBuilder genericParameter(
      Consumer<GenericParameterDtoBuilder> consumer) {
    GenericParameterDtoBuilder builder = GenericParameterDtoBuilder.create();
    consumer.accept(builder);
    return genericParameter(builder.build());
  }

  public ClassDeclarationDtoBuilder superType(TypeName value) {
    this.superType = changedValue(value);
    return this;
  }

  public ClassDeclarationDtoBuilder interfaces(List<InterfaceName> values) {
    this.interfaces = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  public ClassDeclarationDtoBuilder interfaceType(InterfaceName value) {
    List<InterfaceName> values = new ArrayList<>(interfaces.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.interfaces = changedValue(values);
    return this;
  }

  public ClassDeclarationDtoBuilder fields(List<ClassFieldDto> values) {
    this.fields = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  public ClassDeclarationDtoBuilder field(ClassFieldDto value) {
    List<ClassFieldDto> values = new ArrayList<>(fields.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.fields = changedValue(values);
    return this;
  }

  public ClassDeclarationDtoBuilder field(Consumer<ClassFieldDtoBuilder> consumer) {
    ClassFieldDtoBuilder builder = ClassFieldDtoBuilder.create();
    consumer.accept(builder);
    return field(builder.build());
  }

  public ClassDeclarationDtoBuilder constructors(List<ConstructorDto> values) {
    this.constructors = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  public ClassDeclarationDtoBuilder constructor(ConstructorDto value) {
    List<ConstructorDto> values = new ArrayList<>(constructors.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.constructors = changedValue(values);
    return this;
  }

  public ClassDeclarationDtoBuilder constructor(Consumer<ConstructorDtoBuilder> consumer) {
    ConstructorDtoBuilder builder = ConstructorDtoBuilder.create();
    consumer.accept(builder);
    return constructor(builder.build());
  }

  public ClassDeclarationDtoBuilder isStatic(boolean value) {
    this.isStatic = changedValue(value);
    return this;
  }

  public ClassDeclarationDtoBuilder isStatic() {
    return isStatic(true);
  }

  public ClassDeclarationDtoBuilder isFinal(boolean value) {
    this.isFinal = changedValue(value);
    return this;
  }

  public ClassDeclarationDtoBuilder isFinal() {
    return isFinal(true);
  }

  public ClassDeclarationDtoBuilder superType(Class<?> type) {
    return superType(TypeName.of(type));
  }

  public ClassDeclarationDtoBuilder superType(String packageName, String name) {
    return superType(new TypeName(packageName, name));
  }

  public ClassDeclarationDtoBuilder interfaceType(Class<?> type) {
    return interfaceType(new InterfaceName(type.getPackageName(), type.getSimpleName()));
  }

  public ClassDeclarationDtoBuilder generics(Supplier<List<GenericParameterDto>> values) {
    return generics(values.get());
  }

  public ClassDeclarationDtoBuilder interfaces(Supplier<List<InterfaceName>> values) {
    return interfaces(values.get());
  }

  public ClassDeclarationDtoBuilder fields(Supplier<List<ClassFieldDto>> values) {
    return fields(values.get());
  }

  public ClassDeclarationDtoBuilder constructors(Supplier<List<ConstructorDto>> values) {
    return constructors(values.get());
  }

  @SafeVarargs
  public final ClassDeclarationDtoBuilder generics(
      Consumer<GenericParameterDtoBuilder>... consumers) {
    for (Consumer<GenericParameterDtoBuilder> consumer : consumers) genericParameter(consumer);
    return this;
  }

  @SafeVarargs
  public final ClassDeclarationDtoBuilder fields(Consumer<ClassFieldDtoBuilder>... consumers) {
    for (Consumer<ClassFieldDtoBuilder> consumer : consumers) field(consumer);
    return this;
  }

  @SafeVarargs
  public final ClassDeclarationDtoBuilder constructors(
      Consumer<ConstructorDtoBuilder>... consumers) {
    for (Consumer<ConstructorDtoBuilder> consumer : consumers) constructor(consumer);
    return this;
  }

  public ClassDeclarationDtoBuilder genericParameter(String name, TypeName... bounds) {
    return genericParameter(g -> g.name(name).upperBounds(Arrays.asList(bounds)));
  }

  public ClassDeclarationDtoBuilder genericParameterWithUpperBound(
      String name, Class<?>... bounds) {
    return genericParameter(name, Arrays.stream(bounds).map(TypeName::of).toArray(TypeName[]::new));
  }

  @Override
  protected void applyKindMembers(ClassDeclarationDto result) {
    generics.ifSet(values -> result.getGenerics().addAll(values));
    superType.ifSet(result::setSuperType);
    interfaces.ifSet(values -> result.getInterfaces().addAll(values));
    fields.ifSet(values -> result.getFields().addAll(values));
    constructors.ifSet(values -> result.getConstructors().addAll(values));
    isStatic.ifSet(result::setStatic);
    isFinal.ifSet(result::setFinal);
  }

  public interface With {
    default ClassDeclarationDtoBuilder with() {
      return new ClassDeclarationDtoBuilder((ClassDeclarationDto) this);
    }

    default ClassDeclarationDto with(Consumer<ClassDeclarationDtoBuilder> consumer) {
      ClassDeclarationDtoBuilder builder = with();
      consumer.accept(builder);
      return builder.build();
    }
  }
}

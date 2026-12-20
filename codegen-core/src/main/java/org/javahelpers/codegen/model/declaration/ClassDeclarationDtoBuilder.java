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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.javahelpers.codegen.builders.TrackedValue;
import org.javahelpers.codegen.model.annotation.InterfaceName;
import org.javahelpers.codegen.model.core.ClassFieldDto;
import org.javahelpers.codegen.model.core.ClassFieldDtoBuilder;
import org.javahelpers.codegen.model.method.ConstructorDto;
import org.javahelpers.codegen.model.method.ConstructorDtoBuilder;
import org.javahelpers.codegen.model.type.GenericParameterDto;
import org.javahelpers.codegen.model.type.GenericParameterDtoBuilder;
import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.codegen.model.type.TypeNameGeneric;

/**
 * Builder for {@link ClassDeclarationDto}.
 *
 * <p>Supports generics, a superclass, implemented interfaces, fields, constructors, static nesting
 * and finality, plus shared metadata, methods and nested types. Only nested classes may be static.
 *
 * <p>The examples combine compatible settings and retain distinct objects for mutually exclusive
 * overloads.
 *
 * <h4>Example:</h4>
 *
 * <pre>{@code
 * ClassDeclarationDto personClass =
 *     ClassDeclarationDtoBuilder.create()
 *         .nestedTypes(
 *             List.of(ClassDeclarationDtoBuilder.create().name("PostalAddress").build()))
 *         .annotation(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build())
 *         .nestedAnnotationType(b -> b.name("AddressInfo"))
 *         .conditional(
 *             () -> Boolean.getBoolean("person.publicApi"), b -> b.visibility(AccessModifier.PUBLIC))
 *         .javadoc(JavadocDtoBuilder.create().description("A person.").build())
 *         .method(
 *             MethodDtoBuilder.create()
 *                 .methodName("getName")
 *                 .returnType(String.class)
 *                 .code("return \"Ada Lovelace\";")
 *                 .build())
 *         .name("Person")
 *         .nestedClass(b -> b.name("Address").isStatic(true))
 *         .nestedEnum(
 *             b -> {
 *               b.name("AddressState")
 *                   .constant("READY")
 *                   .constant("NOT_READY");
 *             })
 *         .nestedInterface(b -> b.name("AddressView"))
 *         .nestedRecord(b -> b.name("AddressRecord"))
 *         .nestedType(ClassDeclarationDtoBuilder.create().name("ContactAddress").build())
 *         .packageName("org.example")
 *         .formattingMode(FormattingMode.NONE)
 *         .importStatement(new RegularImport(String.class))
 *         .constructor(ConstructorDtoBuilder.create().visibility(AccessModifier.PUBLIC).build())
 *         .field(ClassFieldDtoBuilder.create().fieldName("name").fieldType(String.class).build())
 *         .genericParameter(
 *             new GenericParameterDto[] {GenericParameterDtoBuilder.create().name("T").build()})
 *         .interfaceType(new InterfaceName("java.io", "Serializable"))
 *         .isFinal(true)
 *         .build();
 * ClassDeclarationDto personNamesClass =
 *     new ClassDeclarationDtoBuilder()
 *         .name("PersonNames")
 *         .annotation(b -> b.annotationType(Deprecated.class))
 *         .conditional(
 *             () -> Boolean.getBoolean("person.publicApi"),
 *             b -> b.visibility(AccessModifier.PUBLIC),
 *             b -> b.visibility(AccessModifier.PACKAGE_PRIVATE))
 *         .javadoc(b -> b.description("A person."))
 *         .method(
 *             b -> {
 *               b.methodName("getName");
 *               b.returnType(String.class).code("return \"Ada Lovelace\";");
 *             })
 *         .importStatic(TypeName.of(java.util.Objects.class), "requireNonNull")
 *         .constructor(b -> b.visibility(AccessModifier.PUBLIC))
 *         .field(
 *             b -> {
 *               b.fieldName("name");
 *               b.fieldType(String.class);
 *             })
 *         .genericParameter(GenericParameterDtoBuilder.create().name("T").build())
 *         .interfaceType(java.io.Serializable.class)
 *         .isFinal()
 *         .nestedClass(b -> b.name("AddressBook").isStatic())
 *         .superType(TypeName.of(ArrayList.class))
 *         .build();
 * ClassDeclarationDto personNamesClassByClass =
 *     new ClassDeclarationDtoBuilder(personClass)
 *         .name("PersonNames")
 *         .annotation(Deprecated.class)
 *         .javadoc("A person.")
 *         .methods(
 *             List.of(
 *                 MethodDtoBuilder.create()
 *                     .methodName("getName")
 *                     .returnType(String.class)
 *                     .code("return \"Ada Lovelace\";")
 *                     .build()))
 *         .visibility(AccessModifier.PUBLIC)
 *         .importStatic(java.util.Objects.class, "requireNonNull")
 *         .constructors(
 *             List.of(ConstructorDtoBuilder.create().visibility(AccessModifier.PUBLIC).build()))
 *         .fields(
 *             List.of(ClassFieldDtoBuilder.create().fieldName("name").fieldType(String.class).build()))
 *         .genericParameter(b -> b.name("T"))
 *         .interfaceType("java.io", "Serializable")
 *         .superType(ArrayList.class)
 *         .build();
 * ClassDeclarationDto personNamesClassByPackageAndName =
 *     ClassDeclarationDtoBuilder.create()
 *         .name("PersonNames")
 *         .annotation("java.lang", "Deprecated")
 *         .javadoc("%s", "A person.")
 *         .methods(
 *             b -> {
 *               b.methodName("getName");
 *               b.returnType(String.class).code("return \"Ada Lovelace\";");
 *             })
 *         .importType(new TypeName("org.example", "Person"))
 *         .constructors(b -> b.visibility(AccessModifier.PUBLIC))
 *         .fields(
 *             b -> {
 *               b.fieldName("name");
 *               b.fieldType(String.class);
 *             })
 *         .genericParameterWithUpperBound("T", Number.class)
 *         .interfaces(List.of(new InterfaceName("java.io", "Serializable")))
 *         .superType("java.util", "ArrayList")
 *         .build();
 * ClassDeclarationDto genericPersonNamesClass =
 *     ClassDeclarationDtoBuilder.create()
 *         .name("PersonNames")
 *         .annotations(
 *             List.of(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build()))
 *         .importType(String.class)
 *         .genericParameterWithUpperBounds("T", TypeName.of(Number.class))
 *         .interfaces(new InterfaceName("java.io", "Serializable"))
 *         .superTypeGeneric(ArrayList.class, String.class)
 *         .build();
 * ClassDeclarationDto genericPersonNamesClassFromConsumer =
 *     ClassDeclarationDtoBuilder.create()
 *         .name("PersonNames")
 *         .annotations(b -> b.annotationType(Deprecated.class))
 *         .imports(Set.of(new RegularImport(String.class)))
 *         .generics(List.of(GenericParameterDtoBuilder.create().name("T").build()))
 *         .superTypeGeneric(TypeName.of(ArrayList.class), TypeName.of(String.class))
 *         .build();
 * ClassDeclarationDto personClassWithImports =
 *     ClassDeclarationDtoBuilder.create()
 *         .name("Person")
 *         .imports(new RegularImport(String.class))
 *         .generics(b -> b.name("T"))
 *         .build();
 * GenerationTargetDto personTarget =
 *     ClassDeclarationDtoBuilder.create()
 *         .name("Person")
 *         .packageName("org.example")
 *         .buildTarget();
 * ClassDeclarationDto updatedPersonClass =
 *     personClass
 *         .with(b -> b.name("PersonProfile"));
 * ClassDeclarationDto revisedPersonClass =
 *     personClass
 *         .with()
 *         .name("PersonSummary")
 *         .javadoc("Describes a person's preferred representation.")
 *         .build();
 * }</pre>
 */
public final class ClassDeclarationDtoBuilder
    extends AbstractTypeDeclarationDtoBuilder<ClassDeclarationDto, ClassDeclarationDtoBuilder> {

  private TrackedValue<List<GenericParameterDto>> generics = unsetValue();

  private TrackedValue<TypeName> superType = unsetValue();

  private TrackedValue<List<InterfaceName>> interfaces = unsetValue();

  private TrackedValue<List<ClassFieldDto>> fields = unsetValue();

  private TrackedValue<List<ConstructorDto>> constructors = unsetValue();

  private TrackedValue<Boolean> isStatic = unsetValue();

  private TrackedValue<Boolean> isFinal = unsetValue();

  /**
   * Creates a new empty builder.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .build();
   * }</pre>
   *
   * @return a new builder
   */
  public static ClassDeclarationDtoBuilder create() {
    return new ClassDeclarationDtoBuilder();
  }

  /**
   * Creates an empty builder; configure required properties before building.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     new ClassDeclarationDtoBuilder()
   *         .name("Person")
   *         .build();
   * }</pre>
   */
  public ClassDeclarationDtoBuilder() {}

  /**
   * Initializes a builder from a DTO, copying collection containers but retaining references to
   * their elements.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto personClass =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .build();
   * ClassDeclarationDto copy =
   *     new ClassDeclarationDtoBuilder(personClass)
   *         .build();
   * }</pre>
   *
   * @param instance the source DTO to copy
   */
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

  /** {@inheritDoc} */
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

  /**
   * Appends one entry to constructors.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .constructor(ConstructorDtoBuilder.create().visibility(AccessModifier.PUBLIC).build())
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public ClassDeclarationDtoBuilder constructor(ConstructorDto value) {
    List<ConstructorDto> values = new ArrayList<>(constructors.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.constructors = changedValue(values);
    return this;
  }

  /**
   * Appends constructors configured by the consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .constructor(b -> b.visibility(AccessModifier.PUBLIC))
   *         .build();
   * }</pre>
   *
   * @param consumer configures the new value
   * @return this builder
   */
  public ClassDeclarationDtoBuilder constructor(Consumer<ConstructorDtoBuilder> consumer) {
    ConstructorDtoBuilder builder = ConstructorDtoBuilder.create();
    consumer.accept(builder);
    return constructor(builder.build());
  }

  /**
   * Replaces constructors, copying the collection container.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .constructors(
   *             List.of(ConstructorDtoBuilder.create().visibility(AccessModifier.PUBLIC).build()))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public ClassDeclarationDtoBuilder constructors(List<ConstructorDto> values) {
    this.constructors = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  /**
   * Appends constructors configured by each consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .constructors(b -> b.visibility(AccessModifier.PUBLIC))
   *         .build();
   * }</pre>
   *
   * @param consumers configure the appended values
   * @return this builder
   */
  @SafeVarargs
  public final ClassDeclarationDtoBuilder constructors(
      Consumer<ConstructorDtoBuilder>... consumers) {
    for (Consumer<ConstructorDtoBuilder> consumer : consumers) {
      constructor(consumer);
    }
    return this;
  }

  /**
   * Appends one entry to fields.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .field(ClassFieldDtoBuilder.create().fieldName("name").fieldType(String.class).build())
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public ClassDeclarationDtoBuilder field(ClassFieldDto value) {
    List<ClassFieldDto> values = new ArrayList<>(fields.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.fields = changedValue(values);
    return this;
  }

  /**
   * Appends fields configured by the consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .field(
   *             b -> {
   *               b.fieldName("name");
   *               b.fieldType(String.class);
   *             })
   *         .build();
   * }</pre>
   *
   * @param consumer configures the new value
   * @return this builder
   */
  public ClassDeclarationDtoBuilder field(Consumer<ClassFieldDtoBuilder> consumer) {
    ClassFieldDtoBuilder builder = ClassFieldDtoBuilder.create();
    consumer.accept(builder);
    return field(builder.build());
  }

  /**
   * Replaces fields, copying the collection container.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .fields(
   *             List.of(ClassFieldDtoBuilder.create().fieldName("name").fieldType(String.class).build()))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public ClassDeclarationDtoBuilder fields(List<ClassFieldDto> values) {
    this.fields = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  /**
   * Appends fields configured by each consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .fields(
   *             b -> {
   *               b.fieldName("name");
   *               b.fieldType(String.class);
   *             })
   *         .build();
   * }</pre>
   *
   * @param consumers configure the appended values
   * @return this builder
   */
  @SafeVarargs
  public final ClassDeclarationDtoBuilder fields(Consumer<ClassFieldDtoBuilder>... consumers) {
    for (Consumer<ClassFieldDtoBuilder> consumer : consumers) {
      field(consumer);
    }
    return this;
  }

  /**
   * Appends each supplied entry to generic parameters.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .genericParameter(
   *             new GenericParameterDto[] {GenericParameterDtoBuilder.create().name("T").build()})
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public ClassDeclarationDtoBuilder genericParameter(GenericParameterDto... values) {
    for (GenericParameterDto value : values) {
      genericParameter(value);
    }
    return this;
  }

  /**
   * Appends one entry to generic parameters.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .genericParameter(GenericParameterDtoBuilder.create().name("T").build())
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public ClassDeclarationDtoBuilder genericParameter(GenericParameterDto value) {
    List<GenericParameterDto> values = new ArrayList<>(generics.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.generics = changedValue(values);
    return this;
  }

  /**
   * Appends generic parameters configured by the consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .genericParameter(b -> b.name("T"))
   *         .build();
   * }</pre>
   *
   * @param consumer configures the new value
   * @return this builder
   */
  public ClassDeclarationDtoBuilder genericParameter(
      Consumer<GenericParameterDtoBuilder> consumer) {
    GenericParameterDtoBuilder builder = GenericParameterDtoBuilder.create();
    consumer.accept(builder);
    return genericParameter(builder.build());
  }

  /**
   * Appends a named generic parameter with class upper bounds.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .genericParameterWithUpperBound("T", Number.class)
   *         .build();
   * }</pre>
   *
   * @param name the simple name
   * @param bounds the upper bounds
   * @return this builder
   */
  public ClassDeclarationDtoBuilder genericParameterWithUpperBound(
      String name, Class<?>... bounds) {
    return genericParameterWithUpperBounds(
        name, Arrays.stream(bounds).map(TypeName::of).toArray(TypeName[]::new));
  }

  /**
   * Appends a named generic parameter with zero or more upper bounds. Passing just the name creates
   * an unbounded parameter.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .genericParameterWithUpperBounds("T", TypeName.of(Number.class))
   *         .build();
   * }</pre>
   *
   * @param name the simple name
   * @param bounds the upper bounds
   * @return this builder
   */
  public ClassDeclarationDtoBuilder genericParameterWithUpperBounds(
      String name, TypeName... bounds) {
    return genericParameter(g -> g.name(name).upperBounds(Arrays.asList(bounds)));
  }

  /**
   * Replaces generic parameters, copying the collection container.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .generics(List.of(GenericParameterDtoBuilder.create().name("T").build()))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public ClassDeclarationDtoBuilder generics(List<GenericParameterDto> values) {
    this.generics = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  /**
   * Appends generic parameters configured by each consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .generics(b -> b.name("T"))
   *         .build();
   * }</pre>
   *
   * @param consumers configure the appended values
   * @return this builder
   */
  @SafeVarargs
  public final ClassDeclarationDtoBuilder generics(
      Consumer<GenericParameterDtoBuilder>... consumers) {
    for (Consumer<GenericParameterDtoBuilder> consumer : consumers) {
      genericParameter(consumer);
    }
    return this;
  }

  /**
   * Appends one entry to implemented interfaces.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .interfaceType(new InterfaceName("java.io", "Serializable"))
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public ClassDeclarationDtoBuilder interfaceType(InterfaceName value) {
    List<InterfaceName> values = new ArrayList<>(interfaces.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.interfaces = changedValue(values);
    return this;
  }

  /**
   * Appends an interface identified by its Java class.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .interfaceType(java.io.Serializable.class)
   *         .build();
   * }</pre>
   *
   * @param type the Java type
   * @return this builder
   */
  public ClassDeclarationDtoBuilder interfaceType(Class<?> type) {
    return interfaceType(new InterfaceName(type.getPackageName(), type.getSimpleName()));
  }

  /**
   * Appends an interface identified by its package and simple name.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .interfaceType("java.io", "Serializable")
   *         .build();
   * }</pre>
   *
   * @param packageName the package name
   * @param simpleName the simple interface name
   * @return this builder
   */
  public ClassDeclarationDtoBuilder interfaceType(String packageName, String simpleName) {
    return interfaceType(new InterfaceName(packageName, simpleName));
  }

  /**
   * Replaces implemented interfaces, copying the collection container.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .interfaces(List.of(new InterfaceName("java.io", "Serializable")))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public ClassDeclarationDtoBuilder interfaces(List<InterfaceName> values) {
    this.interfaces = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  /**
   * Replaces implemented interfaces, removing duplicates in encounter order.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .interfaces(new InterfaceName("java.io", "Serializable"))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public ClassDeclarationDtoBuilder interfaces(InterfaceName... values) {
    return interfaces(new ArrayList<>(new LinkedHashSet<>(Arrays.asList(values))));
  }

  /**
   * Sets whether the class is final.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .isFinal(true)
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public ClassDeclarationDtoBuilder isFinal(boolean value) {
    this.isFinal = changedValue(value);
    return this;
  }

  /**
   * Sets whether the class is final.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .isFinal()
   *         .build();
   * }</pre>
   *
   * @return this builder
   */
  public ClassDeclarationDtoBuilder isFinal() {
    return isFinal(true);
  }

  /**
   * Sets whether the class is static; only nested classes may be static.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .nestedClass(b -> b.name("Address").isStatic(true))
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public ClassDeclarationDtoBuilder isStatic(boolean value) {
    this.isStatic = changedValue(value);
    return this;
  }

  /**
   * Sets whether the class is static; only nested classes may be static.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .nestedClass(b -> b.name("Address").isStatic())
   *         .build();
   * }</pre>
   *
   * @return this builder
   */
  public ClassDeclarationDtoBuilder isStatic() {
    return isStatic(true);
  }

  /** {@inheritDoc} */
  @Override
  protected ClassDeclarationDto newDeclaration() {
    return new ClassDeclarationDto();
  }

  /** {@inheritDoc} */
  @Override
  protected ClassDeclarationDtoBuilder self() {
    return this;
  }

  /**
   * Sets the superclass.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("PersonNames")
   *         .superType(TypeName.of(ArrayList.class))
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public ClassDeclarationDtoBuilder superType(TypeName value) {
    this.superType = changedValue(value);
    return this;
  }

  /**
   * Sets the superclass.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("PersonNames")
   *         .superType(ArrayList.class)
   *         .build();
   * }</pre>
   *
   * @param type the Java type
   * @return this builder
   */
  public ClassDeclarationDtoBuilder superType(Class<?> type) {
    return superType(TypeName.of(type));
  }

  /**
   * Sets the superclass.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("PersonNames")
   *         .superType("java.util", "ArrayList")
   *         .build();
   * }</pre>
   *
   * @param packageName the package name
   * @param name the simple name
   * @return this builder
   */
  public ClassDeclarationDtoBuilder superType(String packageName, String name) {
    return superType(new TypeName(packageName, name));
  }

  /**
   * Sets a parameterized superclass from its raw type and type arguments.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("PersonNames")
   *         .superTypeGeneric(ArrayList.class, String.class)
   *         .build();
   * }</pre>
   *
   * @param outerType the raw superclass type
   * @param arguments the type or constructor arguments
   * @return this builder
   */
  public ClassDeclarationDtoBuilder superTypeGeneric(Class<?> outerType, Class<?>... arguments) {
    return superType(TypeNameGeneric.of(outerType, arguments));
  }

  /**
   * Sets a parameterized superclass from its raw type and type arguments.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("PersonNames")
   *         .superTypeGeneric(TypeName.of(ArrayList.class), TypeName.of(String.class))
   *         .build();
   * }</pre>
   *
   * @param outerType the raw superclass type
   * @param arguments the type or constructor arguments
   * @return this builder
   */
  public ClassDeclarationDtoBuilder superTypeGeneric(TypeName outerType, TypeName... arguments) {
    return superType(TypeNameGeneric.of(outerType, arguments));
  }

  @Override
  /** {@inheritDoc} */
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ClassDeclarationDtoBuilder that = (ClassDeclarationDtoBuilder) o;
    return new EqualsBuilder()
        .appendSuper(super.equals(o))
        .append(generics, that.generics)
        .append(superType, that.superType)
        .append(interfaces, that.interfaces)
        .append(fields, that.fields)
        .append(constructors, that.constructors)
        .append(isStatic, that.isStatic)
        .append(isFinal, that.isFinal)
        .isEquals();
  }

  @Override
  /** {@inheritDoc} */
  public int hashCode() {
    return new HashCodeBuilder(17, 37)
        .appendSuper(super.hashCode())
        .append(generics)
        .append(superType)
        .append(interfaces)
        .append(fields)
        .append(constructors)
        .append(isStatic)
        .append(isFinal)
        .toHashCode();
  }

  /**
   * Returns a diagnostic representation of the tracked builder state using the default
   * ToStringBuilder style.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * String description =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .toString();
   * }</pre>
   *
   * @return the diagnostic representation
   */
  @Override
  public String toString() {
    return new ToStringBuilder(this)
        .appendSuper(super.toString())
        .append("generics", generics)
        .append("superType", superType)
        .append("interfaces", interfaces)
        .append("fields", fields)
        .append("constructors", constructors)
        .append("isStatic", isStatic)
        .append("isFinal", isFinal)
        .toString();
  }

  /**
   * Copy helpers for DTO instances implementing this interface.
   *
   * <h2>Example:</h2>
   *
   * <pre>{@code
   * ClassDeclarationDto personClass =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .build();
   * ClassDeclarationDto updated =
   *     personClass
   *         .with(b -> b.name("PersonProfile"));
   * }</pre>
   */
  public interface With {
    /**
     * Creates a builder initialized from this DTO; collection containers are copied, not their
     * elements.
     *
     * <h4>Example:</h4>
     *
     * <pre>{@code
     * ClassDeclarationDto personClass =
     *     ClassDeclarationDtoBuilder.create()
     *         .name("Person")
     *         .build();
     * ClassDeclarationDto edited =
     *     personClass
     *         .with()
     *         .name("PersonProfile")
     *         .javadoc("Describes a person's preferred representation.")
     *         .build();
     * }</pre>
     *
     * @return a new builder
     */
    default ClassDeclarationDtoBuilder with() {
      return new ClassDeclarationDtoBuilder((ClassDeclarationDto) this);
    }

    /**
     * Builds a modified copy using a builder initialized from this DTO.
     *
     * <h4>Example:</h4>
     *
     * <pre>{@code
     * ClassDeclarationDto personClass =
     *     ClassDeclarationDtoBuilder.create()
     *         .name("Person")
     *         .build();
     * ClassDeclarationDto updated =
     *     personClass
     *         .with(b -> b.name("PersonProfile"));
     * }</pre>
     *
     * @param consumer configures the new value
     * @return the newly built DTO
     */
    default ClassDeclarationDto with(Consumer<ClassDeclarationDtoBuilder> consumer) {
      ClassDeclarationDtoBuilder builder = with();
      consumer.accept(builder);
      return builder.build();
    }
  }
}

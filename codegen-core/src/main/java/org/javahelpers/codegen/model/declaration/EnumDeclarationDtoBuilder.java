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
import org.javahelpers.codegen.model.expression.ValueExpression;
import org.javahelpers.codegen.model.method.ConstructorDto;
import org.javahelpers.codegen.model.method.ConstructorDtoBuilder;
import org.javahelpers.codegen.model.type.EnumConstantDto;
import org.javahelpers.codegen.model.type.EnumConstantDtoBuilder;

/**
 * Builder for {@link EnumDeclarationDto}.
 *
 * <p>Supports constants, implemented interfaces, fields and constructors, plus shared metadata,
 * methods and nested types. Enums have neither generics nor an explicit superclass.
 *
 * <p>The examples combine compatible settings and retain distinct objects for mutually exclusive
 * overloads.
 *
 * <h4>Example:</h4>
 *
 * <pre>{@code
 * EnumConstantDto ready = new EnumConstantDto();
 * ready.setName("READY");
 * EnumConstantDto notReady = new EnumConstantDto();
 * notReady.setName("NOT_READY");
 * EnumDeclarationDto personState =
 *     EnumDeclarationDtoBuilder.create()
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
 *         .name("PersonState")
 *         .nestedClass(b -> b.name("Address"))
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
 *         .constant(ready)
 *         .constant("NOT_READY")
 *         .constructor(ConstructorDtoBuilder.create().visibility(AccessModifier.PRIVATE).build())
 *         .field(ClassFieldDtoBuilder.create().fieldName("name").fieldType(String.class).build())
 *         .interfaceType(new InterfaceName("java.io", "Serializable"))
 *         .build();
 * EnumDeclarationDto personStateFromConsumer =
 *     new EnumDeclarationDtoBuilder()
 *         .name("PersonState")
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
 *         .constant("READY")
 *         .constant("NOT_READY")
 *         .constructor(b -> b.visibility(AccessModifier.PRIVATE))
 *         .field(
 *             b -> {
 *               b.fieldName("name");
 *               b.fieldType(String.class);
 *             })
 *         .interfaceType(java.io.Serializable.class)
 *         .build();
 * EnumDeclarationDto personStateByClass =
 *     new EnumDeclarationDtoBuilder()
 *         .name("PersonState")
 *         .constructor(
 *             b ->
 *                 b.visibility(AccessModifier.PRIVATE)
 *                     .parameter(Integer.class, "code")
 *                     .code("this.code = code;"))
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
 *         .constant("READY", "1")
 *         .constant("NOT_READY", "0")
 *         .fields(
 *             List.of(
 *                 ClassFieldDtoBuilder.create()
 *                     .fieldName("code")
 *                     .fieldType(Integer.class)
 *                     .isFinal()
 *                     .build()))
 *         .interfaceType("java.io", "Serializable")
 *         .build();
 * EnumDeclarationDto personStateByPackageAndName =
 *     EnumDeclarationDtoBuilder.create()
 *         .name("PersonState")
 *         .constructor(
 *             b ->
 *                 b.visibility(AccessModifier.PRIVATE)
 *                     .parameter(Integer.class, "code")
 *                     .code("this.code = code;"))
 *         .annotation("java.lang", "Deprecated")
 *         .javadoc("%s", "A person.")
 *         .methods(
 *             b -> {
 *               b.methodName("getName");
 *               b.returnType(String.class).code("return \"Ada Lovelace\";");
 *             })
 *         .importType(new TypeName("org.example", "Person"))
 *         .constant("READY", new ValueExpression("1", ValueExpression.Kind.RAW))
 *         .constant("NOT_READY", new ValueExpression("0", ValueExpression.Kind.RAW))
 *         .fields(
 *             b -> {
 *               b.fieldName("code");
 *               b.fieldType(Integer.class).isFinal();
 *             })
 *         .interfaces(List.of(new InterfaceName("java.io", "Serializable")))
 *         .build();
 * EnumDeclarationDto personStateWithAnnotations =
 *     EnumDeclarationDtoBuilder.create()
 *         .name("PersonState")
 *         .annotations(
 *             List.of(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build()))
 *         .importType(String.class)
 *         .constants(List.of(ready, notReady))
 *         .constructors(
 *             List.of(ConstructorDtoBuilder.create().visibility(AccessModifier.PRIVATE).build()))
 *         .interfaces(new InterfaceName("java.io", "Serializable"))
 *         .build();
 * EnumDeclarationDto personStateWithImports =
 *     EnumDeclarationDtoBuilder.create()
 *         .name("PersonState")
 *         .constant("READY")
 *         .constant("NOT_READY")
 *         .annotations(b -> b.annotationType(Deprecated.class))
 *         .imports(Set.of(new RegularImport(String.class)))
 *         .constructors(b -> b.visibility(AccessModifier.PRIVATE))
 *         .build();
 * EnumDeclarationDto personStateWithImportsFromImport =
 *     new EnumDeclarationDtoBuilder(personState)
 *         .name("PersonStateCopy")
 *         .imports(new RegularImport(String.class))
 *         .build();
 * GenerationTargetDto personTarget =
 *     EnumDeclarationDtoBuilder.create()
 *         .name("PersonState")
 *         .constant("READY")
 *         .constant("NOT_READY")
 *         .packageName("org.example")
 *         .buildTarget();
 * EnumDeclarationDto updatedPersonState =
 *     personState
 *         .with(b -> b.name("PersonStatus"));
 * EnumDeclarationDto revisedPersonState =
 *     personState
 *         .with()
 *         .name("PersonLifecycle")
 *         .javadoc("Describes a person's preferred representation.")
 *         .build();
 * }</pre>
 */
public final class EnumDeclarationDtoBuilder
    extends AbstractTypeDeclarationDtoBuilder<EnumDeclarationDto, EnumDeclarationDtoBuilder> {

  private TrackedValue<List<EnumConstantDto>> constants = unsetValue();

  private TrackedValue<List<InterfaceName>> interfaces = unsetValue();

  private TrackedValue<List<ClassFieldDto>> fields = unsetValue();

  private TrackedValue<List<ConstructorDto>> constructors = unsetValue();

  /**
   * Creates a new empty builder.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumDeclarationDto result =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .constant("READY")
   *         .constant("NOT_READY")
   *         .build();
   * }</pre>
   *
   * @return a new builder
   */
  public static EnumDeclarationDtoBuilder create() {
    return new EnumDeclarationDtoBuilder();
  }

  /**
   * Creates an empty builder; configure required properties before building.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumDeclarationDto result =
   *     new EnumDeclarationDtoBuilder()
   *         .name("PersonState")
   *         .constant("READY")
   *         .constant("NOT_READY")
   *         .build();
   * }</pre>
   */
  public EnumDeclarationDtoBuilder() {}

  /**
   * Initializes a builder from a DTO, copying collection containers but retaining references to
   * their elements.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumDeclarationDto personState =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .constant("READY")
   *         .constant("NOT_READY")
   *         .build();
   * EnumDeclarationDto copy =
   *     new EnumDeclarationDtoBuilder(personState)
   *         .build();
   * }</pre>
   *
   * @param instance the source DTO to copy
   */
  public EnumDeclarationDtoBuilder(EnumDeclarationDto instance) {
    super(instance);
    this.constants = initialValue(new ArrayList<>(instance.getConstants()));
    this.interfaces = initialValue(new ArrayList<>(instance.getInterfaces()));
    this.fields = initialValue(new ArrayList<>(instance.getFields()));
    this.constructors = initialValue(new ArrayList<>(instance.getConstructors()));
  }

  /** {@inheritDoc} */
  @Override
  protected void applyKindMembers(EnumDeclarationDto result) {
    constants.ifSet(values -> result.getConstants().addAll(values));
    interfaces.ifSet(values -> result.getInterfaces().addAll(values));
    fields.ifSet(values -> result.getFields().addAll(values));
    constructors.ifSet(values -> result.getConstructors().addAll(values));
  }

  /**
   * Appends one entry to enum constants.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumConstantDto ready = new EnumConstantDto();
   * ready.setName("READY");
   * EnumDeclarationDto result =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .constant(ready)
   *         .constant("NOT_READY")
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public EnumDeclarationDtoBuilder constant(EnumConstantDto value) {
    List<EnumConstantDto> values = new ArrayList<>(constants.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.constants = changedValue(values);
    return this;
  }

  /**
   * Appends an enum constant without constructor arguments.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumDeclarationDto result =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .constant("READY")
   *         .constant("NOT_READY")
   *         .build();
   * }</pre>
   *
   * @param name the simple name
   * @return this builder
   */
  public EnumDeclarationDtoBuilder constant(String name) {
    EnumConstantDto value = new EnumConstantDto();
    value.setName(name);
    return constant(value);
  }

  /**
   * Appends an enum constant with raw Java constructor argument expressions.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumDeclarationDto result =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .field(b -> b.fieldName("code").fieldType(Integer.class).isFinal())
   *         .constructor(
   *             b ->
   *                 b.visibility(AccessModifier.PRIVATE)
   *                     .parameter(Integer.class, "code")
   *                     .code("this.code = code;"))
   *         .constant("READY", "1")
   *         .constant("NOT_READY", "0")
   *         .build();
   * }</pre>
   *
   * @param name the simple name
   * @param arguments the type or constructor arguments
   * @return this builder
   */
  public EnumDeclarationDtoBuilder constant(String name, String... arguments) {
    EnumConstantDto value = new EnumConstantDto();
    value.setName(name);
    for (String argument : arguments) {
      value.addArgument(argument);
    }
    return constant(value);
  }

  /**
   * Appends an enum constant with structured constructor argument expressions.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumDeclarationDto result =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .field(b -> b.fieldName("code").fieldType(Integer.class).isFinal())
   *         .constructor(
   *             b ->
   *                 b.visibility(AccessModifier.PRIVATE)
   *                     .parameter(Integer.class, "code")
   *                     .code("this.code = code;"))
   *         .constant("READY", new ValueExpression("1", ValueExpression.Kind.RAW))
   *         .constant("NOT_READY", new ValueExpression("0", ValueExpression.Kind.RAW))
   *         .build();
   * }</pre>
   *
   * @param name the simple name
   * @param arguments the type or constructor arguments
   * @return this builder
   */
  public EnumDeclarationDtoBuilder constant(String name, ValueExpression... arguments) {
    EnumConstantDto value = new EnumConstantDto();
    value.setName(name);
    for (ValueExpression argument : arguments) {
      value.addArgument(argument);
    }
    return constant(value);
  }

  /**
   * Appends an enum constant with constructor arguments and an optional constant-specific class
   * body, configured in a consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumDeclarationDtoBuilder.create().name("Speed").constant(c -> c.name("FAST").argument("100").method(m -> m.methodName("speed")));
   * }</pre>
   *
   * @param consumer consumer of the constant builder
   * @return this builder
   */
  public EnumDeclarationDtoBuilder constant(Consumer<EnumConstantDtoBuilder> consumer) {
    EnumConstantDtoBuilder builder = EnumConstantDtoBuilder.create();
    consumer.accept(builder);
    return constant(builder.build());
  }

  /**
   * Replaces enum constants, copying the collection container.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumConstantDto ready = new EnumConstantDto();
   * ready.setName("READY");
   * EnumConstantDto notReady = new EnumConstantDto();
   * notReady.setName("NOT_READY");
   * EnumDeclarationDto result =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .constants(List.of(ready, notReady))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public EnumDeclarationDtoBuilder constants(List<EnumConstantDto> values) {
    this.constants = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  /**
   * Appends one entry to constructors.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumDeclarationDto result =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .constant("READY")
   *         .constant("NOT_READY")
   *         .constructor(ConstructorDtoBuilder.create().visibility(AccessModifier.PRIVATE).build())
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public EnumDeclarationDtoBuilder constructor(ConstructorDto value) {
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
   * EnumDeclarationDto result =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .constant("READY")
   *         .constant("NOT_READY")
   *         .constructor(b -> b.visibility(AccessModifier.PRIVATE))
   *         .build();
   * }</pre>
   *
   * @param consumer configures the new value
   * @return this builder
   */
  public EnumDeclarationDtoBuilder constructor(Consumer<ConstructorDtoBuilder> consumer) {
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
   * EnumDeclarationDto result =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .constant("READY")
   *         .constant("NOT_READY")
   *         .constructors(
   *             List.of(ConstructorDtoBuilder.create().visibility(AccessModifier.PRIVATE).build()))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public EnumDeclarationDtoBuilder constructors(List<ConstructorDto> values) {
    this.constructors = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  /**
   * Appends constructors configured by each consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumDeclarationDto result =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .constant("READY")
   *         .constant("NOT_READY")
   *         .constructors(b -> b.visibility(AccessModifier.PRIVATE))
   *         .build();
   * }</pre>
   *
   * @param consumers configure the appended values
   * @return this builder
   */
  @SafeVarargs
  public final EnumDeclarationDtoBuilder constructors(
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
   * EnumDeclarationDto result =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .constant("READY")
   *         .constant("NOT_READY")
   *         .field(ClassFieldDtoBuilder.create().fieldName("name").fieldType(String.class).build())
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public EnumDeclarationDtoBuilder field(ClassFieldDto value) {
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
   * EnumDeclarationDto result =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .constant("READY")
   *         .constant("NOT_READY")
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
  public EnumDeclarationDtoBuilder field(Consumer<ClassFieldDtoBuilder> consumer) {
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
   * EnumDeclarationDto result =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .constant("READY")
   *         .constant("NOT_READY")
   *         .fields(
   *             List.of(ClassFieldDtoBuilder.create().fieldName("name").fieldType(String.class).build()))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public EnumDeclarationDtoBuilder fields(List<ClassFieldDto> values) {
    this.fields = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  /**
   * Appends fields configured by each consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumDeclarationDto result =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .constant("READY")
   *         .constant("NOT_READY")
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
  public final EnumDeclarationDtoBuilder fields(Consumer<ClassFieldDtoBuilder>... consumers) {
    for (Consumer<ClassFieldDtoBuilder> consumer : consumers) {
      field(consumer);
    }
    return this;
  }

  /**
   * Appends one entry to implemented interfaces.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumDeclarationDto result =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .constant("READY")
   *         .constant("NOT_READY")
   *         .interfaceType(new InterfaceName("java.io", "Serializable"))
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public EnumDeclarationDtoBuilder interfaceType(InterfaceName value) {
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
   * EnumDeclarationDto result =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .constant("READY")
   *         .constant("NOT_READY")
   *         .interfaceType(java.io.Serializable.class)
   *         .build();
   * }</pre>
   *
   * @param type the Java type
   * @return this builder
   */
  public EnumDeclarationDtoBuilder interfaceType(Class<?> type) {
    return interfaceType(new InterfaceName(type.getPackageName(), type.getSimpleName()));
  }

  /**
   * Appends an interface identified by its package and simple name.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumDeclarationDto result =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .constant("READY")
   *         .constant("NOT_READY")
   *         .interfaceType("java.io", "Serializable")
   *         .build();
   * }</pre>
   *
   * @param packageName the package name
   * @param simpleName the simple interface name
   * @return this builder
   */
  public EnumDeclarationDtoBuilder interfaceType(String packageName, String simpleName) {
    return interfaceType(new InterfaceName(packageName, simpleName));
  }

  /**
   * Replaces implemented interfaces, copying the collection container.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumDeclarationDto result =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .constant("READY")
   *         .constant("NOT_READY")
   *         .interfaces(List.of(new InterfaceName("java.io", "Serializable")))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public EnumDeclarationDtoBuilder interfaces(List<InterfaceName> values) {
    this.interfaces = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  /**
   * Replaces implemented interfaces, removing duplicates in encounter order.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumDeclarationDto result =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .constant("READY")
   *         .constant("NOT_READY")
   *         .interfaces(new InterfaceName("java.io", "Serializable"))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public EnumDeclarationDtoBuilder interfaces(InterfaceName... values) {
    return interfaces(new ArrayList<>(new LinkedHashSet<>(Arrays.asList(values))));
  }

  /** {@inheritDoc} */
  @Override
  protected EnumDeclarationDto newDeclaration() {
    return new EnumDeclarationDto();
  }

  /** {@inheritDoc} */
  @Override
  protected EnumDeclarationDtoBuilder self() {
    return this;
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
    EnumDeclarationDtoBuilder that = (EnumDeclarationDtoBuilder) o;
    return new EqualsBuilder()
        .appendSuper(super.equals(o))
        .append(constants, that.constants)
        .append(interfaces, that.interfaces)
        .append(fields, that.fields)
        .append(constructors, that.constructors)
        .isEquals();
  }

  @Override
  /** {@inheritDoc} */
  public int hashCode() {
    return new HashCodeBuilder(17, 37)
        .appendSuper(super.hashCode())
        .append(constants)
        .append(interfaces)
        .append(fields)
        .append(constructors)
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
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .constant("READY")
   *         .constant("NOT_READY")
   *         .toString();
   * }</pre>
   *
   * @return the diagnostic representation
   */
  @Override
  public String toString() {
    return new ToStringBuilder(this)
        .appendSuper(super.toString())
        .append("constants", constants)
        .append("interfaces", interfaces)
        .append("fields", fields)
        .append("constructors", constructors)
        .toString();
  }

  /**
   * Copy helpers for DTO instances implementing this interface.
   *
   * <h2>Example:</h2>
   *
   * <pre>{@code
   * EnumDeclarationDto personState =
   *     EnumDeclarationDtoBuilder.create()
   *         .name("PersonState")
   *         .constant("READY")
   *         .constant("NOT_READY")
   *         .build();
   * EnumDeclarationDto updated =
   *     personState
   *         .with(b -> b.name("PersonStatus"));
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
     * EnumDeclarationDto personState =
     *     EnumDeclarationDtoBuilder.create()
     *         .name("PersonState")
     *         .constant("READY")
     *         .constant("NOT_READY")
     *         .build();
     * EnumDeclarationDto edited =
     *     personState
     *         .with()
     *         .name("PersonStatus")
     *         .javadoc("Describes a person's preferred representation.")
     *         .build();
     * }</pre>
     *
     * @return a new builder
     */
    default EnumDeclarationDtoBuilder with() {
      return new EnumDeclarationDtoBuilder((EnumDeclarationDto) this);
    }

    /**
     * Builds a modified copy using a builder initialized from this DTO.
     *
     * <h4>Example:</h4>
     *
     * <pre>{@code
     * EnumDeclarationDto personState =
     *     EnumDeclarationDtoBuilder.create()
     *         .name("PersonState")
     *         .constant("READY")
     *         .constant("NOT_READY")
     *         .build();
     * EnumDeclarationDto updated =
     *     personState
     *         .with(b -> b.name("PersonStatus"));
     * }</pre>
     *
     * @param consumer configures the new value
     * @return the newly built DTO
     */
    default EnumDeclarationDto with(Consumer<EnumDeclarationDtoBuilder> consumer) {
      EnumDeclarationDtoBuilder builder = with();
      consumer.accept(builder);
      return builder.build();
    }
  }
}

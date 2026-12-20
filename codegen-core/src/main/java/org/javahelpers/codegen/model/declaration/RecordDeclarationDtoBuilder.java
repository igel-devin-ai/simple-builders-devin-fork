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

/**
 * Builder for {@link RecordDeclarationDto}.
 *
 * <p>Supports generics, components, implemented interfaces, constructors (including compact
 * constructors) and static fields, plus shared metadata, methods and nested types. Backends check
 * support for individual features separately.
 *
 * <p>The example builds independent alternatives so each overload keeps its own result. Each chain
 * retains its result rather than overwriting an earlier choice.
 *
 * <h4>Example:</h4>
 *
 * <pre>{@code
 * RecordDeclarationDto result =
 *     RecordDeclarationDtoBuilder.create()
 *         .name("PersonRecord")
 *         .build();
 * RecordDeclarationDto alternative1 =
 *     RecordDeclarationDtoBuilder.create()
 *         .name("PersonRecord")
 *         .annotation(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build())
 *         .nestedAnnotationType(b -> b.name("PersonInfo"))
 *         .conditional(
 *             () -> Boolean.getBoolean("person.publicApi"), b -> b.visibility(AccessModifier.PUBLIC))
 *         .javadoc(JavadocDtoBuilder.create().description("An immutable person.").build())
 *         .method(
 *             MethodDtoBuilder.create()
 *                 .methodName("getName")
 *                 .returnType(String.class)
 *                 .code("return \"Ada Lovelace\";")
 *                 .build())
 *         .packageName("org.example")
 *         .formattingMode(FormattingMode.NONE)
 *         .importStatement(new RegularImport(String.class))
 *         .component(
 *             ClassFieldDtoBuilder.create().fieldName("name").fieldType(String.class).build())
 *         .genericParameter(
 *             new GenericParameterDto[] {GenericParameterDtoBuilder.create().name("T").build()})
 *         .interfaceType(new InterfaceName("java.io", "Serializable"))
 *         .staticField(
 *             ClassFieldDtoBuilder.create()
 *                 .fieldName("DEFAULT_NAME")
 *                 .fieldType(String.class)
 *                 .isStatic()
 *                 .isFinal()
 *                 .literalInitializer("\"Unknown\"")
 *                 .build())
 *         .build();
 * RecordDeclarationDto alternative2 =
 *     RecordDeclarationDtoBuilder.create()
 *         .name("PersonRecord")
 *         .annotation(b -> b.annotationType(Deprecated.class))
 *         .conditional(
 *             () -> Boolean.getBoolean("person.publicApi"),
 *             b -> b.visibility(AccessModifier.PUBLIC),
 *             b -> b.visibility(AccessModifier.PACKAGE_PRIVATE))
 *         .javadoc(b -> b.description("An immutable person."))
 *         .method(
 *             b -> {
 *               b.methodName("getName");
 *               b.returnType(String.class).code("return \"Ada Lovelace\";");
 *             })
 *         .nestedClass(b -> b.name("Address"))
 *         .importStatic(TypeName.of(java.util.Objects.class), "requireNonNull")
 *         .component(
 *             b -> {
 *               b.fieldName("name");
 *               b.fieldType(String.class);
 *             })
 *         .genericParameter(GenericParameterDtoBuilder.create().name("T").build())
 *         .interfaceType(java.io.Serializable.class)
 *         .staticField(
 *             b -> {
 *               b.fieldName("DEFAULT_NAME");
 *               b.fieldType(String.class).isStatic().isFinal().literalInitializer("\"Unknown\"");
 *             })
 *         .build();
 * RecordDeclarationDto alternative3 =
 *     RecordDeclarationDtoBuilder.create()
 *         .name("PersonRecord")
 *         .annotation(Deprecated.class)
 *         .javadoc("An immutable person.")
 *         .methods(
 *             List.of(
 *                 MethodDtoBuilder.create()
 *                     .methodName("getName")
 *                     .returnType(String.class)
 *                     .code("return \"Ada Lovelace\";")
 *                     .build()))
 *         .nestedEnum(
 *             b -> {
 *               b.name("PersonState");
 *               b.constant("READY");
 *             })
 *         .visibility(AccessModifier.PUBLIC)
 *         .importStatic(java.util.Objects.class, "requireNonNull")
 *         .components(
 *             List.of(ClassFieldDtoBuilder.create().fieldName("name").fieldType(String.class).build()))
 *         .genericParameter(b -> b.name("T"))
 *         .interfaceType("java.io", "Serializable")
 *         .staticFields(
 *             List.of(
 *                 ClassFieldDtoBuilder.create()
 *                     .fieldName("DEFAULT_NAME")
 *                     .fieldType(String.class)
 *                     .isStatic()
 *                     .isFinal()
 *                     .literalInitializer("\"Unknown\"")
 *                     .build()))
 *         .build();
 * RecordDeclarationDto alternative4 =
 *     RecordDeclarationDtoBuilder.create()
 *         .name("PersonRecord")
 *         .annotation("java.lang", "Deprecated")
 *         .javadoc("%s", "An immutable person.")
 *         .methods(
 *             b -> {
 *               b.methodName("getName");
 *               b.returnType(String.class).code("return \"Ada Lovelace\";");
 *             })
 *         .nestedInterface(b -> b.name("PersonView"))
 *         .importType(new TypeName("org.example", "Person"))
 *         .components(
 *             b -> {
 *               b.fieldName("name");
 *               b.fieldType(String.class);
 *             })
 *         .genericParameterWithUpperBound("T", Number.class)
 *         .interfaces(List.of(new InterfaceName("java.io", "Serializable")))
 *         .staticFields(
 *             b -> {
 *               b.fieldName("DEFAULT_NAME");
 *               b.fieldType(String.class).isStatic().isFinal().literalInitializer("\"Unknown\"");
 *             })
 *         .build();
 * RecordDeclarationDto alternative5 =
 *     RecordDeclarationDtoBuilder.create()
 *         .name("PersonRecord")
 *         .annotations(
 *             List.of(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build()))
 *         .nestedRecord(b -> b.name("PersonRecord"))
 *         .importType(String.class)
 *         .constructor(ConstructorDtoBuilder.create().visibility(AccessModifier.PUBLIC).build())
 *         .genericParameterWithUpperBounds("T", TypeName.of(Number.class))
 *         .interfaces(new InterfaceName("java.io", "Serializable"))
 *         .build();
 * RecordDeclarationDto alternative6 =
 *     RecordDeclarationDtoBuilder.create()
 *         .name("PersonRecord")
 *         .annotations(b -> b.annotationType(Deprecated.class))
 *         .nestedType(ClassDeclarationDtoBuilder.create().name("Address").build())
 *         .imports(Set.of(new RegularImport(String.class)))
 *         .constructor(b -> b.visibility(AccessModifier.PUBLIC))
 *         .generics(List.of(GenericParameterDtoBuilder.create().name("T").build()))
 *         .build();
 * RecordDeclarationDto alternative7 =
 *     RecordDeclarationDtoBuilder.create()
 *         .name("PersonRecord")
 *         .nestedTypes(List.of(ClassDeclarationDtoBuilder.create().name("Address").build()))
 *         .imports(new RegularImport(String.class))
 *         .constructors(
 *             List.of(ConstructorDtoBuilder.create().visibility(AccessModifier.PUBLIC).build()))
 *         .generics(b -> b.name("T"))
 *         .build();
 * RecordDeclarationDto alternative8 =
 *     RecordDeclarationDtoBuilder.create()
 *         .name("PersonRecord")
 *         .constructors(b -> b.visibility(AccessModifier.PUBLIC))
 *         .build();
 * RecordDeclarationDto fresh =
 *     new RecordDeclarationDtoBuilder()
 *         .name("PersonRecord")
 *         .build();
 * RecordDeclarationDto copy =
 *     new RecordDeclarationDtoBuilder(result)
 *         .build();
 * GenerationTargetDto target =
 *     RecordDeclarationDtoBuilder.create()
 *         .name("PersonRecord")
 *         .packageName("org.example")
 *         .buildTarget();
 * RecordDeclarationDto updated =
 *     result
 *         .with(b -> b.name("PersonSnapshot"));
 * RecordDeclarationDto edited =
 *     result
 *         .with()
 *         .name("PersonSnapshot")
 *         .build();
 * }</pre>
 */
public final class RecordDeclarationDtoBuilder
    extends AbstractTypeDeclarationDtoBuilder<RecordDeclarationDto, RecordDeclarationDtoBuilder> {

  private TrackedValue<List<GenericParameterDto>> generics = unsetValue();

  private TrackedValue<List<ClassFieldDto>> components = unsetValue();

  private TrackedValue<List<InterfaceName>> interfaces = unsetValue();

  private TrackedValue<List<ConstructorDto>> constructors = unsetValue();

  private TrackedValue<List<ClassFieldDto>> staticFields = unsetValue();

  /**
   * Creates a new empty builder.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .build();
   * }</pre>
   *
   * @return a new builder
   */
  public static RecordDeclarationDtoBuilder create() {
    return new RecordDeclarationDtoBuilder();
  }

  /**
   * Creates an empty builder; configure required properties before building.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * RecordDeclarationDto result =
   *     new RecordDeclarationDtoBuilder()
   *         .name("PersonRecord")
   *         .build();
   * }</pre>
   */
  public RecordDeclarationDtoBuilder() {}

  /**
   * Initializes a builder from a DTO, copying collection containers but retaining references to
   * their elements.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * RecordDeclarationDto person =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .build();
   * RecordDeclarationDto copy =
   *     new RecordDeclarationDtoBuilder(person)
   *         .build();
   * }</pre>
   *
   * @param instance the source DTO to copy
   */
  public RecordDeclarationDtoBuilder(RecordDeclarationDto instance) {
    super(instance);
    this.generics = initialValue(new ArrayList<>(instance.getGenerics()));
    this.components = initialValue(new ArrayList<>(instance.getComponents()));
    this.interfaces = initialValue(new ArrayList<>(instance.getInterfaces()));
    this.constructors = initialValue(new ArrayList<>(instance.getConstructors()));
    this.staticFields = initialValue(new ArrayList<>(instance.getStaticFields()));
  }

  /** {@inheritDoc} */
  @Override
  protected void applyKindMembers(RecordDeclarationDto result) {
    generics.ifSet(values -> result.getGenerics().addAll(values));
    components.ifSet(values -> result.getComponents().addAll(values));
    interfaces.ifSet(values -> result.getInterfaces().addAll(values));
    constructors.ifSet(values -> result.getConstructors().addAll(values));
    staticFields.ifSet(values -> result.getStaticFields().addAll(values));
  }

  /**
   * Appends one entry to record components.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .component(
   *             ClassFieldDtoBuilder.create().fieldName("name").fieldType(String.class).build())
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public RecordDeclarationDtoBuilder component(ClassFieldDto value) {
    // a record component is never static: enforce the flag the language implies
    value.setStatic(false);
    List<ClassFieldDto> values = new ArrayList<>(components.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.components = changedValue(values);
    return this;
  }

  /**
   * Appends record components configured by the consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .component(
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
  public RecordDeclarationDtoBuilder component(Consumer<ClassFieldDtoBuilder> consumer) {
    ClassFieldDtoBuilder builder = ClassFieldDtoBuilder.create();
    consumer.accept(builder);
    return component(builder.build());
  }

  /**
   * Replaces record components, copying the collection container.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .components(
   *             List.of(ClassFieldDtoBuilder.create().fieldName("name").fieldType(String.class).build()))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public RecordDeclarationDtoBuilder components(List<ClassFieldDto> values) {
    this.components = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  /**
   * Appends record components configured by each consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .components(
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
  public final RecordDeclarationDtoBuilder components(Consumer<ClassFieldDtoBuilder>... consumers) {
    for (Consumer<ClassFieldDtoBuilder> consumer : consumers) {
      component(consumer);
    }
    return this;
  }

  /**
   * Appends one entry to constructors.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .constructor(ConstructorDtoBuilder.create().visibility(AccessModifier.PUBLIC).build())
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public RecordDeclarationDtoBuilder constructor(ConstructorDto value) {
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
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .constructor(b -> b.visibility(AccessModifier.PUBLIC))
   *         .build();
   * }</pre>
   *
   * @param consumer configures the new value
   * @return this builder
   */
  public RecordDeclarationDtoBuilder constructor(Consumer<ConstructorDtoBuilder> consumer) {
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
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .constructors(
   *             List.of(ConstructorDtoBuilder.create().visibility(AccessModifier.PUBLIC).build()))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public RecordDeclarationDtoBuilder constructors(List<ConstructorDto> values) {
    this.constructors = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  /**
   * Appends constructors configured by each consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .constructors(b -> b.visibility(AccessModifier.PUBLIC))
   *         .build();
   * }</pre>
   *
   * @param consumers configure the appended values
   * @return this builder
   */
  @SafeVarargs
  public final RecordDeclarationDtoBuilder constructors(
      Consumer<ConstructorDtoBuilder>... consumers) {
    for (Consumer<ConstructorDtoBuilder> consumer : consumers) {
      constructor(consumer);
    }
    return this;
  }

  /**
   * Appends each supplied entry to generic parameters.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .genericParameter(
   *             new GenericParameterDto[] {GenericParameterDtoBuilder.create().name("T").build()})
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public RecordDeclarationDtoBuilder genericParameter(GenericParameterDto... values) {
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
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .genericParameter(GenericParameterDtoBuilder.create().name("T").build())
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public RecordDeclarationDtoBuilder genericParameter(GenericParameterDto value) {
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
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .genericParameter(b -> b.name("T"))
   *         .build();
   * }</pre>
   *
   * @param consumer configures the new value
   * @return this builder
   */
  public RecordDeclarationDtoBuilder genericParameter(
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
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .genericParameterWithUpperBound("T", Number.class)
   *         .build();
   * }</pre>
   *
   * @param name the simple name
   * @param bounds the upper bounds
   * @return this builder
   */
  public RecordDeclarationDtoBuilder genericParameterWithUpperBound(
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
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .genericParameterWithUpperBounds("T", TypeName.of(Number.class))
   *         .build();
   * }</pre>
   *
   * @param name the simple name
   * @param bounds the upper bounds
   * @return this builder
   */
  public RecordDeclarationDtoBuilder genericParameterWithUpperBounds(
      String name, TypeName... bounds) {
    return genericParameter(g -> g.name(name).upperBounds(Arrays.asList(bounds)));
  }

  /**
   * Replaces generic parameters, copying the collection container.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .generics(List.of(GenericParameterDtoBuilder.create().name("T").build()))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public RecordDeclarationDtoBuilder generics(List<GenericParameterDto> values) {
    this.generics = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  /**
   * Appends generic parameters configured by each consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .generics(b -> b.name("T"))
   *         .build();
   * }</pre>
   *
   * @param consumers configure the appended values
   * @return this builder
   */
  @SafeVarargs
  public final RecordDeclarationDtoBuilder generics(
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
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .interfaceType(new InterfaceName("java.io", "Serializable"))
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public RecordDeclarationDtoBuilder interfaceType(InterfaceName value) {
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
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .interfaceType(java.io.Serializable.class)
   *         .build();
   * }</pre>
   *
   * @param type the Java type
   * @return this builder
   */
  public RecordDeclarationDtoBuilder interfaceType(Class<?> type) {
    return interfaceType(new InterfaceName(type.getPackageName(), type.getSimpleName()));
  }

  /**
   * Appends an interface identified by its package and simple name.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .interfaceType("java.io", "Serializable")
   *         .build();
   * }</pre>
   *
   * @param packageName the package name
   * @param simpleName the simple interface name
   * @return this builder
   */
  public RecordDeclarationDtoBuilder interfaceType(String packageName, String simpleName) {
    return interfaceType(new InterfaceName(packageName, simpleName));
  }

  /**
   * Replaces implemented interfaces, copying the collection container.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .interfaces(List.of(new InterfaceName("java.io", "Serializable")))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public RecordDeclarationDtoBuilder interfaces(List<InterfaceName> values) {
    this.interfaces = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  /**
   * Replaces implemented interfaces, removing duplicates in encounter order.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .interfaces(new InterfaceName("java.io", "Serializable"))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public RecordDeclarationDtoBuilder interfaces(InterfaceName... values) {
    return interfaces(new ArrayList<>(new LinkedHashSet<>(Arrays.asList(values))));
  }

  /** {@inheritDoc} */
  @Override
  protected RecordDeclarationDto newDeclaration() {
    return new RecordDeclarationDto();
  }

  /** {@inheritDoc} */
  @Override
  protected RecordDeclarationDtoBuilder self() {
    return this;
  }

  /**
   * Appends one entry to static fields.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .staticField(
   *             ClassFieldDtoBuilder.create()
   *                 .fieldName("DEFAULT_NAME")
   *                 .fieldType(String.class)
   *                 .isStatic()
   *                 .isFinal()
   *                 .literalInitializer("\"Unknown\"")
   *                 .build())
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public RecordDeclarationDtoBuilder staticField(ClassFieldDto value) {
    // a field in the staticFields collection is static by construction: enforce the flag
    value.setStatic(true);
    List<ClassFieldDto> values = new ArrayList<>(staticFields.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.staticFields = changedValue(values);
    return this;
  }

  /**
   * Appends static fields configured by the consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .staticField(
   *             b -> {
   *               b.fieldName("DEFAULT_NAME");
   *               b.fieldType(String.class).isStatic().isFinal().literalInitializer("\"Unknown\"");
   *             })
   *         .build();
   * }</pre>
   *
   * @param consumer configures the new value
   * @return this builder
   */
  public RecordDeclarationDtoBuilder staticField(Consumer<ClassFieldDtoBuilder> consumer) {
    ClassFieldDtoBuilder builder = ClassFieldDtoBuilder.create();
    consumer.accept(builder);
    return staticField(builder.build());
  }

  /**
   * Replaces static fields, copying the collection container.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .staticFields(
   *             List.of(
   *                 ClassFieldDtoBuilder.create()
   *                     .fieldName("DEFAULT_NAME")
   *                     .fieldType(String.class)
   *                     .isStatic()
   *                     .isFinal()
   *                     .literalInitializer("\"Unknown\"")
   *                     .build()))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public RecordDeclarationDtoBuilder staticFields(List<ClassFieldDto> values) {
    this.staticFields = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  /**
   * Appends static fields configured by each consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * RecordDeclarationDto result =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .staticFields(
   *             b -> {
   *               b.fieldName("DEFAULT_NAME");
   *               b.fieldType(String.class).isStatic().isFinal().literalInitializer("\"Unknown\"");
   *             })
   *         .build();
   * }</pre>
   *
   * @param consumers configure the appended values
   * @return this builder
   */
  @SafeVarargs
  public final RecordDeclarationDtoBuilder staticFields(
      Consumer<ClassFieldDtoBuilder>... consumers) {
    for (Consumer<ClassFieldDtoBuilder> consumer : consumers) {
      staticField(consumer);
    }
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
    RecordDeclarationDtoBuilder that = (RecordDeclarationDtoBuilder) o;
    return new EqualsBuilder()
        .appendSuper(super.equals(o))
        .append(generics, that.generics)
        .append(components, that.components)
        .append(interfaces, that.interfaces)
        .append(constructors, that.constructors)
        .append(staticFields, that.staticFields)
        .isEquals();
  }

  @Override
  /** {@inheritDoc} */
  public int hashCode() {
    return new HashCodeBuilder(17, 37)
        .appendSuper(super.hashCode())
        .append(generics)
        .append(components)
        .append(interfaces)
        .append(constructors)
        .append(staticFields)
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
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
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
        .append("components", components)
        .append("interfaces", interfaces)
        .append("constructors", constructors)
        .append("staticFields", staticFields)
        .toString();
  }

  /**
   * Copy helpers for DTO instances implementing this interface.
   *
   * <h2>Example:</h2>
   *
   * <pre>{@code
   * RecordDeclarationDto person =
   *     RecordDeclarationDtoBuilder.create()
   *         .name("PersonRecord")
   *         .build();
   * RecordDeclarationDto updated =
   *     person
   *         .with(b -> b.name("PersonSnapshot"));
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
     * RecordDeclarationDto person =
     *     RecordDeclarationDtoBuilder.create()
     *         .name("PersonRecord")
     *         .build();
     * RecordDeclarationDto edited =
     *     person
     *         .with()
     *         .name("PersonSnapshot")
     *         .build();
     * }</pre>
     *
     * @return a new builder
     */
    default RecordDeclarationDtoBuilder with() {
      return new RecordDeclarationDtoBuilder((RecordDeclarationDto) this);
    }

    /**
     * Builds a modified copy using a builder initialized from this DTO.
     *
     * <h4>Example:</h4>
     *
     * <pre>{@code
     * RecordDeclarationDto person =
     *     RecordDeclarationDtoBuilder.create()
     *         .name("PersonRecord")
     *         .build();
     * RecordDeclarationDto updated =
     *     person
     *         .with(b -> b.name("PersonSnapshot"));
     * }</pre>
     *
     * @param consumer configures the new value
     * @return the newly built DTO
     */
    default RecordDeclarationDto with(Consumer<RecordDeclarationDtoBuilder> consumer) {
      RecordDeclarationDtoBuilder builder = with();
      consumer.accept(builder);
      return builder.build();
    }
  }
}

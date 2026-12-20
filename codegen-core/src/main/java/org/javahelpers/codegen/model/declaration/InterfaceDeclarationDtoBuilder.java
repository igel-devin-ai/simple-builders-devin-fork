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
import org.javahelpers.codegen.model.type.GenericParameterDto;
import org.javahelpers.codegen.model.type.GenericParameterDtoBuilder;
import org.javahelpers.codegen.model.type.TypeName;

/**
 * Builder for {@link InterfaceDeclarationDto}.
 *
 * <p>Supports generics, extended interfaces and static final initialized constant fields, plus
 * shared metadata, methods and nested types. Interfaces have no constructors or superclass.
 *
 * <p>The example shows alternative overloads on one builder, then builds and copies the result.
 * Collection replacements select the final contents after the additive overload examples.
 *
 * <h4>Example:</h4>
 *
 * <pre>{@code
 * InterfaceDeclarationDto result =
 *     InterfaceDeclarationDtoBuilder.create()
 *         .name("PersonView")
 *         .annotation(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build())
 *         .annotation(b -> b.annotationType(Deprecated.class))
 *         .annotation(Deprecated.class)
 *         .annotation("java.lang", "Deprecated")
 *         .annotations(
 *             List.of(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build()))
 *         .annotations(b -> b.annotationType(Deprecated.class))
 *         .nestedAnnotationType(b -> b.name("PersonInfo"))
 *         .conditional(() -> true, b -> b.name("Person"))
 *         .conditional(() -> true, b -> b.name("Person"), b -> b.name("Person"))
 *         .javadoc(JavadocDtoBuilder.create().description("A person.").build())
 *         .javadoc(b -> b.description("A person."))
 *         .javadoc("A person.")
 *         .javadoc("%s", "A person.")
 *         .method(
 *             MethodDtoBuilder.create().methodName("getName").returnType(String.class).build())
 *         .method(
 *             b -> {
 *               b.methodName("getName");
 *               b.returnType(String.class);
 *             })
 *         .methods(
 *             List.of(MethodDtoBuilder.create().methodName("getName").returnType(String.class).build()))
 *         .methods(
 *             b -> {
 *               b.methodName("getName");
 *               b.returnType(String.class);
 *             })
 *         .name("PersonView")
 *         .nestedClass(b -> b.name("Address"))
 *         .nestedEnum(
 *             b -> {
 *               b.name("PersonState");
 *               b.constant("READY");
 *             })
 *         .nestedInterface(b -> b.name("PersonView"))
 *         .nestedRecord(b -> b.name("PersonRecord"))
 *         .nestedType(ClassDeclarationDtoBuilder.create().name("Address").build())
 *         .nestedTypes(List.of(ClassDeclarationDtoBuilder.create().name("Address").build()))
 *         .visibility(AccessModifier.PUBLIC)
 *         .packageName("org.example")
 *         .formattingMode(FormattingMode.NONE)
 *         .importStatement(new RegularImport(String.class))
 *         .importStatic(TypeName.of(String.class), "CASE_INSENSITIVE_ORDER")
 *         .importStatic(String.class, "CASE_INSENSITIVE_ORDER")
 *         .importType(new TypeName("org.example", "Person"))
 *         .importType(String.class)
 *         .imports(Set.of(new RegularImport(String.class)))
 *         .imports(new RegularImport(String.class))
 *         .constantField(
 *             ClassFieldDtoBuilder.create().fieldName("name").fieldType(String.class).build())
 *         .constantField(
 *             String.class, "name", new ValueExpression("1", ValueExpression.Kind.RAW))
 *         .constantField(
 *             b -> {
 *               b.fieldName("name");
 *               b.fieldType(String.class);
 *             })
 *         .constantFields(
 *             List.of(ClassFieldDtoBuilder.create().fieldName("name").fieldType(String.class).build()))
 *         .constantFields(
 *             b -> {
 *               b.fieldName("name");
 *               b.fieldType(String.class);
 *             })
 *         .extendedInterface(new InterfaceName("java.io", "Serializable"))
 *         .extendedInterface(java.io.Serializable.class)
 *         .extendedInterface("java.io", "Serializable")
 *         .extendedInterfaces(List.of(new InterfaceName("java.io", "Serializable")))
 *         .extendedInterfaces(new InterfaceName("java.io", "Serializable"))
 *         .genericParameter(
 *             new GenericParameterDto[] {GenericParameterDtoBuilder.create().name("T").build()})
 *         .genericParameter(GenericParameterDtoBuilder.create().name("T").build())
 *         .genericParameter(b -> b.name("T"))
 *         .genericParameterWithUpperBound("T", Number.class)
 *         .genericParameterWithUpperBounds("T", TypeName.of(Number.class))
 *         .generics(List.of(GenericParameterDtoBuilder.create().name("T").build()))
 *         .generics(b -> b.name("T"))
 *         .annotations(List.of())
 *         .methods(List.of())
 *         .nestedTypes(List.of())
 *         .generics(List.of())
 *         .extendedInterfaces(List.of())
 *         .constantFields(List.of())
 *         .build();
 * GenerationTargetDto target =
 *     new InterfaceDeclarationDtoBuilder(result)
 *         .packageName("org.example")
 *         .buildTarget();
 * InterfaceDeclarationDto empty =
 *     new InterfaceDeclarationDtoBuilder()
 *         .name("PersonView")
 *         .build();
 * InterfaceDeclarationDto editing =
 *     result.with()
 *         .build();
 * InterfaceDeclarationDto updated =
 *     result.with(b -> b.name("PersonView"));
 * }</pre>
 */
public final class InterfaceDeclarationDtoBuilder
    extends AbstractTypeDeclarationDtoBuilder<
        InterfaceDeclarationDto, InterfaceDeclarationDtoBuilder> {

  private TrackedValue<List<GenericParameterDto>> generics = unsetValue();

  private TrackedValue<List<InterfaceName>> extendedInterfaces = unsetValue();

  private TrackedValue<List<ClassFieldDto>> constantFields = unsetValue();

  /**
   * Creates a new empty builder.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * InterfaceDeclarationDto result =
   *     InterfaceDeclarationDtoBuilder.create()
   *         .name("PersonView")
   *         .build();
   * }</pre>
   *
   * @return a new builder
   */
  public static InterfaceDeclarationDtoBuilder create() {
    return new InterfaceDeclarationDtoBuilder();
  }

  /**
   * Creates an empty builder; configure required properties before building.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * InterfaceDeclarationDto result =
   *     new InterfaceDeclarationDtoBuilder()
   *         .name("PersonView")
   *         .build();
   * }</pre>
   */
  public InterfaceDeclarationDtoBuilder() {}

  /**
   * Initializes a builder from a DTO, copying collection containers but retaining references to
   * their elements.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * InterfaceDeclarationDto result =
   *     new InterfaceDeclarationDtoBuilder(
   *         InterfaceDeclarationDtoBuilder.create().name("PersonView").build())
   *         .build();
   * }</pre>
   *
   * @param instance the source DTO to copy
   */
  public InterfaceDeclarationDtoBuilder(InterfaceDeclarationDto instance) {
    super(instance);
    this.generics = initialValue(new ArrayList<>(instance.getGenerics()));
    this.extendedInterfaces = initialValue(new ArrayList<>(instance.getExtendedInterfaces()));
    this.constantFields = initialValue(new ArrayList<>(instance.getConstantFields()));
  }

  /** {@inheritDoc} */
  @Override
  protected void applyKindMembers(InterfaceDeclarationDto result) {
    generics.ifSet(values -> result.getGenerics().addAll(values));
    extendedInterfaces.ifSet(values -> result.getExtendedInterfaces().addAll(values));
    constantFields.ifSet(values -> values.forEach(result::addConstantField));
  }

  /**
   * Appends one entry to constant fields.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * InterfaceDeclarationDto result =
   *     InterfaceDeclarationDtoBuilder.create()
   *         .name("PersonView")
   *         .constantField(
   *             ClassFieldDtoBuilder.create().fieldName("name").fieldType(String.class).build())
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public InterfaceDeclarationDtoBuilder constantField(ClassFieldDto value) {
    // fields in interfaces and annotation types are implicitly static final: enforce the
    // flags the language implies instead of rejecting or silently generating wrong code
    value.setStatic(true);
    value.setFinal(true);
    List<ClassFieldDto> values = new ArrayList<>(constantFields.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.constantFields = changedValue(values);
    return this;
  }

  /**
   * Appends a constant field with the given type, name and initializer value.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * InterfaceDeclarationDto result =
   *     InterfaceDeclarationDtoBuilder.create()
   *         .name("PersonView")
   *         .constantField(
   *             String.class, "name", new ValueExpression("1", ValueExpression.Kind.RAW))
   *         .build();
   * }</pre>
   *
   * @param type the field type
   * @param name the field name
   * @param value the initializer expression
   * @return this builder
   */
  public InterfaceDeclarationDtoBuilder constantField(
      Class<?> type, String name, ValueExpression value) {
    return constantField(
        f -> f.fieldName(name).fieldType(type).isStatic().isFinal().literalInitializer(value));
  }

  /**
   * Appends constant fields configured by the consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * InterfaceDeclarationDto result =
   *     InterfaceDeclarationDtoBuilder.create()
   *         .name("PersonView")
   *         .constantField(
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
  public InterfaceDeclarationDtoBuilder constantField(Consumer<ClassFieldDtoBuilder> consumer) {
    ClassFieldDtoBuilder builder = ClassFieldDtoBuilder.create();
    consumer.accept(builder);
    return constantField(builder.build());
  }

  /**
   * Replaces constant fields, copying the collection container.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * InterfaceDeclarationDto result =
   *     InterfaceDeclarationDtoBuilder.create()
   *         .name("PersonView")
   *         .constantFields(
   *             List.of(ClassFieldDtoBuilder.create().fieldName("name").fieldType(String.class).build()))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public InterfaceDeclarationDtoBuilder constantFields(List<ClassFieldDto> values) {
    this.constantFields = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  /**
   * Appends constant fields configured by each consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * InterfaceDeclarationDto result =
   *     InterfaceDeclarationDtoBuilder.create()
   *         .name("PersonView")
   *         .constantFields(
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
  public final InterfaceDeclarationDtoBuilder constantFields(
      Consumer<ClassFieldDtoBuilder>... consumers) {
    for (Consumer<ClassFieldDtoBuilder> consumer : consumers) {
      constantField(consumer);
    }
    return this;
  }

  /**
   * Appends one entry to extended interfaces.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * InterfaceDeclarationDto result =
   *     InterfaceDeclarationDtoBuilder.create()
   *         .name("PersonView")
   *         .extendedInterface(new InterfaceName("java.io", "Serializable"))
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public InterfaceDeclarationDtoBuilder extendedInterface(InterfaceName value) {
    List<InterfaceName> values = new ArrayList<>(extendedInterfaces.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.extendedInterfaces = changedValue(values);
    return this;
  }

  /**
   * Appends an interface identified by its Java class.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * InterfaceDeclarationDto result =
   *     InterfaceDeclarationDtoBuilder.create()
   *         .name("PersonView")
   *         .extendedInterface(java.io.Serializable.class)
   *         .build();
   * }</pre>
   *
   * @param type the Java type
   * @return this builder
   */
  public InterfaceDeclarationDtoBuilder extendedInterface(Class<?> type) {
    return extendedInterface(new InterfaceName(type.getPackageName(), type.getSimpleName()));
  }

  /**
   * Appends an interface identified by its package and simple name.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * InterfaceDeclarationDto result =
   *     InterfaceDeclarationDtoBuilder.create()
   *         .name("PersonView")
   *         .extendedInterface("java.io", "Serializable")
   *         .build();
   * }</pre>
   *
   * @param packageName the package name
   * @param simpleName the simple interface name
   * @return this builder
   */
  public InterfaceDeclarationDtoBuilder extendedInterface(String packageName, String simpleName) {
    return extendedInterface(new InterfaceName(packageName, simpleName));
  }

  /**
   * Replaces extended interfaces, copying the collection container.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * InterfaceDeclarationDto result =
   *     InterfaceDeclarationDtoBuilder.create()
   *         .name("PersonView")
   *         .extendedInterfaces(List.of(new InterfaceName("java.io", "Serializable")))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public InterfaceDeclarationDtoBuilder extendedInterfaces(List<InterfaceName> values) {
    this.extendedInterfaces = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  /**
   * Replaces extended interfaces, removing duplicates in encounter order.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * InterfaceDeclarationDto result =
   *     InterfaceDeclarationDtoBuilder.create()
   *         .name("PersonView")
   *         .extendedInterfaces(new InterfaceName("java.io", "Serializable"))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public InterfaceDeclarationDtoBuilder extendedInterfaces(InterfaceName... values) {
    return extendedInterfaces(new ArrayList<>(new LinkedHashSet<>(Arrays.asList(values))));
  }

  /**
   * Appends each supplied entry to generic parameters.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * InterfaceDeclarationDto result =
   *     InterfaceDeclarationDtoBuilder.create()
   *         .name("PersonView")
   *         .genericParameter(
   *             new GenericParameterDto[] {GenericParameterDtoBuilder.create().name("T").build()})
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public InterfaceDeclarationDtoBuilder genericParameter(GenericParameterDto... values) {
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
   * InterfaceDeclarationDto result =
   *     InterfaceDeclarationDtoBuilder.create()
   *         .name("PersonView")
   *         .genericParameter(GenericParameterDtoBuilder.create().name("T").build())
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public InterfaceDeclarationDtoBuilder genericParameter(GenericParameterDto value) {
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
   * InterfaceDeclarationDto result =
   *     InterfaceDeclarationDtoBuilder.create()
   *         .name("PersonView")
   *         .genericParameter(b -> b.name("T"))
   *         .build();
   * }</pre>
   *
   * @param consumer configures the new value
   * @return this builder
   */
  public InterfaceDeclarationDtoBuilder genericParameter(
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
   * InterfaceDeclarationDto result =
   *     InterfaceDeclarationDtoBuilder.create()
   *         .name("PersonView")
   *         .genericParameterWithUpperBound("T", Number.class)
   *         .build();
   * }</pre>
   *
   * @param name the simple name
   * @param bounds the upper bounds
   * @return this builder
   */
  public InterfaceDeclarationDtoBuilder genericParameterWithUpperBound(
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
   * InterfaceDeclarationDto result =
   *     InterfaceDeclarationDtoBuilder.create()
   *         .name("PersonView")
   *         .genericParameterWithUpperBounds("T", TypeName.of(Number.class))
   *         .build();
   * }</pre>
   *
   * @param name the simple name
   * @param bounds the upper bounds
   * @return this builder
   */
  public InterfaceDeclarationDtoBuilder genericParameterWithUpperBounds(
      String name, TypeName... bounds) {
    return genericParameter(g -> g.name(name).upperBounds(Arrays.asList(bounds)));
  }

  /**
   * Replaces generic parameters, copying the collection container.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * InterfaceDeclarationDto result =
   *     InterfaceDeclarationDtoBuilder.create()
   *         .name("PersonView")
   *         .generics(List.of(GenericParameterDtoBuilder.create().name("T").build()))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public InterfaceDeclarationDtoBuilder generics(List<GenericParameterDto> values) {
    this.generics = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  /**
   * Appends generic parameters configured by each consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * InterfaceDeclarationDto result =
   *     InterfaceDeclarationDtoBuilder.create()
   *         .name("PersonView")
   *         .generics(b -> b.name("T"))
   *         .build();
   * }</pre>
   *
   * @param consumers configure the appended values
   * @return this builder
   */
  @SafeVarargs
  public final InterfaceDeclarationDtoBuilder generics(
      Consumer<GenericParameterDtoBuilder>... consumers) {
    for (Consumer<GenericParameterDtoBuilder> consumer : consumers) {
      genericParameter(consumer);
    }
    return this;
  }

  /** {@inheritDoc} */
  @Override
  protected InterfaceDeclarationDto newDeclaration() {
    return new InterfaceDeclarationDto();
  }

  /** {@inheritDoc} */
  @Override
  protected InterfaceDeclarationDtoBuilder self() {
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
    InterfaceDeclarationDtoBuilder that = (InterfaceDeclarationDtoBuilder) o;
    return new EqualsBuilder()
        .appendSuper(super.equals(o))
        .append(generics, that.generics)
        .append(extendedInterfaces, that.extendedInterfaces)
        .append(constantFields, that.constantFields)
        .isEquals();
  }

  @Override
  /** {@inheritDoc} */
  public int hashCode() {
    return new HashCodeBuilder(17, 37)
        .appendSuper(super.hashCode())
        .append(generics)
        .append(extendedInterfaces)
        .append(constantFields)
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
   *     InterfaceDeclarationDtoBuilder.create()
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
        .append("extendedInterfaces", extendedInterfaces)
        .append("constantFields", constantFields)
        .toString();
  }

  /**
   * Copy helpers for DTO instances implementing this interface.
   *
   * <h2>Example:</h2>
   *
   * <pre>{@code
   * InterfaceDeclarationDto result =
   *     InterfaceDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .build()
   *         .with(b -> b.name("Renamed"));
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
     * InterfaceDeclarationDto person =
     *     InterfaceDeclarationDtoBuilder.create()
     *         .name("PersonView")
     *         .build();
     * InterfaceDeclarationDto result =
     *     person.with()
     *         .build();
     * }</pre>
     *
     * @return a new builder
     */
    default InterfaceDeclarationDtoBuilder with() {
      return new InterfaceDeclarationDtoBuilder((InterfaceDeclarationDto) this);
    }

    /**
     * Builds a modified copy using a builder initialized from this DTO.
     *
     * <h4>Example:</h4>
     *
     * <pre>{@code
     * InterfaceDeclarationDto person =
     *     InterfaceDeclarationDtoBuilder.create()
     *         .name("PersonView")
     *         .build();
     * InterfaceDeclarationDto updated =
     *     person.with(b -> b.name("PersonView"));
     * }</pre>
     *
     * @param consumer configures the new value
     * @return the newly built DTO
     */
    default InterfaceDeclarationDto with(Consumer<InterfaceDeclarationDtoBuilder> consumer) {
      InterfaceDeclarationDtoBuilder builder = with();
      consumer.accept(builder);
      return builder.build();
    }
  }
}

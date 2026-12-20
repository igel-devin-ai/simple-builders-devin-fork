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
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.javahelpers.codegen.builders.TrackedValue;
import org.javahelpers.codegen.model.core.ClassFieldDto;
import org.javahelpers.codegen.model.core.ClassFieldDtoBuilder;
import org.javahelpers.codegen.model.expression.ValueExpression;
import org.javahelpers.codegen.model.method.AnnotationElementDto;
import org.javahelpers.codegen.model.method.AnnotationElementDtoBuilder;
import org.javahelpers.codegen.model.method.MethodDto;

/**
 * Builder for {@link AnnotationTypeDeclarationDto}.
 *
 * <p>Supports elements (including defaults), static final initialized constants, shared metadata
 * and nested types. Elements must have annotation-compatible return types and no parameters,
 * generics or body. Backend limitations are checked separately.
 *
 * <p>The example builds independent alternatives so each overload keeps its own result. Each chain
 * retains its result rather than overwriting an earlier choice.
 *
 * <h4>Example:</h4>
 *
 * <pre>{@code
 * AnnotationTypeDeclarationDto result =
 *     AnnotationTypeDeclarationDtoBuilder.create()
 *         .name("PersonInfo")
 *         .build();
 * AnnotationTypeDeclarationDto alternative1 =
 *     AnnotationTypeDeclarationDtoBuilder.create()
 *         .name("PersonInfo")
 *         .annotation(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build())
 *         .nestedAnnotationType(b -> b.name("PersonInfo"))
 *         .conditional(
 *             () -> Boolean.getBoolean("person.publicApi"), b -> b.visibility(AccessModifier.PUBLIC))
 *         .javadoc(
 *             JavadocDtoBuilder.create().description("Marks person-related declarations.").build())
 *         .method(
 *             MethodDtoBuilder.create()
 *                 .methodName("getName")
 *                 .returnType(String.class)
 *                 .code("return \"Ada Lovelace\";")
 *                 .build())
 *         .packageName("org.example")
 *         .formattingMode(FormattingMode.NONE)
 *         .importStatement(new RegularImport(String.class))
 *         .constantField(
 *             ClassFieldDtoBuilder.create()
 *                 .fieldName("DEFAULT_NAME")
 *                 .fieldType(String.class)
 *                 .isStatic()
 *                 .isFinal()
 *                 .literalInitializer("\"Unknown\"")
 *                 .build())
 *         .element(
 *             AnnotationElementDtoBuilder.create().methodName("value").returnType(String.class).build())
 *         .build();
 * AnnotationTypeDeclarationDto alternative2 =
 *     AnnotationTypeDeclarationDtoBuilder.create()
 *         .name("PersonInfo")
 *         .annotation(b -> b.annotationType(Deprecated.class))
 *         .conditional(
 *             () -> Boolean.getBoolean("person.publicApi"),
 *             b -> b.visibility(AccessModifier.PUBLIC),
 *             b -> b.visibility(AccessModifier.PACKAGE_PRIVATE))
 *         .javadoc(b -> b.description("Marks person-related declarations."))
 *         .method(
 *             b -> {
 *               b.methodName("getName");
 *               b.returnType(String.class).code("return \"Ada Lovelace\";");
 *             })
 *         .nestedClass(b -> b.name("Address"))
 *         .importStatic(TypeName.of(java.util.Objects.class), "requireNonNull")
 *         .constantField(
 *             String.class, "name", new ValueExpression("1", ValueExpression.Kind.RAW))
 *         .element(
 *             b -> {
 *               b.methodName("value");
 *               b.returnType(String.class);
 *             })
 *         .build();
 * AnnotationTypeDeclarationDto alternative3 =
 *     AnnotationTypeDeclarationDtoBuilder.create()
 *         .name("PersonInfo")
 *         .annotation(Deprecated.class)
 *         .javadoc("Marks person-related declarations.")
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
 *         .constantField(
 *             b -> {
 *               b.fieldName("DEFAULT_NAME");
 *               b.fieldType(String.class).isStatic().isFinal().literalInitializer("\"Unknown\"");
 *             })
 *         .elements(
 *             List.of(
 *                 AnnotationElementDtoBuilder.create()
 *                     .methodName("value")
 *                     .returnType(String.class)
 *                     .build()))
 *         .build();
 * AnnotationTypeDeclarationDto alternative4 =
 *     AnnotationTypeDeclarationDtoBuilder.create()
 *         .name("PersonInfo")
 *         .annotation("java.lang", "Deprecated")
 *         .javadoc("%s", "Marks person-related declarations.")
 *         .methods(
 *             b -> {
 *               b.methodName("getName");
 *               b.returnType(String.class).code("return \"Ada Lovelace\";");
 *             })
 *         .nestedInterface(b -> b.name("PersonView"))
 *         .importType(new TypeName("org.example", "Person"))
 *         .constantFields(
 *             List.of(
 *                 ClassFieldDtoBuilder.create()
 *                     .fieldName("DEFAULT_NAME")
 *                     .fieldType(String.class)
 *                     .isStatic()
 *                     .isFinal()
 *                     .literalInitializer("\"Unknown\"")
 *                     .build()))
 *         .build();
 * AnnotationTypeDeclarationDto alternative5 =
 *     AnnotationTypeDeclarationDtoBuilder.create()
 *         .name("PersonInfo")
 *         .annotations(
 *             List.of(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build()))
 *         .nestedRecord(b -> b.name("PersonRecord"))
 *         .importType(String.class)
 *         .constantFields(
 *             b -> {
 *               b.fieldName("DEFAULT_NAME");
 *               b.fieldType(String.class).isStatic().isFinal().literalInitializer("\"Unknown\"");
 *             })
 *         .build();
 * AnnotationTypeDeclarationDto alternative6 =
 *     AnnotationTypeDeclarationDtoBuilder.create()
 *         .name("PersonInfo")
 *         .annotations(b -> b.annotationType(Deprecated.class))
 *         .nestedType(ClassDeclarationDtoBuilder.create().name("Address").build())
 *         .imports(Set.of(new RegularImport(String.class)))
 *         .build();
 * AnnotationTypeDeclarationDto alternative7 =
 *     AnnotationTypeDeclarationDtoBuilder.create()
 *         .name("PersonInfo")
 *         .nestedTypes(List.of(ClassDeclarationDtoBuilder.create().name("Address").build()))
 *         .imports(new RegularImport(String.class))
 *         .build();
 * AnnotationTypeDeclarationDto fresh =
 *     new AnnotationTypeDeclarationDtoBuilder()
 *         .name("PersonInfo")
 *         .build();
 * AnnotationTypeDeclarationDto copy =
 *     new AnnotationTypeDeclarationDtoBuilder(result)
 *         .build();
 * GenerationTargetDto target =
 *     AnnotationTypeDeclarationDtoBuilder.create()
 *         .name("PersonInfo")
 *         .packageName("org.example")
 *         .buildTarget();
 * AnnotationTypeDeclarationDto updated =
 *     result
 *         .with(b -> b.name("PersonMetadata"));
 * AnnotationTypeDeclarationDto edited =
 *     result
 *         .with()
 *         .name("PersonMetadata")
 *         .build();
 * }</pre>
 */
public final class AnnotationTypeDeclarationDtoBuilder
    extends AbstractTypeDeclarationDtoBuilder<
        AnnotationTypeDeclarationDto, AnnotationTypeDeclarationDtoBuilder> {

  private TrackedValue<List<ClassFieldDto>> constantFields = unsetValue();

  /**
   * Creates a new empty builder.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * AnnotationTypeDeclarationDto result =
   *     AnnotationTypeDeclarationDtoBuilder.create()
   *         .name("PersonInfo")
   *         .build();
   * }</pre>
   *
   * @return a new builder
   */
  public static AnnotationTypeDeclarationDtoBuilder create() {
    return new AnnotationTypeDeclarationDtoBuilder();
  }

  /**
   * Creates an empty builder; configure required properties before building.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * AnnotationTypeDeclarationDto result =
   *     new AnnotationTypeDeclarationDtoBuilder()
   *         .name("PersonInfo")
   *         .build();
   * }</pre>
   */
  public AnnotationTypeDeclarationDtoBuilder() {}

  /**
   * Initializes a builder from a DTO, copying collection containers but retaining references to
   * their elements.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * AnnotationTypeDeclarationDto person =
   *     AnnotationTypeDeclarationDtoBuilder.create()
   *         .name("PersonInfo")
   *         .build();
   * AnnotationTypeDeclarationDto copy =
   *     new AnnotationTypeDeclarationDtoBuilder(person)
   *         .build();
   * }</pre>
   *
   * @param instance the source DTO to copy
   */
  public AnnotationTypeDeclarationDtoBuilder(AnnotationTypeDeclarationDto instance) {
    super(instance);
    this.constantFields = initialValue(new ArrayList<>(instance.getConstantFields()));
  }

  /** {@inheritDoc} */
  @Override
  protected void applyKindMembers(AnnotationTypeDeclarationDto result) {
    constantFields.ifSet(values -> values.forEach(result::addConstantField));
  }

  /**
   * Appends one entry to constant fields.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * AnnotationTypeDeclarationDto result =
   *     AnnotationTypeDeclarationDtoBuilder.create()
   *         .name("PersonInfo")
   *         .constantField(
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
  public AnnotationTypeDeclarationDtoBuilder constantField(ClassFieldDto value) {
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
   * AnnotationTypeDeclarationDto result =
   *     AnnotationTypeDeclarationDtoBuilder.create()
   *         .name("PersonInfo")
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
  public AnnotationTypeDeclarationDtoBuilder constantField(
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
   * AnnotationTypeDeclarationDto result =
   *     AnnotationTypeDeclarationDtoBuilder.create()
   *         .name("PersonInfo")
   *         .constantField(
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
  public AnnotationTypeDeclarationDtoBuilder constantField(
      Consumer<ClassFieldDtoBuilder> consumer) {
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
   * AnnotationTypeDeclarationDto result =
   *     AnnotationTypeDeclarationDtoBuilder.create()
   *         .name("PersonInfo")
   *         .constantFields(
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
  public AnnotationTypeDeclarationDtoBuilder constantFields(List<ClassFieldDto> values) {
    this.constantFields = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return this;
  }

  /**
   * Appends constant fields configured by each consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * AnnotationTypeDeclarationDto result =
   *     AnnotationTypeDeclarationDtoBuilder.create()
   *         .name("PersonInfo")
   *         .constantFields(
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
  public final AnnotationTypeDeclarationDtoBuilder constantFields(
      Consumer<ClassFieldDtoBuilder>... consumers) {
    for (Consumer<ClassFieldDtoBuilder> consumer : consumers) {
      constantField(consumer);
    }
    return this;
  }

  /**
   * Appends one entry to annotation elements.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * AnnotationTypeDeclarationDto result =
   *     AnnotationTypeDeclarationDtoBuilder.create()
   *         .name("PersonInfo")
   *         .element(
   *             AnnotationElementDtoBuilder.create().methodName("value").returnType(String.class).build())
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public AnnotationTypeDeclarationDtoBuilder element(AnnotationElementDto value) {
    return method(value);
  }

  /**
   * Appends annotation elements configured by the consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * AnnotationTypeDeclarationDto result =
   *     AnnotationTypeDeclarationDtoBuilder.create()
   *         .name("PersonInfo")
   *         .element(
   *             b -> {
   *               b.methodName("value");
   *               b.returnType(String.class);
   *             })
   *         .build();
   * }</pre>
   *
   * @param consumer configures the new value
   * @return this builder
   */
  public AnnotationTypeDeclarationDtoBuilder element(
      Consumer<AnnotationElementDtoBuilder> consumer) {
    AnnotationElementDtoBuilder builder = AnnotationElementDtoBuilder.create();
    consumer.accept(builder);
    return element(builder.build());
  }

  /**
   * Replaces annotation elements, copying the collection container.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * AnnotationTypeDeclarationDto result =
   *     AnnotationTypeDeclarationDtoBuilder.create()
   *         .name("PersonInfo")
   *         .elements(
   *             List.of(
   *                 AnnotationElementDtoBuilder.create()
   *                     .methodName("value")
   *                     .returnType(String.class)
   *                     .build()))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public AnnotationTypeDeclarationDtoBuilder elements(List<AnnotationElementDto> values) {
    return methods(new ArrayList<MethodDto>(values));
  }

  /** {@inheritDoc} */
  @Override
  protected AnnotationTypeDeclarationDto newDeclaration() {
    return new AnnotationTypeDeclarationDto();
  }

  /** {@inheritDoc} */
  @Override
  protected AnnotationTypeDeclarationDtoBuilder self() {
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
    AnnotationTypeDeclarationDtoBuilder that = (AnnotationTypeDeclarationDtoBuilder) o;
    return new EqualsBuilder()
        .appendSuper(super.equals(o))
        .append(constantFields, that.constantFields)
        .isEquals();
  }

  @Override
  /** {@inheritDoc} */
  public int hashCode() {
    return new HashCodeBuilder(17, 37)
        .appendSuper(super.hashCode())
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
   *     AnnotationTypeDeclarationDtoBuilder.create()
   *         .name("PersonInfo")
   *         .toString();
   * }</pre>
   *
   * @return the diagnostic representation
   */
  @Override
  public String toString() {
    return new ToStringBuilder(this)
        .appendSuper(super.toString())
        .append("constantFields", constantFields)
        .toString();
  }

  /**
   * Copy helpers for DTO instances implementing this interface.
   *
   * <h2>Example:</h2>
   *
   * <pre>{@code
   * AnnotationTypeDeclarationDto person =
   *     AnnotationTypeDeclarationDtoBuilder.create()
   *         .name("PersonInfo")
   *         .build();
   * AnnotationTypeDeclarationDto updated =
   *     person
   *         .with(b -> b.name("PersonMetadata"));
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
     * AnnotationTypeDeclarationDto person =
     *     AnnotationTypeDeclarationDtoBuilder.create()
     *         .name("PersonInfo")
     *         .build();
     * AnnotationTypeDeclarationDto edited =
     *     person
     *         .with()
     *         .name("PersonMetadata")
     *         .build();
     * }</pre>
     *
     * @return a new builder
     */
    default AnnotationTypeDeclarationDtoBuilder with() {
      return new AnnotationTypeDeclarationDtoBuilder((AnnotationTypeDeclarationDto) this);
    }

    /**
     * Builds a modified copy using a builder initialized from this DTO.
     *
     * <h4>Example:</h4>
     *
     * <pre>{@code
     * AnnotationTypeDeclarationDto person =
     *     AnnotationTypeDeclarationDtoBuilder.create()
     *         .name("PersonInfo")
     *         .build();
     * AnnotationTypeDeclarationDto updated =
     *     person
     *         .with(b -> b.name("PersonMetadata"));
     * }</pre>
     *
     * @param consumer configures the new value
     * @return the newly built DTO
     */
    default AnnotationTypeDeclarationDto with(
        Consumer<AnnotationTypeDeclarationDtoBuilder> consumer) {
      AnnotationTypeDeclarationDtoBuilder builder = with();
      consumer.accept(builder);
      return builder.build();
    }
  }
}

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

package org.javahelpers.codegen.model.type;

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
import org.javahelpers.codegen.builders.IBuilderBase;
import org.javahelpers.codegen.builders.TrackedValue;
import org.javahelpers.codegen.model.core.ClassFieldDto;
import org.javahelpers.codegen.model.core.ClassFieldDtoBuilder;
import org.javahelpers.codegen.model.expression.ValueExpression;
import org.javahelpers.codegen.model.method.MethodDto;
import org.javahelpers.codegen.model.method.MethodDtoBuilder;

/**
 * Builder for {@link EnumConstantDto}: name, constructor arguments and the optional
 * constant-specific class body (methods and fields).
 *
 * <h4>Example:</h4>
 *
 * <pre>{@code
 * EnumConstantDto constant = EnumConstantDtoBuilder.create()
 *     .name("FAST")
 *     .argument("100")
 *     .method(m -> m.methodName("speed").code("return 100;"))
 *     .build();
 * }</pre>
 */
public final class EnumConstantDtoBuilder implements IBuilderBase<EnumConstantDto> {

  private TrackedValue<String> name = unsetValue();

  private TrackedValue<List<ValueExpression>> arguments = unsetValue();

  private TrackedValue<List<ClassFieldDto>> fields = unsetValue();

  private TrackedValue<List<MethodDto>> methods = unsetValue();

  /**
   * Creates a new builder instance.
   *
   * @return new builder
   */
  public static EnumConstantDtoBuilder create() {
    return new EnumConstantDtoBuilder();
  }

  /** Creates an empty builder. */
  public EnumConstantDtoBuilder() {}

  /**
   * Initializes a builder from a DTO, copying collection containers but retaining references to
   * their elements.
   *
   * @param instance source DTO
   */
  public EnumConstantDtoBuilder(EnumConstantDto instance) {
    this.name = initialValue(instance.getName());
    this.arguments = initialValue(new ArrayList<>(instance.getArguments()));
    this.fields = initialValue(new ArrayList<>(instance.getFields()));
    this.methods = initialValue(new ArrayList<>(instance.getMethods()));
  }

  /**
   * Sets the constant name.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumConstantDtoBuilder.create().name("FAST");
   * }</pre>
   *
   * @param name constant name
   * @return this builder
   */
  public EnumConstantDtoBuilder name(String name) {
    this.name = changedValue(Objects.requireNonNull(name));
    return this;
  }

  /**
   * Adds a constructor argument as raw source expression.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumConstantDtoBuilder.create().name("FAST").argument("100");
   * }</pre>
   *
   * @param expression argument in source syntax, rendered verbatim
   * @return this builder
   */
  public EnumConstantDtoBuilder argument(String expression) {
    return argument(new ValueExpression(expression, ValueExpression.Kind.RAW));
  }

  /**
   * Adds a structured constructor argument expression.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumConstantDtoBuilder.create().name("FAST").argument(new ValueExpression("100", ValueExpression.Kind.RAW));
   * }</pre>
   *
   * @param expression argument expression
   * @return this builder
   */
  public EnumConstantDtoBuilder argument(ValueExpression expression) {
    List<ValueExpression> values = new ArrayList<>(arguments.valueOr(List.of()));
    values.add(Objects.requireNonNull(expression));
    this.arguments = changedValue(values);
    return this;
  }

  /**
   * Adds a field to the constant-specific class body.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumConstantDtoBuilder.create().name("FAST").field(ClassFieldDtoBuilder.create().fieldName("cache").fieldType(TypeNamePrimitive.INT).build());
   * }</pre>
   *
   * @param field body field
   * @return this builder
   */
  public EnumConstantDtoBuilder field(ClassFieldDto field) {
    List<ClassFieldDto> values = new ArrayList<>(fields.valueOr(List.of()));
    values.add(Objects.requireNonNull(field));
    this.fields = changedValue(values);
    return this;
  }

  /**
   * Adds a field to the constant-specific class body, configured in a consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumConstantDtoBuilder.create().name("FAST").field(f -> f.fieldName("cache").fieldType(TypeNamePrimitive.INT));
   * }</pre>
   *
   * @param consumer consumer of the field builder
   * @return this builder
   */
  public EnumConstantDtoBuilder field(Consumer<ClassFieldDtoBuilder> consumer) {
    ClassFieldDtoBuilder builder = ClassFieldDtoBuilder.create();
    consumer.accept(builder);
    return field(builder.build());
  }

  /**
   * Adds a method to the constant-specific class body.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumConstantDtoBuilder.create().name("FAST").method(MethodDtoBuilder.create().methodName("speed").build());
   * }</pre>
   *
   * @param method body method
   * @return this builder
   */
  public EnumConstantDtoBuilder method(MethodDto method) {
    List<MethodDto> values = new ArrayList<>(methods.valueOr(List.of()));
    values.add(Objects.requireNonNull(method));
    this.methods = changedValue(values);
    return this;
  }

  /**
   * Adds a method to the constant-specific class body, configured in a consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * EnumConstantDtoBuilder.create().name("FAST").method(m -> m.methodName("speed"));
   * }</pre>
   *
   * @param consumer consumer of the method builder
   * @return this builder
   */
  public EnumConstantDtoBuilder method(Consumer<MethodDtoBuilder> consumer) {
    MethodDtoBuilder builder = MethodDtoBuilder.create();
    consumer.accept(builder);
    return method(builder.build());
  }

  /**
   * Builds the enum constant.
   *
   * @return the configured {@link EnumConstantDto}
   */
  @Override
  public EnumConstantDto build() {
    EnumConstantDto result = new EnumConstantDto();
    name.ifSet(result::setName);
    arguments.ifSet(values -> values.forEach(result::addArgument));
    fields.ifSet(values -> values.forEach(result::addField));
    methods.ifSet(values -> values.forEach(result::addMethod));
    return result;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    EnumConstantDtoBuilder that = (EnumConstantDtoBuilder) o;
    return new EqualsBuilder()
        .append(name, that.name)
        .append(arguments, that.arguments)
        .append(fields, that.fields)
        .append(methods, that.methods)
        .isEquals();
  }

  @Override
  public int hashCode() {
    return new HashCodeBuilder(17, 37)
        .append(name)
        .append(arguments)
        .append(fields)
        .append(methods)
        .toHashCode();
  }

  /**
   * Returns a string representation of this builder, including the state of each tracked value.
   *
   * @return string representation of the builder
   */
  @Override
  public String toString() {
    return new ToStringBuilder(this)
        .append("name", name)
        .append("arguments", arguments)
        .append("fields", fields)
        .append("methods", methods)
        .toString();
  }

  /** Interface that can be implemented by the DTO to provide fluent modification methods. */
  public interface With {
    /**
     * Initializes a builder from an instance of this class, applies modifications and returns the
     * new built object.
     *
     * @param consumer consumer to apply modifications
     * @return the modified instance
     */
    default EnumConstantDto with(Consumer<EnumConstantDtoBuilder> consumer) {
      EnumConstantDtoBuilder builder = with();
      consumer.accept(builder);
      return builder.build();
    }

    /**
     * Creates a builder initialized from this instance.
     *
     * @return a builder initialized with this instance's values
     */
    default EnumConstantDtoBuilder with() {
      try {
        return new EnumConstantDtoBuilder(EnumConstantDto.class.cast(this));
      } catch (ClassCastException ex) {
        throw new IllegalArgumentException(
            "The interface 'EnumConstantDtoBuilder.With' should only be implemented by classes, which could be casted to 'EnumConstantDto'",
            ex);
      }
    }
  }
}

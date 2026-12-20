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
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.javahelpers.codegen.builders.ArrayListBuilder;
import org.javahelpers.codegen.builders.IBuilderBase;
import org.javahelpers.codegen.builders.TrackedValue;

/**
 * Builder for {@code org.javahelpers.codegen.model.type.GenericParameterDto}.
 *
 * <p>This builder provides a fluent API for creating instances of
 * org.javahelpers.codegen.model.type.GenericParameterDto with method chaining and validation. Use
 * the static {@code create()} method to obtain a new builder instance, configure the desired
 * properties using the setter methods, and then call {@code build()} to create the final DTO.
 *
 * <p>The example builds independent alternatives so each overload keeps its own result. Each chain
 * retains its result rather than overwriting an earlier choice.
 *
 * <h4>Example:</h4>
 *
 * <pre>{@code
 * GenericParameterDto result =
 *     GenericParameterDtoBuilder.create()
 *         .name("T")
 *         .build();
 * GenericParameterDto alternative1 =
 *     GenericParameterDtoBuilder.create()
 *         .name("T")
 *         .conditional(
 *             () -> Boolean.getBoolean("person.usePersonTypeParameter"), b -> b.name("P"))
 *         .upperBound(TypeName.of(Number.class))
 *         .build();
 * GenericParameterDto alternative2 =
 *     GenericParameterDtoBuilder.create()
 *         .conditional(
 *             () -> Boolean.getBoolean("person.usePersonTypeParameter"),
 *             b -> b.name("P"),
 *             b -> b.name("T"))
 *         .upperBound(Number.class)
 *         .build();
 * GenericParameterDto alternative3 =
 *     GenericParameterDtoBuilder.create()
 *         .name(sb -> sb.append("T"))
 *         .upperBounds(TypeName.of(Number.class))
 *         .build();
 * GenericParameterDto alternative4 =
 *     GenericParameterDtoBuilder.create()
 *         .name(() -> "T")
 *         .upperBounds(Number.class)
 *         .build();
 * GenericParameterDto alternative5 =
 *     GenericParameterDtoBuilder.create()
 *         .name("%s", "T")
 *         .upperBounds(b -> b.add(TypeName.of(Number.class)))
 *         .build();
 * GenericParameterDto alternative6 =
 *     GenericParameterDtoBuilder.create()
 *         .name("T")
 *         .upperBounds(() -> List.of(TypeName.of(Number.class)))
 *         .build();
 * GenericParameterDto alternative7 =
 *     GenericParameterDtoBuilder.create()
 *         .name("T")
 *         .upperBounds(List.of(TypeName.of(Number.class)))
 *         .build();
 * GenericParameterDto fresh =
 *     new GenericParameterDtoBuilder()
 *         .name("T")
 *         .build();
 * GenericParameterDto copy =
 *     new GenericParameterDtoBuilder(result)
 *         .build();
 * GenericParameterDto updated =
 *     result
 *         .with(b -> b.name("P"));
 * GenericParameterDto edited =
 *     result
 *         .with()
 *         .name("P")
 *         .build();
 * }</pre>
 */
public class GenericParameterDtoBuilder implements IBuilderBase<GenericParameterDto> {

  /** Tracked value for <code>name</code>: the name to set (e.g., "T", "K", "V"). */
  private TrackedValue<String> name = unsetValue();

  /** Tracked value for <code>upperBounds</code>: the replacement collection (not null). */
  private TrackedValue<List<TypeName>> upperBounds = unsetValue();

  /**
   * Creating a new builder for {@code org.javahelpers.codegen.model.type.GenericParameterDto}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * GenericParameterDto result =
   *     GenericParameterDtoBuilder.create()
   *         .name("T")
   *         .build();
   * }</pre>
   *
   * @return builder for {@code org.javahelpers.codegen.model.type.GenericParameterDto}
   */
  public static GenericParameterDtoBuilder create() {
    return new GenericParameterDtoBuilder();
  }

  /**
   * Empty constructor of builder for {@code
   * org.javahelpers.codegen.model.type.GenericParameterDto}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * GenericParameterDto result =
   *     new GenericParameterDtoBuilder()
   *         .name("T")
   *         .build();
   * }</pre>
   */
  public GenericParameterDtoBuilder() {}

  /**
   * Initialisation of builder for {@code org.javahelpers.codegen.model.type.GenericParameterDto} by
   * a instance.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * GenericParameterDto person =
   *     GenericParameterDtoBuilder.create()
   *         .name("T")
   *         .build();
   * GenericParameterDto copy =
   *     new GenericParameterDtoBuilder(person)
   *         .build();
   * }</pre>
   *
   * @param instance object instance for initialisiation
   */
  public GenericParameterDtoBuilder(GenericParameterDto instance) {
    this.name = initialValue(instance.getName());
    this.upperBounds = initialValue(instance.getUpperBounds());
  }

  /**
   * Conditionally applies builder modifications if the condition is true.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * GenericParameterDto result =
   *     GenericParameterDtoBuilder.create()
   *         .name("T")
   *         .conditional(
   *             () -> Boolean.getBoolean("person.usePersonTypeParameter"), b -> b.name("P"))
   *         .build();
   * }</pre>
   *
   * @param condition the condition to evaluate
   * @param yesCondition the consumer to apply if condition is true
   * @return this builder instance
   */
  public GenericParameterDtoBuilder conditional(
      BooleanSupplier condition, Consumer<GenericParameterDtoBuilder> yesCondition) {
    return conditional(condition, yesCondition, null);
  }

  /**
   * Conditionally applies builder modifications based on a condition evaluation.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * GenericParameterDto result =
   *     GenericParameterDtoBuilder.create()
   *         .conditional(
   *             () -> Boolean.getBoolean("person.usePersonTypeParameter"),
   *             b -> b.name("P"),
   *             b -> b.name("T"))
   *         .build();
   * }</pre>
   *
   * @param condition the condition to evaluate
   * @param trueCase the consumer to apply if condition is true
   * @param falseCase the consumer to apply if condition is false (can be null)
   * @return this builder instance
   */
  public GenericParameterDtoBuilder conditional(
      BooleanSupplier condition,
      Consumer<GenericParameterDtoBuilder> trueCase,
      Consumer<GenericParameterDtoBuilder> falseCase) {
    if (condition.getAsBoolean()) {
      trueCase.accept(this);
    } else if (falseCase != null) {
      falseCase.accept(this);
    }
    return this;
  }

  /**
   * Sets the value for <code>name</code> by executing the provided consumer.
   *
   * <p>Generated from setter {@link GenericParameterDto#setName(String) setName(String name)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * GenericParameterDto result =
   *     GenericParameterDtoBuilder.create()
   *         .name(sb -> sb.append("T"))
   *         .build();
   * }</pre>
   *
   * @param nameStringBuilderConsumer consumer providing an instance of the name to set (e.g., "T",
   *     "K", "V")
   * @return current instance of builder
   */
  public GenericParameterDtoBuilder name(Consumer<StringBuilder> nameStringBuilderConsumer) {
    StringBuilder builder = new StringBuilder();
    nameStringBuilderConsumer.accept(builder);
    this.name = changedValue(builder.toString());
    return this;
  }

  /**
   * Sets the value for <code>name</code> by invoking the provided supplier.
   *
   * <p>Generated from setter {@link GenericParameterDto#setName(String) setName(String name)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * GenericParameterDto result =
   *     GenericParameterDtoBuilder.create()
   *         .name(() -> "T")
   *         .build();
   * }</pre>
   *
   * @param nameSupplier supplier for the name to set (e.g., "T", "K", "V")
   * @return current instance of builder
   */
  public GenericParameterDtoBuilder name(Supplier<String> nameSupplier) {
    this.name = changedValue(nameSupplier.get());
    return this;
  }

  /**
   * Sets the String value for <code>name</code> by using String.format(format, args). See {@link
   * String#format(String, Object...)} for details.
   *
   * <p>Generated from setter {@link GenericParameterDto#setName(String) setName(String name)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * GenericParameterDto result =
   *     GenericParameterDtoBuilder.create()
   *         .name("%s", "T")
   *         .build();
   * }</pre>
   *
   * @param format A format string
   * @param args Arguments referenced by the format specifiers in the format string.
   * @return current instance of builder
   */
  public GenericParameterDtoBuilder name(String format, Object... args) {
    this.name = changedValue(String.format(format, args));
    return this;
  }

  /**
   * Sets the value for <code>name</code>.
   *
   * <p>Generated from setter {@link GenericParameterDto#setName(String) setName(String name)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * GenericParameterDto result =
   *     GenericParameterDtoBuilder.create()
   *         .name("T")
   *         .build();
   * }</pre>
   *
   * @param name the name to set (e.g., "T", "K", "V")
   * @return current instance of builder
   */
  public GenericParameterDtoBuilder name(String name) {
    this.name = changedValue(name);
    return this;
  }

  /**
   * Adds a single element to <code>upperBounds</code>.
   *
   * <p>Configures {@link GenericParameterDto#getUpperBounds()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * GenericParameterDto result =
   *     GenericParameterDtoBuilder.create()
   *         .name("T")
   *         .upperBound(TypeName.of(Number.class))
   *         .build();
   * }</pre>
   *
   * @param element the element to add
   * @return current instance of builder
   */
  public GenericParameterDtoBuilder upperBound(TypeName element) {
    List<TypeName> newCollection;
    if (this.upperBounds.isSet()) {
      newCollection = new ArrayList<>(this.upperBounds.value());
    } else {
      newCollection = new ArrayList<>();
    }
    newCollection.add(element);
    this.upperBounds = changedValue(newCollection);
    return this;
  }

  /**
   * Sets <code>upperBound</code> by class.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * GenericParameterDto result =
   *     GenericParameterDtoBuilder.create()
   *         .name("T")
   *         .upperBound(Number.class)
   *         .build();
   * }</pre>
   *
   * @param element the class to set as <code>upperBound</code>
   * @return fluent {@code builder} instance
   */
  public GenericParameterDtoBuilder upperBound(Class<?> element) {
    return upperBound(TypeName.of(element));
  }

  /**
   * Sets the value for <code>upperBounds</code>.
   *
   * <p>Configures {@link GenericParameterDto#getUpperBounds()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * GenericParameterDto result =
   *     GenericParameterDtoBuilder.create()
   *         .name("T")
   *         .upperBounds(TypeName.of(Number.class))
   *         .build();
   * }</pre>
   *
   * @param upperBounds the replacement collection (not null)
   * @return current instance of builder
   */
  public GenericParameterDtoBuilder upperBounds(TypeName... upperBounds) {
    this.upperBounds = changedValue(List.of(upperBounds));
    return this;
  }

  /**
   * Sets the replacement collection of upper bounds from classes.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * GenericParameterDto result =
   *     GenericParameterDtoBuilder.create()
   *         .name("T")
   *         .upperBounds(Number.class)
   *         .build();
   * }</pre>
   *
   * @param upperBounds the classes to use as upper bounds
   * @return this builder instance
   */
  public GenericParameterDtoBuilder upperBounds(Class<?>... upperBounds) {
    return upperBounds(Arrays.stream(upperBounds).map(TypeName::of).toList());
  }

  /**
   * Sets the value for <code>upperBounds</code> using a builder consumer that produces the value.
   *
   * <p>Configures {@link GenericParameterDto#getUpperBounds()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * GenericParameterDto result =
   *     GenericParameterDtoBuilder.create()
   *         .name("T")
   *         .upperBounds(b -> b.add(TypeName.of(Number.class)))
   *         .build();
   * }</pre>
   *
   * @param upperBoundsBuilderConsumer consumer providing an instance of a builder for the
   *     replacement collection (not null)
   * @return current instance of builder
   */
  public GenericParameterDtoBuilder upperBounds(
      Consumer<ArrayListBuilder<TypeName>> upperBoundsBuilderConsumer) {
    ArrayListBuilder<TypeName> builder =
        this.upperBounds.isSet()
            ? new ArrayListBuilder<TypeName>(this.upperBounds.value())
            : new ArrayListBuilder<TypeName>();
    upperBoundsBuilderConsumer.accept(builder);
    this.upperBounds = changedValue(builder.build());
    return this;
  }

  /**
   * Sets the value for <code>upperBounds</code> by invoking the provided supplier.
   *
   * <p>Configures {@link GenericParameterDto#getUpperBounds()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * GenericParameterDto result =
   *     GenericParameterDtoBuilder.create()
   *         .name("T")
   *         .upperBounds(() -> List.of(TypeName.of(Number.class)))
   *         .build();
   * }</pre>
   *
   * @param upperBoundsSupplier supplier for the replacement collection (not null)
   * @return current instance of builder
   */
  public GenericParameterDtoBuilder upperBounds(Supplier<List<TypeName>> upperBoundsSupplier) {
    this.upperBounds = changedValue(upperBoundsSupplier.get());
    return this;
  }

  /**
   * Sets the value for <code>upperBounds</code>.
   *
   * <p>Configures {@link GenericParameterDto#getUpperBounds()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * GenericParameterDto result =
   *     GenericParameterDtoBuilder.create()
   *         .name("T")
   *         .upperBounds(List.of(TypeName.of(Number.class)))
   *         .build();
   * }</pre>
   *
   * @param upperBounds the replacement collection (not null)
   * @return current instance of builder
   */
  public GenericParameterDtoBuilder upperBounds(List<TypeName> upperBounds) {
    this.upperBounds = changedValue(upperBounds);
    return this;
  }

  /**
   * Builds the configured DTO instance.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * GenericParameterDto result =
   *     GenericParameterDtoBuilder.create()
   *         .name("T")
   *         .build();
   * }</pre>
   */
  @Override
  public GenericParameterDto build() {
    GenericParameterDto result = new GenericParameterDto();
    this.name.ifSet(result::setName);
    this.upperBounds.ifSet(
        values -> result.getUpperBounds().addAll(Objects.requireNonNull(values)));
    return result;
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
    GenericParameterDtoBuilder that = (GenericParameterDtoBuilder) o;
    return new EqualsBuilder()
        .append(name, that.name)
        .append(upperBounds, that.upperBounds)
        .isEquals();
  }

  @Override
  /** {@inheritDoc} */
  public int hashCode() {
    return new HashCodeBuilder(17, 37).append(name).append(upperBounds).toHashCode();
  }

  /**
   * Returns a string representation of this builder, including the state of each tracked field.
   *
   * @return string representation of the builder
   */
  @Override
  public String toString() {
    return new ToStringBuilder(this)
        .append("name", this.name)
        .append("upperBounds", this.upperBounds)
        .toString();
  }

  /** Interface that can be implemented by the DTO to provide fluent modification methods. */
  public interface With {
    /**
     * Initializes a builder from an instance of this class, using methods of this builder to change
     * values and returns the new built object.
     *
     * <h4>Example:</h4>
     *
     * <pre>{@code
     * GenericParameterDto person =
     *     GenericParameterDtoBuilder.create()
     *         .name("T")
     *         .build();
     * GenericParameterDto updated =
     *     person
     *         .with(b -> b.name("P"));
     * }</pre>
     *
     * @param b the consumer to apply modifications
     * @return the modified instance
     */
    default GenericParameterDto with(Consumer<GenericParameterDtoBuilder> b) {
      GenericParameterDtoBuilder builder;
      try {
        builder = new GenericParameterDtoBuilder(GenericParameterDto.class.cast(this));
      } catch (ClassCastException ex) {
        throw new IllegalArgumentException(
            "The interface 'GenericParameterDtoBuilder.With' should only be implemented by classes, which could be casted to 'GenericParameterDto'",
            ex);
      }
      b.accept(builder);
      return builder.build();
    }

    /**
     * Creates a builder initialized from this instance.
     *
     * <h4>Example:</h4>
     *
     * <pre>{@code
     * GenericParameterDto person =
     *     GenericParameterDtoBuilder.create()
     *         .name("T")
     *         .build();
     * GenericParameterDto edited =
     *     person
     *         .with()
     *         .name("P")
     *         .build();
     * }</pre>
     *
     * @return a builder initialized with this instance's values
     */
    default GenericParameterDtoBuilder with() {
      try {
        return new GenericParameterDtoBuilder(GenericParameterDto.class.cast(this));
      } catch (ClassCastException ex) {
        throw new IllegalArgumentException(
            "The interface 'GenericParameterDtoBuilder.With' should only be implemented by classes, which could be casted to 'GenericParameterDto'",
            ex);
      }
    }
  }
}

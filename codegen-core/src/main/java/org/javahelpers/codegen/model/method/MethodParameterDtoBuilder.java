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

package org.javahelpers.codegen.model.method;

import static org.javahelpers.codegen.builders.TrackedValue.changedValue;
import static org.javahelpers.codegen.builders.TrackedValue.initialValue;
import static org.javahelpers.codegen.builders.TrackedValue.unsetValue;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.javahelpers.codegen.builders.IBuilderBase;
import org.javahelpers.codegen.builders.TrackedValue;
import org.javahelpers.codegen.model.annotation.AnnotationDto;
import org.javahelpers.codegen.model.annotation.AnnotationDtoBuilder;
import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.codegen.model.type.TypeNameArray;
import org.javahelpers.codegen.model.type.TypeNameGeneric;
import org.javahelpers.codegen.model.type.TypeNameList;
import org.javahelpers.codegen.model.type.TypeNameMap;
import org.javahelpers.codegen.model.type.TypeNameSet;

/**
 * Builder for {@code org.javahelpers.codegen.model.method.MethodParameterDto}.
 *
 * <p>This builder provides a fluent API for creating instances of
 * org.javahelpers.codegen.model.method.MethodParameterDto with method chaining and validation. Use
 * the static {@code create()} method to obtain a new builder instance, configure the desired
 * properties using the setter methods, and then call {@code build()} to create the final DTO.
 *
 * <p>The example shows alternative overloads on one builder, then builds and copies the result.
 * Collection replacements select the final contents after the additive overload examples.
 *
 * <h4>Example:</h4>
 *
 * <pre>{@code
 * MethodParameterDto result =
 *     MethodParameterDtoBuilder.create()
 *         .parameterName("name")
 *         .parameterTypeName(String.class)
 *         .annotation(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build())
 *         .annotation(Deprecated.class)
 *         .annotation("java.lang", "Deprecated")
 *         .annotation(b -> b.annotationType(Deprecated.class))
 *         .annotations(b -> b.annotationType(Deprecated.class))
 *         .annotations(
 *             () -> List.of(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build()))
 *         .annotations(
 *             List.of(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build()))
 *         .conditional(
 *             () -> true,
 *             b -> {
 *               b.parameterName("name");
 *               b.parameterTypeName(String.class);
 *             })
 *         .conditional(
 *             () -> true,
 *             b -> {
 *               b.parameterName("name");
 *               b.parameterTypeName(String.class);
 *             },
 *             b -> {
 *               b.parameterName("name");
 *               b.parameterTypeName(String.class);
 *             })
 *         .parameterName(sb -> sb.append("name"))
 *         .parameterName(() -> "name")
 *         .parameterName("%s", "name")
 *         .parameterName("name")
 *         .parameterTypeName(() -> new TypeName("org.example", "Person"))
 *         .parameterTypeName(new TypeName("org.example", "Person"))
 *         .parameterTypeName(String.class)
 *         .parameterTypeName("org.example", "Person")
 *         .parameterTypeNameArray(String.class)
 *         .parameterTypeNameArray(new TypeName("org.example", "Person"))
 *         .parameterTypeNameGeneric(ArrayList.class, String.class)
 *         .parameterTypeNameGeneric(
 *             TypeName.of(ArrayList.class), new TypeName("org.example", "Person"))
 *         .parameterTypeNameList(String.class)
 *         .parameterTypeNameList(new TypeName("org.example", "Person"))
 *         .parameterTypeNameMap(String.class, String.class)
 *         .parameterTypeNameMap(
 *             new TypeName("org.example", "Person"), new TypeName("org.example", "Person"))
 *         .parameterTypeNameSet(String.class)
 *         .parameterTypeNameSet(new TypeName("org.example", "Person"))
 *         .build();
 * MethodParameterDto empty =
 *     new MethodParameterDtoBuilder()
 *         .parameterName("name")
 *         .parameterTypeName(String.class)
 *         .build();
 * MethodParameterDto copy =
 *     new MethodParameterDtoBuilder(result)
 *         .build();
 * MethodParameterDto updated =
 *     result.with(
 *         b -> {
 *           b.parameterName("name");
 *           b.parameterTypeName(String.class);
 *         });
 * MethodParameterDto editing =
 *     result.with()
 *         .build();
 * }</pre>
 */
public class MethodParameterDtoBuilder implements IBuilderBase<MethodParameterDto> {

  /** Tracked value for <code>annotations</code>: the replacement collection (not null). */
  private TrackedValue<List<AnnotationDto>> annotations = unsetValue();

  /** Tracked value for <code>parameterName</code>: parameter name. */
  private TrackedValue<String> parameterName = unsetValue();

  /** Tracked value for <code>parameterTypeName</code>: type of parameter. */
  private TrackedValue<TypeName> parameterTypeName = unsetValue();

  /**
   * Creating a new builder for {@code org.javahelpers.codegen.model.method.MethodParameterDto}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .build();
   * }</pre>
   *
   * @return builder for {@code org.javahelpers.codegen.model.method.MethodParameterDto}
   */
  public static MethodParameterDtoBuilder create() {
    return new MethodParameterDtoBuilder();
  }

  /**
   * Empty constructor of builder for {@code
   * org.javahelpers.codegen.model.method.MethodParameterDto}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     new MethodParameterDtoBuilder()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .build();
   * }</pre>
   */
  public MethodParameterDtoBuilder() {}

  /**
   * Initialisation of builder for {@code org.javahelpers.codegen.model.method.MethodParameterDto}
   * by a instance.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     new MethodParameterDtoBuilder(
   *         MethodParameterDtoBuilder.create()
   *             .parameterName("name")
   *             .parameterTypeName(String.class)
   *             .build())
   *         .build();
   * }</pre>
   *
   * @param instance object instance for initialisiation
   */
  public MethodParameterDtoBuilder(MethodParameterDto instance) {
    this.annotations = initialValue(instance.getAnnotations());
    this.parameterName = initialValue(instance.getParameterName());
    this.parameterTypeName = initialValue(instance.getParameterType());
  }

  /**
   * Adds a single element to <code>annotations</code>.
   *
   * <p>Configures {@link MethodParameterDto#getAnnotations()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .annotation(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build())
   *         .build();
   * }</pre>
   *
   * @param element the element to add
   * @return current instance of builder
   */
  public MethodParameterDtoBuilder annotation(AnnotationDto element) {
    List<AnnotationDto> newCollection;
    if (this.annotations.isSet()) {
      newCollection = new ArrayList<>(this.annotations.value());
    } else {
      newCollection = new ArrayList<>();
    }
    newCollection.add(element);
    this.annotations = changedValue(newCollection);
    return this;
  }

  /**
   * Adds one annotation of the given type to <code>annotations</code>.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .annotation(Deprecated.class)
   *         .build();
   * }</pre>
   *
   * @param annotationType the annotation type (not null)
   * @return current instance of builder
   */
  public MethodParameterDtoBuilder annotation(Class<?> annotationType) {
    return annotation(AnnotationDtoBuilder.create().annotationType(annotationType).build());
  }

  /**
   * Adds one annotation of the given type to <code>annotations</code>.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .annotation("java.lang", "Deprecated")
   *         .build();
   * }</pre>
   *
   * @param packageName package of the annotation type
   * @param className simple name of the annotation type
   * @return current instance of builder
   */
  public MethodParameterDtoBuilder annotation(String packageName, String className) {
    return annotation(AnnotationDtoBuilder.create().annotationType(packageName, className).build());
  }

  /**
   * Appends one element to <code>annotations</code>, configured through its builder.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .annotation(b -> b.annotationType(Deprecated.class))
   *         .build();
   * }</pre>
   *
   * @param annotationBuilderConsumer consumer configuring the new element (not null)
   * @return current instance of builder
   */
  public MethodParameterDtoBuilder annotation(
      Consumer<AnnotationDtoBuilder> annotationBuilderConsumer) {
    AnnotationDtoBuilder elementBuilder = AnnotationDtoBuilder.create();
    annotationBuilderConsumer.accept(elementBuilder);
    return annotation(elementBuilder.build());
  }

  /**
   * Appends elements to <code>annotations</code>, each configured through its builder.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .annotations(b -> b.annotationType(Deprecated.class))
   *         .build();
   * }</pre>
   *
   * @param annotationBuilderConsumers consumers configuring the new elements (not null)
   * @return current instance of builder
   */
  @SafeVarargs
  public final MethodParameterDtoBuilder annotations(
      Consumer<AnnotationDtoBuilder>... annotationBuilderConsumers) {
    for (Consumer<AnnotationDtoBuilder> consumer : annotationBuilderConsumers) {
      annotation(consumer);
    }
    return this;
  }

  /**
   * Sets the value for <code>annotations</code> by invoking the provided supplier.
   *
   * <p>Configures {@link MethodParameterDto#getAnnotations()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .annotations(
   *             () -> List.of(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build()))
   *         .build();
   * }</pre>
   *
   * @param annotationsSupplier supplier for the replacement collection (not null)
   * @return current instance of builder
   */
  public MethodParameterDtoBuilder annotations(Supplier<List<AnnotationDto>> annotationsSupplier) {
    this.annotations = changedValue(annotationsSupplier.get());
    return this;
  }

  /**
   * Sets the value for <code>annotations</code>.
   *
   * <p>Configures {@link MethodParameterDto#getAnnotations()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .annotations(
   *             List.of(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build()))
   *         .build();
   * }</pre>
   *
   * @param annotations the replacement collection (not null)
   * @return current instance of builder
   */
  public MethodParameterDtoBuilder annotations(List<AnnotationDto> annotations) {
    this.annotations = changedValue(annotations);
    return this;
  }

  /**
   * Conditionally applies builder modifications if the condition is true.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .conditional(
   *             () -> true,
   *             b -> {
   *               b.parameterName("name");
   *               b.parameterTypeName(String.class);
   *             })
   *         .build();
   * }</pre>
   *
   * @param condition the condition to evaluate
   * @param yesCondition the consumer to apply if condition is true
   * @return this builder instance
   */
  public MethodParameterDtoBuilder conditional(
      BooleanSupplier condition, Consumer<MethodParameterDtoBuilder> yesCondition) {
    return conditional(condition, yesCondition, null);
  }

  /**
   * Conditionally applies builder modifications based on a condition evaluation.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .conditional(
   *             () -> true,
   *             b -> {
   *               b.parameterName("name");
   *               b.parameterTypeName(String.class);
   *             },
   *             b -> {
   *               b.parameterName("name");
   *               b.parameterTypeName(String.class);
   *             })
   *         .build();
   * }</pre>
   *
   * @param condition the condition to evaluate
   * @param trueCase the consumer to apply if condition is true
   * @param falseCase the consumer to apply if condition is false (can be null)
   * @return this builder instance
   */
  public MethodParameterDtoBuilder conditional(
      BooleanSupplier condition,
      Consumer<MethodParameterDtoBuilder> trueCase,
      Consumer<MethodParameterDtoBuilder> falseCase) {
    if (condition.getAsBoolean()) {
      trueCase.accept(this);
    } else if (falseCase != null) {
      falseCase.accept(this);
    }
    return this;
  }

  /**
   * Sets the value for <code>parameterName</code> by executing the provided consumer.
   *
   * <p>Generated from setter {@link MethodParameterDto#setParameterName(String)
   * setParameterName(String parameterName)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .parameterName(sb -> sb.append("name"))
   *         .build();
   * }</pre>
   *
   * @param parameterNameStringBuilderConsumer consumer providing an instance of parameter name
   * @return current instance of builder
   */
  public MethodParameterDtoBuilder parameterName(
      Consumer<StringBuilder> parameterNameStringBuilderConsumer) {
    StringBuilder builder = new StringBuilder();
    parameterNameStringBuilderConsumer.accept(builder);
    this.parameterName = changedValue(builder.toString());
    return this;
  }

  /**
   * Sets the value for <code>parameterName</code> by invoking the provided supplier.
   *
   * <p>Generated from setter {@link MethodParameterDto#setParameterName(String)
   * setParameterName(String parameterName)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .parameterName(() -> "name")
   *         .build();
   * }</pre>
   *
   * @param parameterNameSupplier supplier for parameter name
   * @return current instance of builder
   */
  public MethodParameterDtoBuilder parameterName(Supplier<String> parameterNameSupplier) {
    this.parameterName = changedValue(parameterNameSupplier.get());
    return this;
  }

  /**
   * Sets the String value for <code>parameterName</code> by using String.format(format, args). See
   * {@link String#format(String, Object...)} for details.
   *
   * <p>Generated from setter {@link MethodParameterDto#setParameterName(String)
   * setParameterName(String parameterName)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .parameterName("%s", "name")
   *         .build();
   * }</pre>
   *
   * @param format A format string
   * @param args Arguments referenced by the format specifiers in the format string.
   * @return current instance of builder
   */
  public MethodParameterDtoBuilder parameterName(String format, Object... args) {
    this.parameterName = changedValue(String.format(format, args));
    return this;
  }

  /**
   * Sets the value for <code>parameterName</code>.
   *
   * <p>Generated from setter {@link MethodParameterDto#setParameterName(String)
   * setParameterName(String parameterName)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .parameterName("name")
   *         .build();
   * }</pre>
   *
   * @param parameterName parameter name
   * @return current instance of builder
   */
  public MethodParameterDtoBuilder parameterName(String parameterName) {
    this.parameterName = changedValue(parameterName);
    return this;
  }

  /**
   * Sets the value for <code>parameterTypeName</code> by invoking the provided supplier.
   *
   * <p>Generated from setter {@link MethodParameterDto#setParameterTypeName(TypeName)
   * setParameterTypeName(TypeName parameterTypeName)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .parameterTypeName(() -> new TypeName("org.example", "Person"))
   *         .build();
   * }</pre>
   *
   * @param parameterTypeNameSupplier supplier for type of parameter
   * @return current instance of builder
   */
  public MethodParameterDtoBuilder parameterTypeName(Supplier<TypeName> parameterTypeNameSupplier) {
    this.parameterTypeName = changedValue(parameterTypeNameSupplier.get());
    return this;
  }

  /**
   * Sets the value for <code>parameterTypeName</code>.
   *
   * <p>Generated from setter {@link MethodParameterDto#setParameterTypeName(TypeName)
   * setParameterTypeName(TypeName parameterTypeName)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .parameterTypeName(new TypeName("org.example", "Person"))
   *         .build();
   * }</pre>
   *
   * @param parameterTypeName type of parameter
   * @return current instance of builder
   */
  public MethodParameterDtoBuilder parameterTypeName(TypeName parameterTypeName) {
    this.parameterTypeName = changedValue(parameterTypeName);
    return this;
  }

  /**
   * Sets <code>parameterTypeName</code> by class.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .parameterTypeName(String.class)
   *         .build();
   * }</pre>
   *
   * @param parameterTypeName the class to set as <code>parameterTypeName</code>
   * @return fluent {@code builder} instance
   */
  public MethodParameterDtoBuilder parameterTypeName(Class<?> parameterTypeName) {
    return parameterTypeName(TypeName.of(parameterTypeName));
  }

  /**
   * Sets the value for <code>parameterTypeName</code> from package and class name.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .parameterTypeName("org.example", "Person")
   *         .build();
   * }</pre>
   *
   * @param packageName the package of the type
   * @param className the simple name of the type
   * @return current instance of builder
   */
  public MethodParameterDtoBuilder parameterTypeName(String packageName, String className) {
    return parameterTypeName(new TypeName(packageName, className));
  }

  /**
   * Sets <code>parameterTypeName</code> to a TypeNameArray built from the given array component
   * type.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .parameterTypeNameArray(String.class)
   *         .build();
   * }</pre>
   *
   * @param innerClass the array component type
   * @return fluent {@code builder} instance
   */
  public MethodParameterDtoBuilder parameterTypeNameArray(Class<?> innerClass) {
    return parameterTypeName(TypeNameArray.of(innerClass));
  }

  /**
   * Sets <code>parameterTypeName</code> to a TypeNameArray built from the given array component
   * type.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .parameterTypeNameArray(new TypeName("org.example", "Person"))
   *         .build();
   * }</pre>
   *
   * @param innerType the array component type
   * @return fluent {@code builder} instance
   */
  public MethodParameterDtoBuilder parameterTypeNameArray(TypeName innerType) {
    return parameterTypeName(TypeNameArray.of(innerType));
  }

  /**
   * Sets <code>parameterTypeName</code> to a TypeNameGeneric built from the given generic outer
   * type and type arguments.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .parameterTypeNameGeneric(ArrayList.class, String.class)
   *         .build();
   * }</pre>
   *
   * @param outerType the generic outer type and type arguments
   * @param innerTypeArguments the generic outer type and type arguments
   * @return fluent {@code builder} instance
   */
  public MethodParameterDtoBuilder parameterTypeNameGeneric(
      Class<?> outerType, Class<?>... innerTypeArguments) {
    return parameterTypeName(TypeNameGeneric.of(outerType, innerTypeArguments));
  }

  /**
   * Sets <code>parameterTypeName</code> to a TypeNameGeneric built from the given generic outer
   * type and type arguments.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .parameterTypeNameGeneric(
   *             TypeName.of(ArrayList.class), new TypeName("org.example", "Person"))
   *         .build();
   * }</pre>
   *
   * @param outerType the generic outer type and type arguments
   * @param innerTypeArguments the generic outer type and type arguments
   * @return fluent {@code builder} instance
   */
  public MethodParameterDtoBuilder parameterTypeNameGeneric(
      TypeName outerType, TypeName... innerTypeArguments) {
    return parameterTypeName(TypeNameGeneric.of(outerType, innerTypeArguments));
  }

  /**
   * Sets <code>parameterTypeName</code> to a TypeNameList built from the given list element type.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .parameterTypeNameList(String.class)
   *         .build();
   * }</pre>
   *
   * @param elementClass the list element type
   * @return fluent {@code builder} instance
   */
  public MethodParameterDtoBuilder parameterTypeNameList(Class<?> elementClass) {
    return parameterTypeName(TypeNameList.of(elementClass));
  }

  /**
   * Sets <code>parameterTypeName</code> to a TypeNameList built from the given list element type.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .parameterTypeNameList(new TypeName("org.example", "Person"))
   *         .build();
   * }</pre>
   *
   * @param elementType the list element type
   * @return fluent {@code builder} instance
   */
  public MethodParameterDtoBuilder parameterTypeNameList(TypeName elementType) {
    return parameterTypeName(TypeNameList.of(elementType));
  }

  /**
   * Sets <code>parameterTypeName</code> to a TypeNameMap built from the given map key and value
   * types.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .parameterTypeNameMap(String.class, String.class)
   *         .build();
   * }</pre>
   *
   * @param keyClass the map key and value types
   * @param valueClass the map key and value types
   * @return fluent {@code builder} instance
   */
  public MethodParameterDtoBuilder parameterTypeNameMap(Class<?> keyClass, Class<?> valueClass) {
    return parameterTypeName(TypeNameMap.of(keyClass, valueClass));
  }

  /**
   * Sets <code>parameterTypeName</code> to a TypeNameMap built from the given map key and value
   * types.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .parameterTypeNameMap(
   *             new TypeName("org.example", "Person"), new TypeName("org.example", "Person"))
   *         .build();
   * }</pre>
   *
   * @param keyType the map key and value types
   * @param valueType the map key and value types
   * @return fluent {@code builder} instance
   */
  public MethodParameterDtoBuilder parameterTypeNameMap(TypeName keyType, TypeName valueType) {
    return parameterTypeName(TypeNameMap.of(keyType, valueType));
  }

  /**
   * Sets <code>parameterTypeName</code> to a TypeNameSet built from the given set element type.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .parameterTypeNameSet(String.class)
   *         .build();
   * }</pre>
   *
   * @param elementClass the set element type
   * @return fluent {@code builder} instance
   */
  public MethodParameterDtoBuilder parameterTypeNameSet(Class<?> elementClass) {
    return parameterTypeName(TypeNameSet.of(elementClass));
  }

  /**
   * Sets <code>parameterTypeName</code> to a TypeNameSet built from the given set element type.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .parameterTypeNameSet(new TypeName("org.example", "Person"))
   *         .build();
   * }</pre>
   *
   * @param elementType the set element type
   * @return fluent {@code builder} instance
   */
  public MethodParameterDtoBuilder parameterTypeNameSet(TypeName elementType) {
    return parameterTypeName(TypeNameSet.of(elementType));
  }

  /**
   * Builds the configured DTO instance.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * MethodParameterDto result =
   *     MethodParameterDtoBuilder.create()
   *         .parameterName("name")
   *         .parameterTypeName(String.class)
   *         .build();
   * }</pre>
   */
  @Override
  public MethodParameterDto build() {
    if (!this.parameterName.isSet()) {
      throw new IllegalStateException(
          "Required field 'parameterName' must be set before calling build()");
    }
    if (this.parameterName.value() == null) {
      throw new IllegalStateException(
          "Field 'parameterName' is marked as non-null but null value was provided");
    }
    if (!this.parameterTypeName.isSet()) {
      throw new IllegalStateException(
          "Required field 'parameterTypeName' must be set before calling build()");
    }
    if (this.parameterTypeName.value() == null) {
      throw new IllegalStateException(
          "Field 'parameterTypeName' is marked as non-null but null value was provided");
    }
    MethodParameterDto result = new MethodParameterDto();
    this.annotations.ifSet(
        values -> result.getAnnotations().addAll(Objects.requireNonNull(values)));
    this.parameterName.ifSet(result::setParameterName);
    this.parameterTypeName.ifSet(result::setParameterTypeName);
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
    MethodParameterDtoBuilder that = (MethodParameterDtoBuilder) o;
    return new EqualsBuilder()
        .append(annotations, that.annotations)
        .append(parameterName, that.parameterName)
        .append(parameterTypeName, that.parameterTypeName)
        .isEquals();
  }

  @Override
  /** {@inheritDoc} */
  public int hashCode() {
    return new HashCodeBuilder(17, 37)
        .append(annotations)
        .append(parameterName)
        .append(parameterTypeName)
        .toHashCode();
  }

  /**
   * Returns a string representation of this builder, including the state of each tracked field.
   *
   * @return string representation of the builder
   */
  @Override
  public String toString() {
    return new ToStringBuilder(this)
        .append("annotations", this.annotations)
        .append("parameterName", this.parameterName)
        .append("parameterTypeName", this.parameterTypeName)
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
     * MethodParameterDto person =
     *     MethodParameterDtoBuilder.create()
     *         .parameterName("name")
     *         .parameterTypeName(String.class)
     *         .build();
     * MethodParameterDto updated =
     *     person.with(
     *         b -> {
     *           b.parameterName("name");
     *           b.parameterTypeName(String.class);
     *         });
     * }</pre>
     *
     * @param b the consumer to apply modifications
     * @return the modified instance
     */
    default MethodParameterDto with(Consumer<MethodParameterDtoBuilder> b) {
      MethodParameterDtoBuilder builder;
      try {
        builder = new MethodParameterDtoBuilder(MethodParameterDto.class.cast(this));
      } catch (ClassCastException ex) {
        throw new IllegalArgumentException(
            "The interface 'MethodParameterDtoBuilder.With' should only be implemented by classes, which could be casted to 'MethodParameterDto'",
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
     * MethodParameterDto person =
     *     MethodParameterDtoBuilder.create()
     *         .parameterName("name")
     *         .parameterTypeName(String.class)
     *         .build();
     * MethodParameterDto result =
     *     person.with()
     *         .build();
     * }</pre>
     *
     * @return a builder initialized with this instance's values
     */
    default MethodParameterDtoBuilder with() {
      try {
        return new MethodParameterDtoBuilder(MethodParameterDto.class.cast(this));
      } catch (ClassCastException ex) {
        throw new IllegalArgumentException(
            "The interface 'MethodParameterDtoBuilder.With' should only be implemented by classes, which could be casted to 'MethodParameterDto'",
            ex);
      }
    }
  }
}

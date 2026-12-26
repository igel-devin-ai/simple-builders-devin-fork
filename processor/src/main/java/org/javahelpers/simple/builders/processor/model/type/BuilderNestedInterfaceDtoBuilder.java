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

package org.javahelpers.simple.builders.processor.model.type;

import static org.javahelpers.simple.builders.core.util.TrackedValue.changedValue;
import static org.javahelpers.simple.builders.core.util.TrackedValue.initialValue;
import static org.javahelpers.simple.builders.core.util.TrackedValue.unsetValue;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.javahelpers.codegen.enums.AccessModifier;
import org.javahelpers.codegen.model.annotation.AnnotationDto;
import org.javahelpers.codegen.model.annotation.AnnotationDtoBuilder;
import org.javahelpers.codegen.model.javadoc.JavadocDto;
import org.javahelpers.codegen.model.javadoc.JavadocDtoBuilder;
import org.javahelpers.codegen.model.type.GenericParameterDto;
import org.javahelpers.codegen.model.type.GenericParameterDtoBuilder;
import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.simple.builders.core.interfaces.IBuilderBase;
import org.javahelpers.simple.builders.core.util.BuilderToStringStyle;
import org.javahelpers.simple.builders.core.util.TrackedValue;
import org.javahelpers.simple.builders.processor.model.method.BuilderMethodDto;
import org.javahelpers.simple.builders.processor.model.method.BuilderMethodDtoBuilder;

/**
 * Builder for {@code
 * org.javahelpers.simple.builders.processor.model.type.BuilderNestedInterfaceDto}.
 *
 * <p>This builder provides a fluent API for creating instances of
 * org.javahelpers.simple.builders.processor.model.type.BuilderNestedInterfaceDto with method
 * chaining and validation. Use the static {@code create()} method to obtain a new builder instance,
 * configure the desired properties using the setter methods, and then call {@code build()} to
 * create the final DTO.
 *
 * <p>The examples combine compatible settings and retain distinct objects for mutually exclusive
 * overloads.
 *
 * <h4>Example:</h4>
 *
 * <pre>{@code
 * BuilderNestedInterfaceDto builderInterface =
 *     BuilderNestedInterfaceDtoBuilder.create()
 *         .javadoc(b -> b.description("A read-only view of a person."))
 *         .typeName(sb -> sb.append("PersonView"))
 *         .visibility(() -> AccessModifier.PUBLIC)
 *         .method(
 *             BuilderMethodDtoBuilder.create().methodName("getName").returnType(String.class).build())
 *         .annotation(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build())
 *         .genericParameters(List.of(GenericParameterDtoBuilder.create().name("T").build()))
 *         .build();
 * BuilderNestedInterfaceDto builderInterfaceFromSupplier =
 *     new BuilderNestedInterfaceDtoBuilder()
 *         .javadoc(
 *             () -> JavadocDtoBuilder.create().description("A read-only view of a person.").build())
 *         .typeName(() -> "PersonView")
 *         .visibility(AccessModifier.PUBLIC)
 *         .method(b -> b.methodName("getName").returnType(String.class))
 *         .annotation(Deprecated.class)
 *         .genericParameters(
 *             () -> List.of(GenericParameterDtoBuilder.create().name("T").build()))
 *         .build();
 * BuilderNestedInterfaceDto builderInterfaceWithJavadoc =
 *     new BuilderNestedInterfaceDtoBuilder(builderInterface)
 *         .javadoc(
 *             JavadocDtoBuilder.create().description("A read-only view of a person.").build())
 *         .typeName("%s", "PersonView")
 *         .conditional(
 *             () -> Boolean.getBoolean("person.publicApi"), b -> b.visibility(AccessModifier.PUBLIC))
 *         .methods(b -> b.methodName("getName").returnType(String.class))
 *         .annotation("java.lang", "Deprecated")
 *         .genericParameter(GenericParameterDtoBuilder.create().name("T").build())
 *         .build();
 * BuilderNestedInterfaceDto builderInterfaceWithTypeName =
 *     BuilderNestedInterfaceDtoBuilder.create()
 *         .typeName("PersonView")
 *         .conditional(
 *             () -> Boolean.getBoolean("person.publicApi"),
 *             b -> b.visibility(AccessModifier.PUBLIC),
 *             b -> b.visibility(AccessModifier.PACKAGE_PRIVATE))
 *         .methods(
 *             () ->
 *                 List.of(
 *                     BuilderMethodDtoBuilder.create()
 *                         .methodName("getName")
 *                         .returnType(String.class)
 *                         .build()))
 *         .annotation(b -> b.annotationType(Deprecated.class))
 *         .genericParameter(b -> b.name("T"))
 *         .build();
 * BuilderNestedInterfaceDto builderInterfaceWithMethods =
 *     BuilderNestedInterfaceDtoBuilder.create()
 *         .typeName("PersonView")
 *         .methods(
 *             List.of(
 *                 BuilderMethodDtoBuilder.create()
 *                     .methodName("getName")
 *                     .returnType(String.class)
 *                     .build()))
 *         .annotations(b -> b.annotationType(Deprecated.class))
 *         .genericParameters(b -> b.name("T"))
 *         .build();
 * BuilderNestedInterfaceDto builderInterfaceWithGenericParameter =
 *     BuilderNestedInterfaceDtoBuilder.create()
 *         .typeName("PersonView")
 *         .annotations(
 *             () -> List.of(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build()))
 *         .genericParameter(
 *             new GenericParameterDto[] {GenericParameterDtoBuilder.create().name("T").build()})
 *         .build();
 * BuilderNestedInterfaceDto builderInterfaceWithAnnotations =
 *     BuilderNestedInterfaceDtoBuilder.create()
 *         .typeName("PersonView")
 *         .annotations(
 *             List.of(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build()))
 *         .genericParameter("T")
 *         .build();
 * BuilderNestedInterfaceDto builderInterfaceFromTypeName =
 *     BuilderNestedInterfaceDtoBuilder.create()
 *         .typeName("PersonView")
 *         .genericParameter("T", TypeName.of(Number.class))
 *         .build();
 * BuilderNestedInterfaceDto builderInterfaceByClass =
 *     BuilderNestedInterfaceDtoBuilder.create()
 *         .typeName("PersonView")
 *         .genericParameterWithUpperBound("T", Number.class)
 *         .build();
 * BuilderNestedInterfaceDto updatedBuilderInterface =
 *     builderInterface
 *         .with(b -> b.typeName("PersonDetails"));
 * BuilderNestedInterfaceDto revisedBuilderInterface =
 *     builderInterface
 *         .with()
 *         .typeName("PersonSummary")
 *         .javadoc(JavadocDtoBuilder.create().description("A person's view.").build())
 *         .build();
 * }</pre>
 */
public final class BuilderNestedInterfaceDtoBuilder
    implements IBuilderBase<BuilderNestedInterfaceDto> {

  /** Tracked value for <code>genericParameters</code>: the replacement collection (not null). */
  private TrackedValue<List<GenericParameterDto>> genericParameters = unsetValue();

  /** Tracked value for <code>javadoc</code>: javadoc. */
  private TrackedValue<JavadocDto> javadoc = unsetValue();

  /** Tracked value for <code>typeName</code>: typeName. */
  private TrackedValue<String> typeName = unsetValue();

  /** Tracked value for <code>visibility</code>: visibility. */
  private TrackedValue<AccessModifier> visibility = unsetValue();

  /** Tracked value for <code>methods</code>: the replacement collection (not null). */
  private TrackedValue<List<BuilderMethodDto>> methods = unsetValue();

  /** Tracked value for <code>annotations</code>: the replacement collection (not null). */
  private TrackedValue<List<AnnotationDto>> annotations = unsetValue();

  /**
   * Empty constructor of builder for {@code
   * org.javahelpers.simple.builders.processor.model.type.BuilderNestedInterfaceDto}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     new BuilderNestedInterfaceDtoBuilder()
   *         .typeName("PersonView")
   *         .build();
   * }</pre>
   */
  public BuilderNestedInterfaceDtoBuilder() {}

  /**
   * Initialisation of builder for {@code
   * org.javahelpers.simple.builders.processor.model.type.BuilderNestedInterfaceDto} by a instance.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto builderInterface =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .build();
   * BuilderNestedInterfaceDto copy =
   *     new BuilderNestedInterfaceDtoBuilder(builderInterface)
   *         .build();
   * }</pre>
   *
   * @param instance object instance for initialisiation
   */
  public BuilderNestedInterfaceDtoBuilder(BuilderNestedInterfaceDto instance) {
    this.genericParameters = initialValue(instance.getGenericParameters());
    this.javadoc = initialValue(instance.getJavadoc());
    this.typeName = initialValue(instance.getTypeName());
    this.visibility = initialValue(instance.getVisibility());
    this.methods = initialValue(instance.getMethods());
    this.annotations = initialValue(instance.getAnnotations());
  }

  /**
   * Creating a new builder for {@code
   * org.javahelpers.simple.builders.processor.model.type.BuilderNestedInterfaceDto}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .build();
   * }</pre>
   *
   * @return builder for {@code
   *     org.javahelpers.simple.builders.processor.model.type.BuilderNestedInterfaceDto}
   */
  public static BuilderNestedInterfaceDtoBuilder create() {
    return new BuilderNestedInterfaceDtoBuilder();
  }

  /**
   * Sets the value for <code>javadoc</code> using a builder consumer that produces the value.
   *
   * <p>Generated from setter {@link BuilderNestedInterfaceDto#setJavadoc(JavadocDto)
   * setJavadoc(JavadocDto javadoc)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .javadoc(b -> b.description("A read-only view of a person."))
   *         .build();
   * }</pre>
   *
   * @param javadocBuilderConsumer consumer providing an instance of a builder for javadoc
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder javadoc(
      Consumer<JavadocDtoBuilder> javadocBuilderConsumer) {
    JavadocDtoBuilder builder =
        this.javadoc.isSet()
            ? new JavadocDtoBuilder(this.javadoc.value())
            : JavadocDtoBuilder.create();
    javadocBuilderConsumer.accept(builder);
    this.javadoc = changedValue(builder.build());
    return this;
  }

  /**
   * Sets the value for <code>javadoc</code> by invoking the provided supplier.
   *
   * <p>Generated from setter {@link BuilderNestedInterfaceDto#setJavadoc(JavadocDto)
   * setJavadoc(JavadocDto javadoc)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .javadoc(
   *             () -> JavadocDtoBuilder.create().description("A read-only view of a person.").build())
   *         .build();
   * }</pre>
   *
   * @param javadocSupplier supplier for javadoc
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder javadoc(Supplier<JavadocDto> javadocSupplier) {
    this.javadoc = changedValue(javadocSupplier.get());
    return this;
  }

  /**
   * Sets the value for <code>javadoc</code>.
   *
   * <p>Generated from setter {@link BuilderNestedInterfaceDto#setJavadoc(JavadocDto)
   * setJavadoc(JavadocDto javadoc)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .javadoc(
   *             JavadocDtoBuilder.create().description("A read-only view of a person.").build())
   *         .build();
   * }</pre>
   *
   * @param javadoc javadoc
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder javadoc(JavadocDto javadoc) {
    this.javadoc = changedValue(javadoc);
    return this;
  }

  /**
   * Sets the value for <code>typeName</code> by executing the provided consumer.
   *
   * <p>Generated from setter {@link BuilderNestedInterfaceDto#setTypeName(String)
   * setTypeName(String typeName)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName(sb -> sb.append("PersonView"))
   *         .build();
   * }</pre>
   *
   * @param typeNameStringBuilderConsumer consumer providing an instance of typeName
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder typeName(
      Consumer<StringBuilder> typeNameStringBuilderConsumer) {
    StringBuilder builder = new StringBuilder();
    typeNameStringBuilderConsumer.accept(builder);
    this.typeName = changedValue(builder.toString());
    return this;
  }

  /**
   * Sets the value for <code>typeName</code> by invoking the provided supplier.
   *
   * <p>Generated from setter {@link BuilderNestedInterfaceDto#setTypeName(String)
   * setTypeName(String typeName)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName(() -> "PersonView")
   *         .build();
   * }</pre>
   *
   * @param typeNameSupplier supplier for typeName
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder typeName(Supplier<String> typeNameSupplier) {
    this.typeName = changedValue(typeNameSupplier.get());
    return this;
  }

  /**
   * Sets the String value for <code>typeName</code> by using String.format(format, args). See
   * {@link String#format(String, Object...)} for details.
   *
   * <p>Generated from setter {@link BuilderNestedInterfaceDto#setTypeName(String)
   * setTypeName(String typeName)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("%s", "PersonView")
   *         .build();
   * }</pre>
   *
   * @param format A format string
   * @param args Arguments referenced by the format specifiers in the format string.
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder typeName(String format, Object... args) {
    this.typeName = changedValue(String.format(format, args));
    return this;
  }

  /**
   * Sets the value for <code>typeName</code>.
   *
   * <p>Generated from setter {@link BuilderNestedInterfaceDto#setTypeName(String)
   * setTypeName(String typeName)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .build();
   * }</pre>
   *
   * @param typeName typeName
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder typeName(String typeName) {
    this.typeName = changedValue(typeName);
    return this;
  }

  /**
   * Sets the value for <code>visibility</code> by invoking the provided supplier.
   *
   * <p>Generated from setter {@link BuilderNestedInterfaceDto#setVisibility(AccessModifier)
   * setVisibility(AccessModifier visibility)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .visibility(() -> AccessModifier.PUBLIC)
   *         .build();
   * }</pre>
   *
   * @param visibilitySupplier supplier for visibility
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder visibility(Supplier<AccessModifier> visibilitySupplier) {
    this.visibility = changedValue(visibilitySupplier.get());
    return this;
  }

  /**
   * Sets the value for <code>visibility</code>.
   *
   * <p>Generated from setter {@link BuilderNestedInterfaceDto#setVisibility(AccessModifier)
   * setVisibility(AccessModifier visibility)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .visibility(AccessModifier.PUBLIC)
   *         .build();
   * }</pre>
   *
   * @param visibility visibility
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder visibility(AccessModifier visibility) {
    this.visibility = changedValue(visibility);
    return this;
  }

  /**
   * Conditionally applies builder modifications if the condition is true.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .conditional(
   *             () -> Boolean.getBoolean("person.publicApi"), b -> b.visibility(AccessModifier.PUBLIC))
   *         .build();
   * }</pre>
   *
   * @param condition the condition to evaluate
   * @param yesCondition the consumer to apply if condition is true
   * @return this builder instance
   */
  public BuilderNestedInterfaceDtoBuilder conditional(
      BooleanSupplier condition, Consumer<BuilderNestedInterfaceDtoBuilder> yesCondition) {
    return conditional(condition, yesCondition, null);
  }

  /**
   * Conditionally applies builder modifications based on a condition evaluation.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .conditional(
   *             () -> Boolean.getBoolean("person.publicApi"),
   *             b -> b.visibility(AccessModifier.PUBLIC),
   *             b -> b.visibility(AccessModifier.PACKAGE_PRIVATE))
   *         .build();
   * }</pre>
   *
   * @param condition the condition to evaluate
   * @param trueCase the consumer to apply if condition is true
   * @param falseCase the consumer to apply if condition is false (can be null)
   * @return this builder instance
   */
  public BuilderNestedInterfaceDtoBuilder conditional(
      BooleanSupplier condition,
      Consumer<BuilderNestedInterfaceDtoBuilder> trueCase,
      Consumer<BuilderNestedInterfaceDtoBuilder> falseCase) {
    if (condition.getAsBoolean()) {
      trueCase.accept(this);
    } else if (falseCase != null) {
      falseCase.accept(this);
    }
    return this;
  }

  /**
   * Adds a single element to <code>methods</code>.
   *
   * <p>Configures {@link BuilderNestedInterfaceDto#getMethods()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .method(
   *             BuilderMethodDtoBuilder.create().methodName("getName").returnType(String.class).build())
   *         .build();
   * }</pre>
   *
   * @param element the element to add
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder method(BuilderMethodDto element) {
    List<BuilderMethodDto> newCollection;
    if (this.methods.isSet()) {
      newCollection = new ArrayList<>(this.methods.value());
    } else {
      newCollection = new ArrayList<>();
    }
    newCollection.add(element);
    this.methods = changedValue(newCollection);
    return this;
  }

  /**
   * Appends one element to <code>methods</code>, configured through its builder.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .method(b -> b.methodName("getName").returnType(String.class))
   *         .build();
   * }</pre>
   *
   * @param methodBuilderConsumer consumer configuring the new element (not null)
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder method(
      Consumer<BuilderMethodDtoBuilder> methodBuilderConsumer) {
    BuilderMethodDtoBuilder elementBuilder = BuilderMethodDtoBuilder.create();
    methodBuilderConsumer.accept(elementBuilder);
    return method(elementBuilder.build());
  }

  /**
   * Appends elements to <code>methods</code>, each configured through its builder.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .methods(b -> b.methodName("getName").returnType(String.class))
   *         .build();
   * }</pre>
   *
   * @param methodBuilderConsumers consumers configuring the new elements (not null)
   * @return current instance of builder
   */
  @SafeVarargs
  public final BuilderNestedInterfaceDtoBuilder methods(
      Consumer<BuilderMethodDtoBuilder>... methodBuilderConsumers) {
    for (Consumer<BuilderMethodDtoBuilder> consumer : methodBuilderConsumers) {
      method(consumer);
    }
    return this;
  }

  /**
   * Sets the value for <code>methods</code> by invoking the provided supplier.
   *
   * <p>Configures {@link BuilderNestedInterfaceDto#getMethods()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .methods(
   *             () ->
   *                 List.of(
   *                     BuilderMethodDtoBuilder.create()
   *                         .methodName("getName")
   *                         .returnType(String.class)
   *                         .build()))
   *         .build();
   * }</pre>
   *
   * @param methodsSupplier supplier for methods
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder methods(
      Supplier<List<BuilderMethodDto>> methodsSupplier) {
    this.methods = changedValue(methodsSupplier.get());
    return this;
  }

  /**
   * Sets the value for <code>methods</code>.
   *
   * <p>Configures {@link BuilderNestedInterfaceDto#getMethods()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .methods(
   *             List.of(
   *                 BuilderMethodDtoBuilder.create()
   *                     .methodName("getName")
   *                     .returnType(String.class)
   *                     .build()))
   *         .build();
   * }</pre>
   *
   * @param methods methods
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder methods(List<BuilderMethodDto> methods) {
    this.methods = changedValue(methods);
    return this;
  }

  /**
   * Adds a single element to <code>annotations</code>.
   *
   * <p>Configures {@link BuilderNestedInterfaceDto#getAnnotations()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .annotation(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build())
   *         .build();
   * }</pre>
   *
   * @param element the element to add
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder annotation(AnnotationDto element) {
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
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .annotation(Deprecated.class)
   *         .build();
   * }</pre>
   *
   * @param annotationType the annotation type (not null)
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder annotation(Class<?> annotationType) {
    return annotation(AnnotationDtoBuilder.create().annotationType(annotationType).build());
  }

  /**
   * Adds one annotation of the given type to <code>annotations</code>.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .annotation("java.lang", "Deprecated")
   *         .build();
   * }</pre>
   *
   * @param packageName package of the annotation type
   * @param className simple name of the annotation type
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder annotation(String packageName, String className) {
    return annotation(AnnotationDtoBuilder.create().annotationType(packageName, className).build());
  }

  /**
   * Appends one element to <code>annotations</code>, configured through its builder.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .annotation(b -> b.annotationType(Deprecated.class))
   *         .build();
   * }</pre>
   *
   * @param annotationBuilderConsumer consumer configuring the new element (not null)
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder annotation(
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
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .annotations(b -> b.annotationType(Deprecated.class))
   *         .build();
   * }</pre>
   *
   * @param annotationBuilderConsumers consumers configuring the new elements (not null)
   * @return current instance of builder
   */
  @SafeVarargs
  public final BuilderNestedInterfaceDtoBuilder annotations(
      Consumer<AnnotationDtoBuilder>... annotationBuilderConsumers) {
    for (Consumer<AnnotationDtoBuilder> consumer : annotationBuilderConsumers) {
      annotation(consumer);
    }
    return this;
  }

  /**
   * Sets the value for <code>annotations</code> by invoking the provided supplier.
   *
   * <p>Configures {@link BuilderNestedInterfaceDto#getAnnotations()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .annotations(
   *             () -> List.of(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build()))
   *         .build();
   * }</pre>
   *
   * @param annotationsSupplier supplier for annotations
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder annotations(
      Supplier<List<AnnotationDto>> annotationsSupplier) {
    this.annotations = changedValue(annotationsSupplier.get());
    return this;
  }

  /**
   * Sets the value for <code>annotations</code>.
   *
   * <p>Configures {@link BuilderNestedInterfaceDto#getAnnotations()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .annotations(
   *             List.of(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build()))
   *         .build();
   * }</pre>
   *
   * @param annotations annotations
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder annotations(List<AnnotationDto> annotations) {
    this.annotations = changedValue(annotations);
    return this;
  }

  /**
   * Sets the value for <code>genericParameters</code>.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .genericParameters(List.of(GenericParameterDtoBuilder.create().name("T").build()))
   *         .build();
   * }</pre>
   *
   * @param parameters the replacement collection (not null)
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder genericParameters(List<GenericParameterDto> parameters) {
    this.genericParameters = changedValue(parameters);
    return this;
  }

  /**
   * Sets the value for <code>genericParameters</code> by invoking the provided supplier.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .genericParameters(
   *             () -> List.of(GenericParameterDtoBuilder.create().name("T").build()))
   *         .build();
   * }</pre>
   *
   * @param parameters supplier for the replacement collection (not null)
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder genericParameters(
      Supplier<List<GenericParameterDto>> parameters) {
    return genericParameters(parameters.get());
  }

  /**
   * Adds a generic parameter element to <code>genericParameters</code>.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .genericParameter(GenericParameterDtoBuilder.create().name("T").build())
   *         .build();
   * }</pre>
   *
   * @param element the element to add
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder genericParameter(GenericParameterDto element) {
    List<GenericParameterDto> newCollection;
    if (this.genericParameters.isSet()) {
      newCollection = new ArrayList<>(this.genericParameters.value());
    } else {
      newCollection = new ArrayList<>();
    }
    newCollection.add(element);
    this.genericParameters = changedValue(newCollection);
    return this;
  }

  /**
   * Adds a generic parameter configured through its builder.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .genericParameter(b -> b.name("T"))
   *         .build();
   * }</pre>
   *
   * @param genericParameterBuilderConsumer consumer configuring the new element (not null)
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder genericParameter(
      Consumer<GenericParameterDtoBuilder> genericParameterBuilderConsumer) {
    GenericParameterDtoBuilder elementBuilder = GenericParameterDtoBuilder.create();
    genericParameterBuilderConsumer.accept(elementBuilder);
    return genericParameter(elementBuilder.build());
  }

  /**
   * Adds generic parameters, each configured through its builder.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .genericParameters(b -> b.name("T"))
   *         .build();
   * }</pre>
   *
   * @param genericParameterBuilderConsumers consumers configuring the new elements (not null)
   * @return current instance of builder
   */
  @SafeVarargs
  public final BuilderNestedInterfaceDtoBuilder genericParameters(
      Consumer<GenericParameterDtoBuilder>... genericParameterBuilderConsumers) {
    for (Consumer<GenericParameterDtoBuilder> consumer : genericParameterBuilderConsumers) {
      genericParameter(consumer);
    }
    return this;
  }

  /**
   * Adds all elements to <code>genericParameters</code>.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .genericParameter(
   *             new GenericParameterDto[] {GenericParameterDtoBuilder.create().name("T").build()})
   *         .build();
   * }</pre>
   *
   * @param elements the elements to add
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder genericParameter(GenericParameterDto... elements) {
    for (GenericParameterDto element : elements) {
      genericParameter(element);
    }
    return this;
  }

  /**
   * Adds a generic parameter with the given name.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .genericParameter("T")
   *         .build();
   * }</pre>
   *
   * @param name the name of the generic parameter
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder genericParameter(String name) {
    return genericParameter(GenericParameterDtoBuilder.create().name(name).build());
  }

  /**
   * Adds a generic parameter with the given name and upper bounds.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .genericParameter("T", TypeName.of(Number.class))
   *         .build();
   * }</pre>
   *
   * @param name the name of the generic parameter
   * @param upperBounds the upper bounds of the generic parameter
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder genericParameter(String name, TypeName... upperBounds) {
    return genericParameter(
        GenericParameterDtoBuilder.create().name(name).upperBounds(upperBounds).build());
  }

  /**
   * Adds a generic parameter with the given name and upper bound classes.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .genericParameterWithUpperBound("T", Number.class)
   *         .build();
   * }</pre>
   *
   * @param name the name of the generic parameter
   * @param upperBounds upper bound classes of the generic parameter
   * @return current instance of builder
   */
  public BuilderNestedInterfaceDtoBuilder genericParameterWithUpperBound(
      String name, Class<?>... upperBounds) {
    return genericParameter(
        name, java.util.Arrays.stream(upperBounds).map(TypeName::of).toArray(TypeName[]::new));
  }

  /**
   * Builds the configured DTO instance.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderNestedInterfaceDto result =
   *     BuilderNestedInterfaceDtoBuilder.create()
   *         .typeName("PersonView")
   *         .build();
   * }</pre>
   */
  @Override
  public BuilderNestedInterfaceDto build() {
    BuilderNestedInterfaceDto result = new BuilderNestedInterfaceDto();
    this.genericParameters.ifSet(
        values -> result.getGenericParameters().addAll(Objects.requireNonNull(values)));
    this.javadoc.ifSet(result::setJavadoc);
    this.typeName.ifSet(result::setTypeName);
    this.visibility.ifSet(result::setVisibility);
    this.methods.ifSet(values -> result.getMethods().addAll(Objects.requireNonNull(values)));
    this.annotations.ifSet(
        values -> result.getAnnotations().addAll(Objects.requireNonNull(values)));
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
    BuilderNestedInterfaceDtoBuilder that = (BuilderNestedInterfaceDtoBuilder) o;
    return new EqualsBuilder()
        .append(genericParameters, that.genericParameters)
        .append(javadoc, that.javadoc)
        .append(typeName, that.typeName)
        .append(visibility, that.visibility)
        .append(methods, that.methods)
        .append(annotations, that.annotations)
        .isEquals();
  }

  @Override
  /** {@inheritDoc} */
  public int hashCode() {
    return new HashCodeBuilder(17, 37)
        .append(genericParameters)
        .append(javadoc)
        .append(typeName)
        .append(visibility)
        .append(methods)
        .append(annotations)
        .toHashCode();
  }

  /**
   * Returns a string representation of this builder, including only fields that have been set.
   *
   * @return string representation of the builder
   */
  @Override
  public String toString() {
    return new ToStringBuilder(this, BuilderToStringStyle.INSTANCE)
        .append("javadoc", this.javadoc)
        .append("typeName", this.typeName)
        .append("visibility", this.visibility)
        .append("methods", this.methods)
        .append("annotations", this.annotations)
        .append("genericParameters", this.genericParameters)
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
     * BuilderNestedInterfaceDto builderInterface =
     *     BuilderNestedInterfaceDtoBuilder.create()
     *         .typeName("PersonView")
     *         .build();
     * BuilderNestedInterfaceDto updated =
     *     builderInterface
     *         .with(b -> b.typeName("PersonDetails"));
     * }</pre>
     *
     * @param b the consumer to apply modifications
     * @return the modified instance
     */
    default BuilderNestedInterfaceDto with(Consumer<BuilderNestedInterfaceDtoBuilder> b) {
      BuilderNestedInterfaceDtoBuilder builder;
      try {
        builder = new BuilderNestedInterfaceDtoBuilder(BuilderNestedInterfaceDto.class.cast(this));
      } catch (ClassCastException ex) {
        throw new IllegalArgumentException(
            "The interface 'BuilderNestedInterfaceDtoBuilder.With' should only be implemented by classes, which could be casted to 'BuilderNestedInterfaceDto'",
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
     * BuilderNestedInterfaceDto builderInterface =
     *     BuilderNestedInterfaceDtoBuilder.create()
     *         .typeName("PersonView")
     *         .build();
     * BuilderNestedInterfaceDto edited =
     *     builderInterface
     *         .with()
     *         .typeName("PersonDetails")
     *         .javadoc(JavadocDtoBuilder.create().description("A person's view.").build())
     *         .build();
     * }</pre>
     *
     * @return a builder initialized with this instance's values
     */
    default BuilderNestedInterfaceDtoBuilder with() {
      try {
        return new BuilderNestedInterfaceDtoBuilder(BuilderNestedInterfaceDto.class.cast(this));
      } catch (ClassCastException ex) {
        throw new IllegalArgumentException(
            "The interface 'BuilderNestedInterfaceDtoBuilder.With' should only be implemented by classes, which could be casted to 'BuilderNestedInterfaceDto'",
            ex);
      }
    }
  }
}

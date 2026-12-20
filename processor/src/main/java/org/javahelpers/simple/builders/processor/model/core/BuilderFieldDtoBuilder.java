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

package org.javahelpers.simple.builders.processor.model.core;

import static org.javahelpers.simple.builders.core.util.TrackedValue.changedValue;
import static org.javahelpers.simple.builders.core.util.TrackedValue.initialValue;
import static org.javahelpers.simple.builders.core.util.TrackedValue.initialValueOf;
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
import org.javahelpers.codegen.model.annotation.AnnotationDto;
import org.javahelpers.codegen.model.annotation.AnnotationDtoBuilder;
import org.javahelpers.codegen.model.core.DeprecationInfoDto;
import org.javahelpers.codegen.model.javadoc.JavadocDto;
import org.javahelpers.codegen.model.javadoc.JavadocDtoBuilder;
import org.javahelpers.codegen.model.type.GenericParameterDto;
import org.javahelpers.codegen.model.type.GenericParameterDtoBuilder;
import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.codegen.model.type.TypeNameArray;
import org.javahelpers.codegen.model.type.TypeNameGeneric;
import org.javahelpers.codegen.model.type.TypeNameList;
import org.javahelpers.codegen.model.type.TypeNameMap;
import org.javahelpers.codegen.model.type.TypeNameSet;
import org.javahelpers.simple.builders.core.interfaces.IBuilderBase;
import org.javahelpers.simple.builders.core.util.BuilderToStringStyle;
import org.javahelpers.simple.builders.core.util.TrackedValue;
import org.javahelpers.simple.builders.processor.model.method.BuilderMethodDto;
import org.javahelpers.simple.builders.processor.model.method.BuilderMethodDtoBuilder;

/**
 * Builder for {@code org.javahelpers.simple.builders.processor.model.core.BuilderFieldDto}.
 *
 * <p>This builder provides a fluent API for creating instances of
 * org.javahelpers.simple.builders.processor.model.core.BuilderFieldDto with method chaining and
 * validation. Use the static {@code create()} method to obtain a new builder instance, configure
 * the desired properties using the setter methods, and then call {@code build()} to create the
 * final DTO.
 *
 * <p>The example builds independent alternatives so each overload keeps its own result. Each chain
 * retains its result rather than overwriting an earlier choice.
 *
 * <h4>Example:</h4>
 *
 * <pre>{@code
 * BuilderFieldDto result =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .build();
 * BuilderFieldDto alternative1 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .conditional(
 *             () -> Boolean.getBoolean("person.useDisplayName"),
 *             b -> b.fieldNameInBuilder("displayName"))
 *         .deprecationInfo(
 *             () ->
 *                 new DeprecationInfoDto(
 *                     AnnotationDtoBuilder.create().annotationType(Deprecated.class).build(),
 *                     "Use displayName instead."))
 *         .fieldGeneric(GenericParameterDtoBuilder.create().name("T").build())
 *         .getterInfo(
 *             b -> {
 *               b.getterName("getName");
 *               b.deprecated(false);
 *             })
 *         .nonNullable(() -> true)
 *         .javaDoc(b -> b.description("The person's display name."))
 *         .originalJavaDocDescription(sb -> sb.append("The person's display name."))
 *         .parameterAnnotation(
 *             AnnotationDtoBuilder.create().annotationType(Deprecated.class).build())
 *         .build();
 * BuilderFieldDto alternative2 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldType(String.class)
 *         .conditional(
 *             () -> Boolean.getBoolean("person.useDisplayName"),
 *             b -> b.fieldNameInBuilder("displayName"),
 *             b -> b.fieldNameInBuilder("name"))
 *         .deprecationInfo(
 *             new DeprecationInfoDto(
 *                 AnnotationDtoBuilder.create().annotationType(Deprecated.class).build(),
 *                 "Use displayName instead."))
 *         .fieldGeneric(b -> b.name("T"))
 *         .getterInfo(
 *             () -> GetterInfoDtoBuilder.create().getterName("getName").deprecated(false).build())
 *         .nonNullable(true)
 *         .javaDoc(
 *             () -> JavadocDtoBuilder.create().description("The person's display name.").build())
 *         .originalJavaDocDescription(() -> "The person's display name.")
 *         .parameterAnnotation(Deprecated.class)
 *         .build();
 * BuilderFieldDto alternative3 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .defaultValue(sb -> sb.append("\"Ada Lovelace\""))
 *         .fieldGeneric(b -> b.name("T"), b -> b.name("U"))
 *         .javaDoc(JavadocDtoBuilder.create().description("The person's display name.").build())
 *         .originalJavaDocDescription("%s", "The person's display name.")
 *         .parameterAnnotation("java.lang", "Deprecated")
 *         .build();
 * BuilderFieldDto alternative4 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .defaultValue(() -> "\"Ada Lovelace\"")
 *         .fieldGenerics(() -> List.of(GenericParameterDtoBuilder.create().name("T").build()))
 *         .originalJavaDocDescription("The person's display name.")
 *         .parameterAnnotation(b -> b.annotationType(Deprecated.class))
 *         .build();
 * BuilderFieldDto alternative5 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .defaultValue("%s", "\"Ada Lovelace\"")
 *         .fieldGenerics(List.of(GenericParameterDtoBuilder.create().name("T").build()))
 *         .parameterAnnotation(
 *             b -> b.annotationType(Deprecated.class), b -> b.annotationType(Deprecated.class))
 *         .build();
 * BuilderFieldDto alternative6 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .defaultValue("\"Ada Lovelace\"")
 *         .parameterAnnotations(
 *             () -> List.of(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build()))
 *         .build();
 * BuilderFieldDto alternative7 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("aliases")
 *         .fieldTypeGeneric(List.class, String.class)
 *         .parameterAnnotations(
 *             List.of(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build()))
 *         .build();
 * BuilderFieldDto alternative8 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("aliases")
 *         .fieldTypeGeneric(TypeName.of(List.class), TypeName.of(String.class))
 *         .build();
 * BuilderFieldDto alternative9 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldType(String.class)
 *         .fieldNameInBuilder(sb -> sb.append("name"))
 *         .build();
 * BuilderFieldDto alternative10 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldType(String.class)
 *         .fieldNameInBuilder(() -> "name")
 *         .build();
 * BuilderFieldDto alternative11 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldType(String.class)
 *         .fieldNameInBuilder("%s", "name")
 *         .build();
 * BuilderFieldDto alternative12 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(() -> TypeName.of(String.class))
 *         .build();
 * BuilderFieldDto alternative13 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(TypeName.of(String.class))
 *         .build();
 * BuilderFieldDto alternative14 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType("java.lang", "String")
 *         .build();
 * BuilderFieldDto alternative15 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("aliases")
 *         .fieldTypeArray(String.class)
 *         .build();
 * BuilderFieldDto alternative16 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("aliases")
 *         .fieldTypeArray(TypeName.of(String.class))
 *         .build();
 * BuilderFieldDto alternative17 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("aliases")
 *         .fieldTypeList(String.class)
 *         .build();
 * BuilderFieldDto alternative18 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("aliases")
 *         .fieldTypeList(TypeName.of(String.class))
 *         .build();
 * BuilderFieldDto alternative19 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("namesByLocale")
 *         .fieldTypeMap(String.class, String.class)
 *         .build();
 * BuilderFieldDto alternative20 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("namesByLocale")
 *         .fieldTypeMap(TypeName.of(String.class), TypeName.of(String.class))
 *         .build();
 * BuilderFieldDto alternative21 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("aliases")
 *         .fieldTypeSet(String.class)
 *         .build();
 * BuilderFieldDto alternative22 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("aliases")
 *         .fieldTypeSet(TypeName.of(String.class))
 *         .build();
 * BuilderFieldDto alternative23 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .getterInfo(
 *             GetterInfoDtoBuilder.create().getterName("getName").deprecated(false).build())
 *         .build();
 * BuilderFieldDto alternative24 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .method(
 *             BuilderMethodDtoBuilder.create()
 *                 .methodName("name")
 *                 .parameter(p -> p.parameterName("name").parameterTypeName(String.class))
 *                 .returnType(new TypeName("org.example", "PersonBuilder"))
 *                 .code("this.name = name; return this;")
 *                 .build())
 *         .build();
 * BuilderFieldDto alternative25 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .method(
 *             b ->
 *                 b.methodName("name")
 *                     .parameter(p -> p.parameterName("name").parameterTypeName(String.class))
 *                     .returnType(new TypeName("org.example", "PersonBuilder"))
 *                     .code("this.name = name; return this;"))
 *         .build();
 * BuilderFieldDto alternative26 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .methods(
 *             b ->
 *                 b.methodName("name")
 *                     .parameter(p -> p.parameterName("name").parameterTypeName(String.class))
 *                     .returnType(new TypeName("org.example", "PersonBuilder"))
 *                     .code("this.name = name; return this;"))
 *         .build();
 * BuilderFieldDto alternative27 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .methods(
 *             () ->
 *                 List.of(
 *                     BuilderMethodDtoBuilder.create()
 *                         .methodName("name")
 *                         .parameter(p -> p.parameterName("name").parameterTypeName(String.class))
 *                         .returnType(new TypeName("org.example", "PersonBuilder"))
 *                         .code("this.name = name; return this;")
 *                         .build()))
 *         .build();
 * BuilderFieldDto alternative28 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .methods(
 *             List.of(
 *                 BuilderMethodDtoBuilder.create()
 *                     .methodName("name")
 *                     .parameter(p -> p.parameterName("name").parameterTypeName(String.class))
 *                     .returnType(new TypeName("org.example", "PersonBuilder"))
 *                     .code("this.name = name; return this;")
 *                     .build()))
 *         .build();
 * BuilderFieldDto alternative29 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .originalFieldName(sb -> sb.append("name"))
 *         .build();
 * BuilderFieldDto alternative30 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .originalFieldName(() -> "name")
 *         .build();
 * BuilderFieldDto alternative31 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .originalFieldName("%s", "name")
 *         .build();
 * BuilderFieldDto alternative32 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .originalFieldName("name")
 *         .build();
 * BuilderFieldDto alternative33 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .setterName(sb -> sb.append("setName"))
 *         .build();
 * BuilderFieldDto alternative34 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .setterName(() -> "setName")
 *         .build();
 * BuilderFieldDto alternative35 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .setterName("%s", "setName")
 *         .build();
 * BuilderFieldDto alternative36 =
 *     BuilderFieldDtoBuilder.create()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .setterName("setName")
 *         .build();
 * BuilderFieldDto fresh =
 *     new BuilderFieldDtoBuilder()
 *         .fieldNameInBuilder("name")
 *         .fieldType(String.class)
 *         .build();
 * BuilderFieldDto copy =
 *     new BuilderFieldDtoBuilder(result)
 *         .build();
 * BuilderFieldDto updated =
 *     result
 *         .with(b -> b.fieldNameInBuilder("displayName"));
 * BuilderFieldDto edited =
 *     result
 *         .with()
 *         .fieldNameInBuilder("displayName")
 *         .build();
 * }</pre>
 */
public class BuilderFieldDtoBuilder implements IBuilderBase<BuilderFieldDto> {

  /** Tracked value for <code>defaultValue</code>: defaultValue. */
  private TrackedValue<String> defaultValue = unsetValue();

  /** Tracked value for <code>deprecationInfo</code>: deprecationInfo. */
  private TrackedValue<DeprecationInfoDto> deprecationInfo = unsetValue();

  /** Tracked value for <code>fieldGenerics</code>: fieldGenerics. */
  private TrackedValue<List<GenericParameterDto>> fieldGenerics = unsetValue();

  /** Tracked value for <code>fieldNameInBuilder</code>: fieldNameInBuilder. */
  private TrackedValue<String> fieldNameInBuilder = unsetValue();

  /** Tracked value for <code>fieldType</code>: fieldType. */
  private TrackedValue<TypeName> fieldType = unsetValue();

  /** Tracked value for <code>getterInfo</code>: getterInfo. */
  private TrackedValue<GetterInfoDto> getterInfo = unsetValue();

  /** Tracked value for <code>javaDoc</code>: javaDoc. */
  private TrackedValue<JavadocDto> javaDoc = unsetValue();

  /** Tracked value for <code>nonNullable</code>: nonNullable. */
  private TrackedValue<Boolean> nonNullable = unsetValue();

  /** Tracked value for <code>originalFieldName</code>: originalFieldName. */
  private TrackedValue<String> originalFieldName = unsetValue();

  /** Tracked value for <code>originalJavaDocDescription</code>: originalJavaDocDescription. */
  private TrackedValue<String> originalJavaDocDescription = unsetValue();

  /** Tracked value for <code>parameterAnnotations</code>: parameterAnnotations. */
  private TrackedValue<List<AnnotationDto>> parameterAnnotations = unsetValue();

  /** Tracked value for <code>setterName</code>: setterName. */
  private TrackedValue<String> setterName = unsetValue();

  private TrackedValue<List<BuilderMethodDto>> methods = unsetValue();

  /**
   * Creating a new builder for {@code
   * org.javahelpers.simple.builders.processor.model.core.BuilderFieldDto}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .build();
   * }</pre>
   *
   * @return builder for {@code
   *     org.javahelpers.simple.builders.processor.model.core.BuilderFieldDto}
   */
  public static BuilderFieldDtoBuilder create() {
    return new BuilderFieldDtoBuilder();
  }

  /**
   * Empty constructor of builder for {@code
   * org.javahelpers.simple.builders.processor.model.core.BuilderFieldDto}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     new BuilderFieldDtoBuilder()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .build();
   * }</pre>
   */
  public BuilderFieldDtoBuilder() {}

  /**
   * Initialisation of builder for {@code
   * org.javahelpers.simple.builders.processor.model.core.BuilderFieldDto} by a instance.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto person =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .build();
   * BuilderFieldDto copy =
   *     new BuilderFieldDtoBuilder(person)
   *         .build();
   * }</pre>
   *
   * @param instance object instance for initialisiation
   */
  public BuilderFieldDtoBuilder(BuilderFieldDto instance) {
    this.defaultValue = initialValueOf(instance.getDefaultValue());
    this.deprecationInfo = initialValue(instance.getDeprecationInfo());
    this.fieldGenerics = initialValue(instance.getFieldGenerics());
    this.fieldNameInBuilder = initialValue(instance.getFieldNameInBuilder());
    this.fieldType = initialValue(instance.getFieldType());
    this.getterInfo = initialValue(instance.getGetterInfo());
    this.javaDoc = initialValue(instance.getJavaDoc());
    this.nonNullable = initialValue(instance.isNonNullable());
    this.originalFieldName = initialValue(instance.getOriginalFieldName());
    this.originalJavaDocDescription = initialValue(instance.getOriginalJavaDocDescription());
    this.parameterAnnotations = initialValue(instance.getParameterAnnotations());
    this.methods = initialValue(instance.getMethods());
    this.setterName = initialValueOf(instance.getSetterName());
  }

  /**
   * Conditionally applies builder modifications if the condition is true.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .conditional(
   *             () -> Boolean.getBoolean("person.useDisplayName"),
   *             b -> b.fieldNameInBuilder("displayName"))
   *         .build();
   * }</pre>
   *
   * @param condition the condition to evaluate
   * @param yesCondition the consumer to apply if condition is true
   * @return this builder instance
   */
  public BuilderFieldDtoBuilder conditional(
      BooleanSupplier condition, Consumer<BuilderFieldDtoBuilder> yesCondition) {
    return conditional(condition, yesCondition, null);
  }

  /**
   * Conditionally applies builder modifications based on a condition evaluation.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldType(String.class)
   *         .conditional(
   *             () -> Boolean.getBoolean("person.useDisplayName"),
   *             b -> b.fieldNameInBuilder("displayName"),
   *             b -> b.fieldNameInBuilder("name"))
   *         .build();
   * }</pre>
   *
   * @param condition the condition to evaluate
   * @param trueCase the consumer to apply if condition is true
   * @param falseCase the consumer to apply if condition is false (can be null)
   * @return this builder instance
   */
  public BuilderFieldDtoBuilder conditional(
      BooleanSupplier condition,
      Consumer<BuilderFieldDtoBuilder> trueCase,
      Consumer<BuilderFieldDtoBuilder> falseCase) {
    if (condition.getAsBoolean()) {
      trueCase.accept(this);
    } else if (falseCase != null) {
      falseCase.accept(this);
    }
    return this;
  }

  /**
   * Sets the value for <code>defaultValue</code> by executing the provided consumer.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setDefaultValue(String) setDefaultValue(String
   * defaultValue)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .defaultValue(sb -> sb.append("\"Ada Lovelace\""))
   *         .build();
   * }</pre>
   *
   * @param defaultValueStringBuilderConsumer consumer providing an instance of defaultValue
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder defaultValue(
      Consumer<StringBuilder> defaultValueStringBuilderConsumer) {
    StringBuilder builder = new StringBuilder();
    defaultValueStringBuilderConsumer.accept(builder);
    this.defaultValue = changedValue(builder.toString());
    return this;
  }

  /**
   * Sets the value for <code>defaultValue</code> by invoking the provided supplier.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setDefaultValue(String) setDefaultValue(String
   * defaultValue)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .defaultValue(() -> "\"Ada Lovelace\"")
   *         .build();
   * }</pre>
   *
   * @param defaultValueSupplier supplier for defaultValue
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder defaultValue(Supplier<String> defaultValueSupplier) {
    this.defaultValue = changedValue(defaultValueSupplier.get());
    return this;
  }

  /**
   * Sets the String value for <code>defaultValue</code> by using String.format(format, args). See
   * {@link String#format(String, Object...)} for details.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setDefaultValue(String) setDefaultValue(String
   * defaultValue)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .defaultValue("%s", "\"Ada Lovelace\"")
   *         .build();
   * }</pre>
   *
   * @param format A format string
   * @param args Arguments referenced by the format specifiers in the format string.
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder defaultValue(String format, Object... args) {
    this.defaultValue = changedValue(String.format(format, args));
    return this;
  }

  /**
   * Sets the value for <code>defaultValue</code>.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setDefaultValue(String) setDefaultValue(String
   * defaultValue)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .defaultValue("\"Ada Lovelace\"")
   *         .build();
   * }</pre>
   *
   * @param defaultValue defaultValue
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder defaultValue(String defaultValue) {
    this.defaultValue = changedValue(defaultValue);
    return this;
  }

  /**
   * Sets the value for <code>deprecationInfo</code> by invoking the provided supplier.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setDeprecationInfo(DeprecationInfoDto)
   * setDeprecationInfo(DeprecationInfoDto deprecationInfo)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .deprecationInfo(
   *             () ->
   *                 new DeprecationInfoDto(
   *                     AnnotationDtoBuilder.create().annotationType(Deprecated.class).build(),
   *                     "Use displayName instead."))
   *         .build();
   * }</pre>
   *
   * @param deprecationInfoSupplier supplier for deprecationInfo
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder deprecationInfo(
      Supplier<DeprecationInfoDto> deprecationInfoSupplier) {
    this.deprecationInfo = changedValue(deprecationInfoSupplier.get());
    return this;
  }

  /**
   * Sets the value for <code>deprecationInfo</code>.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setDeprecationInfo(DeprecationInfoDto)
   * setDeprecationInfo(DeprecationInfoDto deprecationInfo)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .deprecationInfo(
   *             new DeprecationInfoDto(
   *                 AnnotationDtoBuilder.create().annotationType(Deprecated.class).build(),
   *                 "Use displayName instead."))
   *         .build();
   * }</pre>
   *
   * @param deprecationInfo deprecationInfo
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder deprecationInfo(DeprecationInfoDto deprecationInfo) {
    this.deprecationInfo = changedValue(deprecationInfo);
    return this;
  }

  /**
   * Adds a single element to <code>fieldGenerics</code>.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setFieldGenerics(List)
   * setFieldGenerics(List<GenericParameterDto> fieldGenerics)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .fieldGeneric(GenericParameterDtoBuilder.create().name("T").build())
   *         .build();
   * }</pre>
   *
   * @param element the element to add
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder fieldGeneric(GenericParameterDto element) {
    List<GenericParameterDto> newCollection;
    if (this.fieldGenerics.isSet()) {
      newCollection = new ArrayList<>(this.fieldGenerics.value());
    } else {
      newCollection = new ArrayList<>();
    }
    newCollection.add(element);
    this.fieldGenerics = changedValue(newCollection);
    return this;
  }

  /**
   * Appends one element to <code>fieldGenerics</code>, configured through its builder.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .fieldGeneric(b -> b.name("T"))
   *         .build();
   * }</pre>
   *
   * @param fieldGenericBuilderConsumer consumer configuring the new element (not null)
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder fieldGeneric(
      Consumer<GenericParameterDtoBuilder> fieldGenericBuilderConsumer) {
    GenericParameterDtoBuilder elementBuilder = new GenericParameterDtoBuilder();
    fieldGenericBuilderConsumer.accept(elementBuilder);
    return fieldGeneric(elementBuilder.build());
  }

  /**
   * Appends elements to <code>fieldGenerics</code>, each configured through its builder.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .fieldGeneric(b -> b.name("T"), b -> b.name("U"))
   *         .build();
   * }</pre>
   *
   * @param fieldGenericBuilderConsumers consumers configuring the new elements (not null)
   * @return current instance of builder
   */
  @SafeVarargs
  public final BuilderFieldDtoBuilder fieldGeneric(
      Consumer<GenericParameterDtoBuilder>... fieldGenericBuilderConsumers) {
    for (Consumer<GenericParameterDtoBuilder> consumer : fieldGenericBuilderConsumers) {
      fieldGeneric(consumer);
    }
    return this;
  }

  /**
   * Sets the value for <code>fieldGenerics</code> by invoking the provided supplier.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setFieldGenerics(List)
   * setFieldGenerics(List<GenericParameterDto> fieldGenerics)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .fieldGenerics(() -> List.of(GenericParameterDtoBuilder.create().name("T").build()))
   *         .build();
   * }</pre>
   *
   * @param fieldGenericsSupplier supplier for fieldGenerics
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder fieldGenerics(
      Supplier<List<GenericParameterDto>> fieldGenericsSupplier) {
    this.fieldGenerics = changedValue(fieldGenericsSupplier.get());
    return this;
  }

  /**
   * Sets the value for <code>fieldGenerics</code>.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setFieldGenerics(List)
   * setFieldGenerics(List<GenericParameterDto> fieldGenerics)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .fieldGenerics(List.of(GenericParameterDtoBuilder.create().name("T").build()))
   *         .build();
   * }</pre>
   *
   * @param fieldGenerics fieldGenerics
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder fieldGenerics(List<GenericParameterDto> fieldGenerics) {
    this.fieldGenerics = changedValue(fieldGenerics);
    return this;
  }

  /**
   * Sets <code>fieldType</code> to a TypeNameGeneric built from the given generic outer type and
   * type arguments.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("aliases")
   *         .fieldTypeGeneric(List.class, String.class)
   *         .build();
   * }</pre>
   *
   * @param outerType the generic outer type and type arguments
   * @param innerTypeArguments the generic outer type and type arguments
   * @return fluent {@code builder} instance
   */
  public BuilderFieldDtoBuilder fieldTypeGeneric(
      Class<?> outerType, Class<?>... innerTypeArguments) {
    return fieldType(TypeNameGeneric.of(outerType, innerTypeArguments));
  }

  /**
   * Sets <code>fieldType</code> to a TypeNameGeneric built from the given generic outer type and
   * type arguments.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("aliases")
   *         .fieldTypeGeneric(TypeName.of(List.class), TypeName.of(String.class))
   *         .build();
   * }</pre>
   *
   * @param outerType the generic outer type and type arguments
   * @param innerTypeArguments the generic outer type and type arguments
   * @return fluent {@code builder} instance
   */
  public BuilderFieldDtoBuilder fieldTypeGeneric(
      TypeName outerType, TypeName... innerTypeArguments) {
    return fieldType(TypeNameGeneric.of(outerType, innerTypeArguments));
  }

  /**
   * Sets the value for <code>fieldNameInBuilder</code> by executing the provided consumer.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setFieldNameInBuilder(String)
   * setFieldNameInBuilder(String fieldNameInBuilder)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldType(String.class)
   *         .fieldNameInBuilder(sb -> sb.append("name"))
   *         .build();
   * }</pre>
   *
   * @param fieldNameInBuilderStringBuilderConsumer consumer providing an instance of
   *     fieldNameInBuilder
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder fieldNameInBuilder(
      Consumer<StringBuilder> fieldNameInBuilderStringBuilderConsumer) {
    StringBuilder builder = new StringBuilder();
    fieldNameInBuilderStringBuilderConsumer.accept(builder);
    this.fieldNameInBuilder = changedValue(builder.toString());
    return this;
  }

  /**
   * Sets the value for <code>fieldNameInBuilder</code> by invoking the provided supplier.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setFieldNameInBuilder(String)
   * setFieldNameInBuilder(String fieldNameInBuilder)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldType(String.class)
   *         .fieldNameInBuilder(() -> "name")
   *         .build();
   * }</pre>
   *
   * @param fieldNameInBuilderSupplier supplier for fieldNameInBuilder
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder fieldNameInBuilder(Supplier<String> fieldNameInBuilderSupplier) {
    this.fieldNameInBuilder = changedValue(fieldNameInBuilderSupplier.get());
    return this;
  }

  /**
   * Sets the String value for <code>fieldNameInBuilder</code> by using String.format(format, args).
   * See {@link String#format(String, Object...)} for details.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setFieldNameInBuilder(String)
   * setFieldNameInBuilder(String fieldNameInBuilder)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldType(String.class)
   *         .fieldNameInBuilder("%s", "name")
   *         .build();
   * }</pre>
   *
   * @param format A format string
   * @param args Arguments referenced by the format specifiers in the format string.
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder fieldNameInBuilder(String format, Object... args) {
    this.fieldNameInBuilder = changedValue(String.format(format, args));
    return this;
  }

  /**
   * Sets the value for <code>fieldNameInBuilder</code>.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setFieldNameInBuilder(String)
   * setFieldNameInBuilder(String fieldNameInBuilder)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldType(String.class)
   *         .fieldNameInBuilder("name")
   *         .build();
   * }</pre>
   *
   * @param fieldNameInBuilder fieldNameInBuilder
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder fieldNameInBuilder(String fieldNameInBuilder) {
    this.fieldNameInBuilder = changedValue(fieldNameInBuilder);
    return this;
  }

  /**
   * Sets the value for <code>fieldType</code> by invoking the provided supplier.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setFieldType(TypeName) setFieldType(TypeName
   * fieldType)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(() -> TypeName.of(String.class))
   *         .build();
   * }</pre>
   *
   * @param fieldTypeSupplier supplier for fieldType
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder fieldType(Supplier<TypeName> fieldTypeSupplier) {
    this.fieldType = changedValue(fieldTypeSupplier.get());
    return this;
  }

  /**
   * Sets the value for <code>fieldType</code>.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setFieldType(TypeName) setFieldType(TypeName
   * fieldType)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(TypeName.of(String.class))
   *         .build();
   * }</pre>
   *
   * @param fieldType fieldType
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder fieldType(TypeName fieldType) {
    this.fieldType = changedValue(fieldType);
    return this;
  }

  /**
   * Sets <code>fieldType</code> by class.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .build();
   * }</pre>
   *
   * @param fieldType the class to set as <code>fieldType</code>
   * @return fluent {@code builder} instance
   */
  public BuilderFieldDtoBuilder fieldType(Class<?> fieldType) {
    return fieldType(TypeName.of(fieldType));
  }

  /**
   * Sets the value for <code>fieldType</code> from a package and simple class name.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType("java.lang", "String")
   *         .build();
   * }</pre>
   *
   * @param packageName package of the type
   * @param className simple name of the type
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder fieldType(String packageName, String className) {
    return fieldType(new TypeName(packageName, className));
  }

  /**
   * Sets <code>fieldType</code> to a TypeNameArray built from the given array component type.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("aliases")
   *         .fieldTypeArray(String.class)
   *         .build();
   * }</pre>
   *
   * @param innerClass the array component type
   * @return fluent {@code builder} instance
   */
  public BuilderFieldDtoBuilder fieldTypeArray(Class<?> innerClass) {
    return fieldType(TypeNameArray.of(innerClass));
  }

  /**
   * Sets <code>fieldType</code> to a TypeNameArray built from the given array component type.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("aliases")
   *         .fieldTypeArray(TypeName.of(String.class))
   *         .build();
   * }</pre>
   *
   * @param innerType the array component type
   * @return fluent {@code builder} instance
   */
  public BuilderFieldDtoBuilder fieldTypeArray(TypeName innerType) {
    return fieldType(TypeNameArray.of(innerType));
  }

  /**
   * Sets <code>fieldType</code> to a TypeNameList built from the given list element type.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("aliases")
   *         .fieldTypeList(String.class)
   *         .build();
   * }</pre>
   *
   * @param elementClass the list element type
   * @return fluent {@code builder} instance
   */
  public BuilderFieldDtoBuilder fieldTypeList(Class<?> elementClass) {
    return fieldType(TypeNameList.of(elementClass));
  }

  /**
   * Sets <code>fieldType</code> to a TypeNameList built from the given list element type.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("aliases")
   *         .fieldTypeList(TypeName.of(String.class))
   *         .build();
   * }</pre>
   *
   * @param elementType the list element type
   * @return fluent {@code builder} instance
   */
  public BuilderFieldDtoBuilder fieldTypeList(TypeName elementType) {
    return fieldType(TypeNameList.of(elementType));
  }

  /**
   * Sets <code>fieldType</code> to a TypeNameMap built from the given map key and value types.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("namesByLocale")
   *         .fieldTypeMap(String.class, String.class)
   *         .build();
   * }</pre>
   *
   * @param keyClass the map key and value types
   * @param valueClass the map key and value types
   * @return fluent {@code builder} instance
   */
  public BuilderFieldDtoBuilder fieldTypeMap(Class<?> keyClass, Class<?> valueClass) {
    return fieldType(TypeNameMap.of(keyClass, valueClass));
  }

  /**
   * Sets <code>fieldType</code> to a TypeNameMap built from the given map key and value types.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("namesByLocale")
   *         .fieldTypeMap(TypeName.of(String.class), TypeName.of(String.class))
   *         .build();
   * }</pre>
   *
   * @param keyType the map key and value types
   * @param valueType the map key and value types
   * @return fluent {@code builder} instance
   */
  public BuilderFieldDtoBuilder fieldTypeMap(TypeName keyType, TypeName valueType) {
    return fieldType(TypeNameMap.of(keyType, valueType));
  }

  /**
   * Sets <code>fieldType</code> to a TypeNameSet built from the given set element type.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("aliases")
   *         .fieldTypeSet(String.class)
   *         .build();
   * }</pre>
   *
   * @param elementClass the set element type
   * @return fluent {@code builder} instance
   */
  public BuilderFieldDtoBuilder fieldTypeSet(Class<?> elementClass) {
    return fieldType(TypeNameSet.of(elementClass));
  }

  /**
   * Sets <code>fieldType</code> to a TypeNameSet built from the given set element type.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("aliases")
   *         .fieldTypeSet(TypeName.of(String.class))
   *         .build();
   * }</pre>
   *
   * @param elementType the set element type
   * @return fluent {@code builder} instance
   */
  public BuilderFieldDtoBuilder fieldTypeSet(TypeName elementType) {
    return fieldType(TypeNameSet.of(elementType));
  }

  /**
   * Sets the value for <code>getterInfo</code> using a builder consumer that produces the value.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setGetterInfo(GetterInfoDto)
   * setGetterInfo(GetterInfoDto getterInfo)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .getterInfo(
   *             b -> {
   *               b.getterName("getName");
   *               b.deprecated(false);
   *             })
   *         .build();
   * }</pre>
   *
   * @param getterInfoBuilderConsumer consumer providing an instance of a builder for getterInfo
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder getterInfo(
      Consumer<GetterInfoDtoBuilder> getterInfoBuilderConsumer) {
    GetterInfoDtoBuilder builder =
        this.getterInfo.isSet()
            ? new GetterInfoDtoBuilder(this.getterInfo.value())
            : GetterInfoDtoBuilder.create();
    getterInfoBuilderConsumer.accept(builder);
    this.getterInfo = changedValue(builder.build());
    return this;
  }

  /**
   * Sets the value for <code>getterInfo</code> by invoking the provided supplier.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setGetterInfo(GetterInfoDto)
   * setGetterInfo(GetterInfoDto getterInfo)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .getterInfo(
   *             () -> GetterInfoDtoBuilder.create().getterName("getName").deprecated(false).build())
   *         .build();
   * }</pre>
   *
   * @param getterInfoSupplier supplier for getterInfo
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder getterInfo(Supplier<GetterInfoDto> getterInfoSupplier) {
    this.getterInfo = changedValue(getterInfoSupplier.get());
    return this;
  }

  /**
   * Sets the value for <code>getterInfo</code>.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setGetterInfo(GetterInfoDto)
   * setGetterInfo(GetterInfoDto getterInfo)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .getterInfo(
   *             GetterInfoDtoBuilder.create().getterName("getName").deprecated(false).build())
   *         .build();
   * }</pre>
   *
   * @param getterInfo getterInfo
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder getterInfo(GetterInfoDto getterInfo) {
    this.getterInfo = changedValue(getterInfo);
    return this;
  }

  /**
   * Adds a single element to <code>methods</code>.
   *
   * <p>Configures {@link BuilderFieldDto#getMethods()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .method(
   *             BuilderMethodDtoBuilder.create()
   *                 .methodName("name")
   *                 .parameter(p -> p.parameterName("name").parameterTypeName(String.class))
   *                 .returnType(new TypeName("org.example", "PersonBuilder"))
   *                 .code("this.name = name; return this;")
   *                 .build())
   *         .build();
   * }</pre>
   *
   * @param element the element to add
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder method(BuilderMethodDto element) {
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
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .method(
   *             b ->
   *                 b.methodName("name")
   *                     .parameter(p -> p.parameterName("name").parameterTypeName(String.class))
   *                     .returnType(new TypeName("org.example", "PersonBuilder"))
   *                     .code("this.name = name; return this;"))
   *         .build();
   * }</pre>
   *
   * @param methodBuilderConsumer consumer configuring the new element (not null)
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder method(Consumer<BuilderMethodDtoBuilder> methodBuilderConsumer) {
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
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .methods(
   *             b ->
   *                 b.methodName("name")
   *                     .parameter(p -> p.parameterName("name").parameterTypeName(String.class))
   *                     .returnType(new TypeName("org.example", "PersonBuilder"))
   *                     .code("this.name = name; return this;"))
   *         .build();
   * }</pre>
   *
   * @param methodBuilderConsumers consumers configuring the new elements (not null)
   * @return current instance of builder
   */
  @SafeVarargs
  public final BuilderFieldDtoBuilder methods(
      Consumer<BuilderMethodDtoBuilder>... methodBuilderConsumers) {
    for (Consumer<BuilderMethodDtoBuilder> consumer : methodBuilderConsumers) {
      method(consumer);
    }
    return this;
  }

  /**
   * Sets the value for <code>methods</code> by invoking the provided supplier.
   *
   * <p>Configures {@link BuilderFieldDto#getMethods()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .methods(
   *             () ->
   *                 List.of(
   *                     BuilderMethodDtoBuilder.create()
   *                         .methodName("name")
   *                         .parameter(p -> p.parameterName("name").parameterTypeName(String.class))
   *                         .returnType(new TypeName("org.example", "PersonBuilder"))
   *                         .code("this.name = name; return this;")
   *                         .build()))
   *         .build();
   * }</pre>
   *
   * @param methodsSupplier supplier for methods
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder methods(Supplier<List<BuilderMethodDto>> methodsSupplier) {
    this.methods = changedValue(methodsSupplier.get());
    return this;
  }

  /**
   * Sets the value for <code>methods</code>.
   *
   * <p>Configures {@link BuilderFieldDto#getMethods()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .methods(
   *             List.of(
   *                 BuilderMethodDtoBuilder.create()
   *                     .methodName("name")
   *                     .parameter(p -> p.parameterName("name").parameterTypeName(String.class))
   *                     .returnType(new TypeName("org.example", "PersonBuilder"))
   *                     .code("this.name = name; return this;")
   *                     .build()))
   *         .build();
   * }</pre>
   *
   * @param methods methods
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder methods(List<BuilderMethodDto> methods) {
    this.methods = changedValue(methods);
    return this;
  }

  /**
   * Sets the value for <code>nonNullable</code> by invoking the provided supplier.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setNonNullable(boolean) setNonNullable(boolean
   * nonNullable)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .nonNullable(() -> true)
   *         .build();
   * }</pre>
   *
   * @param nonNullableSupplier boolean supplier for nonNullable
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder nonNullable(BooleanSupplier nonNullableSupplier) {
    this.nonNullable = changedValue(nonNullableSupplier.getAsBoolean());
    return this;
  }

  /**
   * Sets the value for <code>nonNullable</code>.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setNonNullable(boolean) setNonNullable(boolean
   * nonNullable)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .nonNullable(true)
   *         .build();
   * }</pre>
   *
   * @param nonNullable nonNullable
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder nonNullable(boolean nonNullable) {
    this.nonNullable = changedValue(nonNullable);
    return this;
  }

  /**
   * Sets the value for <code>javaDoc</code> using a builder consumer that produces the value.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setJavaDoc(JavadocDto) setJavaDoc(JavadocDto
   * javaDoc)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .javaDoc(b -> b.description("The person's display name."))
   *         .build();
   * }</pre>
   *
   * @param javaDocBuilderConsumer consumer providing an instance of a builder for javaDoc
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder javaDoc(Consumer<JavadocDtoBuilder> javaDocBuilderConsumer) {
    JavadocDtoBuilder builder =
        this.javaDoc.isSet()
            ? new JavadocDtoBuilder(this.javaDoc.value())
            : JavadocDtoBuilder.create();
    javaDocBuilderConsumer.accept(builder);
    this.javaDoc = changedValue(builder.build());
    return this;
  }

  /**
   * Sets the value for <code>javaDoc</code> by invoking the provided supplier.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setJavaDoc(JavadocDto) setJavaDoc(JavadocDto
   * javaDoc)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .javaDoc(
   *             () -> JavadocDtoBuilder.create().description("The person's display name.").build())
   *         .build();
   * }</pre>
   *
   * @param javaDocSupplier supplier for javaDoc
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder javaDoc(Supplier<JavadocDto> javaDocSupplier) {
    this.javaDoc = changedValue(javaDocSupplier.get());
    return this;
  }

  /**
   * Sets the value for <code>javaDoc</code>.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setJavaDoc(JavadocDto) setJavaDoc(JavadocDto
   * javaDoc)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .javaDoc(JavadocDtoBuilder.create().description("The person's display name.").build())
   *         .build();
   * }</pre>
   *
   * @param javaDoc javaDoc
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder javaDoc(JavadocDto javaDoc) {
    this.javaDoc = changedValue(javaDoc);
    return this;
  }

  /**
   * Sets the value for <code>originalFieldName</code> by executing the provided consumer.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setOriginalFieldName(String)
   * setOriginalFieldName(String originalFieldName)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .originalFieldName(sb -> sb.append("name"))
   *         .build();
   * }</pre>
   *
   * @param originalFieldNameStringBuilderConsumer consumer providing an instance of
   *     originalFieldName
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder originalFieldName(
      Consumer<StringBuilder> originalFieldNameStringBuilderConsumer) {
    StringBuilder builder = new StringBuilder();
    originalFieldNameStringBuilderConsumer.accept(builder);
    this.originalFieldName = changedValue(builder.toString());
    return this;
  }

  /**
   * Sets the value for <code>originalFieldName</code> by invoking the provided supplier.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setOriginalFieldName(String)
   * setOriginalFieldName(String originalFieldName)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .originalFieldName(() -> "name")
   *         .build();
   * }</pre>
   *
   * @param originalFieldNameSupplier supplier for originalFieldName
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder originalFieldName(Supplier<String> originalFieldNameSupplier) {
    this.originalFieldName = changedValue(originalFieldNameSupplier.get());
    return this;
  }

  /**
   * Sets the String value for <code>originalFieldName</code> by using String.format(format, args).
   * See {@link String#format(String, Object...)} for details.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setOriginalFieldName(String)
   * setOriginalFieldName(String originalFieldName)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .originalFieldName("%s", "name")
   *         .build();
   * }</pre>
   *
   * @param format A format string
   * @param args Arguments referenced by the format specifiers in the format string.
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder originalFieldName(String format, Object... args) {
    this.originalFieldName = changedValue(String.format(format, args));
    return this;
  }

  /**
   * Sets the value for <code>originalFieldName</code>.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setOriginalFieldName(String)
   * setOriginalFieldName(String originalFieldName)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .originalFieldName("name")
   *         .build();
   * }</pre>
   *
   * @param originalFieldName originalFieldName
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder originalFieldName(String originalFieldName) {
    this.originalFieldName = changedValue(originalFieldName);
    return this;
  }

  /**
   * Sets the value for <code>originalJavaDocDescription</code> by executing the provided consumer.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setOriginalJavaDocDescription(String)
   * setOriginalJavaDocDescription(String originalJavaDocDescription)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .originalJavaDocDescription(sb -> sb.append("The person's display name."))
   *         .build();
   * }</pre>
   *
   * @param originalJavaDocDescriptionStringBuilderConsumer consumer providing an instance of
   *     originalJavaDocDescription
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder originalJavaDocDescription(
      Consumer<StringBuilder> originalJavaDocDescriptionStringBuilderConsumer) {
    StringBuilder builder = new StringBuilder();
    originalJavaDocDescriptionStringBuilderConsumer.accept(builder);
    this.originalJavaDocDescription = changedValue(builder.toString());
    return this;
  }

  /**
   * Sets the value for <code>originalJavaDocDescription</code> by invoking the provided supplier.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setOriginalJavaDocDescription(String)
   * setOriginalJavaDocDescription(String originalJavaDocDescription)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .originalJavaDocDescription(() -> "The person's display name.")
   *         .build();
   * }</pre>
   *
   * @param originalJavaDocDescriptionSupplier supplier for originalJavaDocDescription
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder originalJavaDocDescription(
      Supplier<String> originalJavaDocDescriptionSupplier) {
    this.originalJavaDocDescription = changedValue(originalJavaDocDescriptionSupplier.get());
    return this;
  }

  /**
   * Sets the String value for <code>originalJavaDocDescription</code> by using
   * String.format(format, args). See {@link String#format(String, Object...)} for details.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setOriginalJavaDocDescription(String)
   * setOriginalJavaDocDescription(String originalJavaDocDescription)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .originalJavaDocDescription("%s", "The person's display name.")
   *         .build();
   * }</pre>
   *
   * @param format A format string
   * @param args Arguments referenced by the format specifiers in the format string.
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder originalJavaDocDescription(String format, Object... args) {
    this.originalJavaDocDescription = changedValue(String.format(format, args));
    return this;
  }

  /**
   * Sets the value for <code>originalJavaDocDescription</code>.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setOriginalJavaDocDescription(String)
   * setOriginalJavaDocDescription(String originalJavaDocDescription)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .originalJavaDocDescription("The person's display name.")
   *         .build();
   * }</pre>
   *
   * @param originalJavaDocDescription originalJavaDocDescription
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder originalJavaDocDescription(String originalJavaDocDescription) {
    this.originalJavaDocDescription = changedValue(originalJavaDocDescription);
    return this;
  }

  /**
   * Adds a single element to <code>parameterAnnotations</code>.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setParameterAnnotations(List)
   * setParameterAnnotations(List<AnnotationDto> parameterAnnotations)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .parameterAnnotation(
   *             AnnotationDtoBuilder.create().annotationType(Deprecated.class).build())
   *         .build();
   * }</pre>
   *
   * @param element the element to add
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder parameterAnnotation(AnnotationDto element) {
    List<AnnotationDto> newCollection;
    if (this.parameterAnnotations.isSet()) {
      newCollection = new ArrayList<>(this.parameterAnnotations.value());
    } else {
      newCollection = new ArrayList<>();
    }
    newCollection.add(element);
    this.parameterAnnotations = changedValue(newCollection);
    return this;
  }

  /**
   * Adds one annotation of the given type to <code>parameterAnnotations</code>.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .parameterAnnotation(Deprecated.class)
   *         .build();
   * }</pre>
   *
   * @param annotationType the annotation type (not null)
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder parameterAnnotation(Class<?> annotationType) {
    return parameterAnnotation(
        AnnotationDtoBuilder.create().annotationType(annotationType).build());
  }

  /**
   * Adds one annotation of the given type to <code>parameterAnnotations</code>.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .parameterAnnotation("java.lang", "Deprecated")
   *         .build();
   * }</pre>
   *
   * @param packageName package of the annotation type
   * @param className simple name of the annotation type
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder parameterAnnotation(String packageName, String className) {
    return parameterAnnotation(
        AnnotationDtoBuilder.create().annotationType(packageName, className).build());
  }

  /**
   * Appends one element to <code>parameterAnnotations</code>, configured through its builder.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .parameterAnnotation(b -> b.annotationType(Deprecated.class))
   *         .build();
   * }</pre>
   *
   * @param parameterAnnotationBuilderConsumer consumer configuring the new element (not null)
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder parameterAnnotation(
      Consumer<AnnotationDtoBuilder> parameterAnnotationBuilderConsumer) {
    AnnotationDtoBuilder elementBuilder = AnnotationDtoBuilder.create();
    parameterAnnotationBuilderConsumer.accept(elementBuilder);
    return parameterAnnotation(elementBuilder.build());
  }

  /**
   * Appends elements to <code>parameterAnnotations</code>, each configured through its builder.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .parameterAnnotation(
   *             b -> b.annotationType(Deprecated.class), b -> b.annotationType(Deprecated.class))
   *         .build();
   * }</pre>
   *
   * @param parameterAnnotationBuilderConsumers consumers configuring the new elements (not null)
   * @return current instance of builder
   */
  @SafeVarargs
  public final BuilderFieldDtoBuilder parameterAnnotation(
      Consumer<AnnotationDtoBuilder>... parameterAnnotationBuilderConsumers) {
    for (Consumer<AnnotationDtoBuilder> consumer : parameterAnnotationBuilderConsumers) {
      parameterAnnotation(consumer);
    }
    return this;
  }

  /**
   * Sets the value for <code>parameterAnnotations</code> by invoking the provided supplier.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setParameterAnnotations(List)
   * setParameterAnnotations(List<AnnotationDto> parameterAnnotations)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .parameterAnnotations(
   *             () -> List.of(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build()))
   *         .build();
   * }</pre>
   *
   * @param parameterAnnotationsSupplier supplier for parameterAnnotations
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder parameterAnnotations(
      Supplier<List<AnnotationDto>> parameterAnnotationsSupplier) {
    this.parameterAnnotations = changedValue(parameterAnnotationsSupplier.get());
    return this;
  }

  /**
   * Sets the value for <code>parameterAnnotations</code>.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setParameterAnnotations(List)
   * setParameterAnnotations(List<AnnotationDto> parameterAnnotations)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .parameterAnnotations(
   *             List.of(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build()))
   *         .build();
   * }</pre>
   *
   * @param parameterAnnotations parameterAnnotations
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder parameterAnnotations(List<AnnotationDto> parameterAnnotations) {
    this.parameterAnnotations = changedValue(parameterAnnotations);
    return this;
  }

  /**
   * Sets the value for <code>setterName</code> by executing the provided consumer.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setSetterName(String) setSetterName(String
   * setterName)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .setterName(sb -> sb.append("setName"))
   *         .build();
   * }</pre>
   *
   * @param setterNameStringBuilderConsumer consumer providing an instance of setterName
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder setterName(
      Consumer<StringBuilder> setterNameStringBuilderConsumer) {
    StringBuilder builder = new StringBuilder();
    setterNameStringBuilderConsumer.accept(builder);
    this.setterName = changedValue(builder.toString());
    return this;
  }

  /**
   * Sets the value for <code>setterName</code> by invoking the provided supplier.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setSetterName(String) setSetterName(String
   * setterName)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .setterName(() -> "setName")
   *         .build();
   * }</pre>
   *
   * @param setterNameSupplier supplier for setterName
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder setterName(Supplier<String> setterNameSupplier) {
    this.setterName = changedValue(setterNameSupplier.get());
    return this;
  }

  /**
   * Sets the String value for <code>setterName</code> by using String.format(format, args). See
   * {@link String#format(String, Object...)} for details.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setSetterName(String) setSetterName(String
   * setterName)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .setterName("%s", "setName")
   *         .build();
   * }</pre>
   *
   * @param format A format string
   * @param args Arguments referenced by the format specifiers in the format string.
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder setterName(String format, Object... args) {
    this.setterName = changedValue(String.format(format, args));
    return this;
  }

  /**
   * Sets the value for <code>setterName</code>.
   *
   * <p>Generated from setter {@link BuilderFieldDto#setSetterName(String) setSetterName(String
   * setterName)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .setterName("setName")
   *         .build();
   * }</pre>
   *
   * @param setterName setterName
   * @return current instance of builder
   */
  public BuilderFieldDtoBuilder setterName(String setterName) {
    this.setterName = changedValue(setterName);
    return this;
  }

  /**
   * Builds the configured DTO instance.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * BuilderFieldDto result =
   *     BuilderFieldDtoBuilder.create()
   *         .fieldNameInBuilder("name")
   *         .fieldType(String.class)
   *         .build();
   * }</pre>
   */
  @Override
  public BuilderFieldDto build() {
    if (this.nonNullable.isSet() && this.nonNullable.value() == null) {
      throw new IllegalStateException(
          "Field 'nonNullable' is marked as non-null but null value was provided");
    }
    BuilderFieldDto result = new BuilderFieldDto();
    this.defaultValue.ifSet(result::setDefaultValue);
    this.deprecationInfo.ifSet(result::setDeprecationInfo);
    this.fieldGenerics.ifSet(result::setFieldGenerics);
    this.fieldNameInBuilder.ifSet(result::setFieldNameInBuilder);
    this.fieldType.ifSet(result::setFieldType);
    this.getterInfo.ifSet(result::setGetterInfo);
    this.javaDoc.ifSet(result::setJavaDoc);
    this.nonNullable.ifSet(result::setNonNullable);
    this.originalFieldName.ifSet(result::setOriginalFieldName);
    this.originalJavaDocDescription.ifSet(result::setOriginalJavaDocDescription);
    this.parameterAnnotations.ifSet(result::setParameterAnnotations);
    this.setterName.ifSet(result::setSetterName);
    this.methods.ifSet(values -> Objects.requireNonNull(values).forEach(result::addMethod));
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
    BuilderFieldDtoBuilder that = (BuilderFieldDtoBuilder) o;
    return new EqualsBuilder()
        .append(defaultValue, that.defaultValue)
        .append(deprecationInfo, that.deprecationInfo)
        .append(fieldGenerics, that.fieldGenerics)
        .append(fieldNameInBuilder, that.fieldNameInBuilder)
        .append(fieldType, that.fieldType)
        .append(getterInfo, that.getterInfo)
        .append(javaDoc, that.javaDoc)
        .append(nonNullable, that.nonNullable)
        .append(originalFieldName, that.originalFieldName)
        .append(originalJavaDocDescription, that.originalJavaDocDescription)
        .append(parameterAnnotations, that.parameterAnnotations)
        .append(setterName, that.setterName)
        .append(methods, that.methods)
        .isEquals();
  }

  @Override
  /** {@inheritDoc} */
  public int hashCode() {
    return new HashCodeBuilder(17, 37)
        .append(defaultValue)
        .append(deprecationInfo)
        .append(fieldGenerics)
        .append(fieldNameInBuilder)
        .append(fieldType)
        .append(getterInfo)
        .append(javaDoc)
        .append(nonNullable)
        .append(originalFieldName)
        .append(originalJavaDocDescription)
        .append(parameterAnnotations)
        .append(setterName)
        .append(methods)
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
        .append("defaultValue", this.defaultValue)
        .append("deprecationInfo", this.deprecationInfo)
        .append("fieldGenerics", this.fieldGenerics)
        .append("fieldNameInBuilder", this.fieldNameInBuilder)
        .append("fieldType", this.fieldType)
        .append("getterInfo", this.getterInfo)
        .append("javaDoc", this.javaDoc)
        .append("nonNullable", this.nonNullable)
        .append("originalFieldName", this.originalFieldName)
        .append("originalJavaDocDescription", this.originalJavaDocDescription)
        .append("parameterAnnotations", this.parameterAnnotations)
        .append("setterName", this.setterName)
        .append("methods", this.methods)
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
     * BuilderFieldDto person =
     *     BuilderFieldDtoBuilder.create()
     *         .fieldNameInBuilder("name")
     *         .fieldType(String.class)
     *         .build();
     * BuilderFieldDto updated =
     *     person
     *         .with(b -> b.fieldNameInBuilder("displayName"));
     * }</pre>
     *
     * @param b the consumer to apply modifications
     * @return the modified instance
     */
    default BuilderFieldDto with(Consumer<BuilderFieldDtoBuilder> b) {
      BuilderFieldDtoBuilder builder;
      try {
        builder = new BuilderFieldDtoBuilder(BuilderFieldDto.class.cast(this));
      } catch (ClassCastException ex) {
        throw new IllegalArgumentException(
            "The interface 'BuilderFieldDtoBuilder.With' should only be implemented by classes, which could be casted to 'BuilderFieldDto'",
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
     * BuilderFieldDto person =
     *     BuilderFieldDtoBuilder.create()
     *         .fieldNameInBuilder("name")
     *         .fieldType(String.class)
     *         .build();
     * BuilderFieldDto edited =
     *     person
     *         .with()
     *         .fieldNameInBuilder("displayName")
     *         .build();
     * }</pre>
     *
     * @return a builder initialized with this instance's values
     */
    default BuilderFieldDtoBuilder with() {
      try {
        return new BuilderFieldDtoBuilder(BuilderFieldDto.class.cast(this));
      } catch (ClassCastException ex) {
        throw new IllegalArgumentException(
            "The interface 'BuilderFieldDtoBuilder.With' should only be implemented by classes, which could be casted to 'BuilderFieldDto'",
            ex);
      }
    }
  }
}

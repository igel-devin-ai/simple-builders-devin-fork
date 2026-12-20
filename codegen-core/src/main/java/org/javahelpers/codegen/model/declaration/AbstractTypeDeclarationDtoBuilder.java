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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.javahelpers.codegen.builders.IBuilderBase;
import org.javahelpers.codegen.builders.TrackedValue;
import org.javahelpers.codegen.enums.AccessModifier;
import org.javahelpers.codegen.enums.FormattingMode;
import org.javahelpers.codegen.model.annotation.AnnotationDto;
import org.javahelpers.codegen.model.annotation.AnnotationDtoBuilder;
import org.javahelpers.codegen.model.core.GenerationTargetDto;
import org.javahelpers.codegen.model.imports.ImportStatement;
import org.javahelpers.codegen.model.imports.StaticImport;
import org.javahelpers.codegen.model.javadoc.JavadocDto;
import org.javahelpers.codegen.model.javadoc.JavadocDtoBuilder;
import org.javahelpers.codegen.model.method.MethodDto;
import org.javahelpers.codegen.model.method.MethodDtoBuilder;
import org.javahelpers.codegen.model.type.TypeName;

/**
 * Shared builder for {@link TypeDeclarationDto} names, visibility, annotations (including
 * duplicates), Javadoc, methods and nested declarations. Subclasses add kind-specific members;
 * Java-language constraints on method and field contents are validated separately.
 *
 * <p>The examples combine compatible settings and retain distinct objects for mutually exclusive
 * overloads.
 *
 * <h4>Example:</h4>
 *
 * <pre>{@code
 * ClassDeclarationDto personType =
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
 *         .build();
 * ClassDeclarationDto personTypeFromConsumer =
 *     ClassDeclarationDtoBuilder.create()
 *         .name("Person")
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
 *         .build();
 * ClassDeclarationDto personTypeByClass =
 *     ClassDeclarationDtoBuilder.create()
 *         .name("Person")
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
 *         .build();
 * ClassDeclarationDto personTypeByPackageAndName =
 *     ClassDeclarationDtoBuilder.create()
 *         .name("Person")
 *         .annotation("java.lang", "Deprecated")
 *         .javadoc("%s", "A person.")
 *         .methods(
 *             b -> {
 *               b.methodName("getName");
 *               b.returnType(String.class).code("return \"Ada Lovelace\";");
 *             })
 *         .importType(new TypeName("org.example", "Person"))
 *         .build();
 * ClassDeclarationDto personTypeWithAnnotations =
 *     ClassDeclarationDtoBuilder.create()
 *         .name("Person")
 *         .annotations(
 *             List.of(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build()))
 *         .importType(String.class)
 *         .build();
 * ClassDeclarationDto personTypeWithImports =
 *     ClassDeclarationDtoBuilder.create()
 *         .name("Person")
 *         .annotations(b -> b.annotationType(Deprecated.class))
 *         .imports(Set.of(new RegularImport(String.class)))
 *         .build();
 * ClassDeclarationDto personTypeWithImportsFromImport =
 *     ClassDeclarationDtoBuilder.create()
 *         .name("Person")
 *         .imports(new RegularImport(String.class))
 *         .build();
 * GenerationTargetDto personTarget =
 *     ClassDeclarationDtoBuilder.create()
 *         .name("Person")
 *         .packageName("org.example")
 *         .buildTarget();
 * }</pre>
 *
 * @param <T> the declaration type
 * @param <B> the concrete fluent builder type
 */
public abstract class AbstractTypeDeclarationDtoBuilder<
        T extends TypeDeclarationDto, B extends AbstractTypeDeclarationDtoBuilder<T, B>>
    implements IBuilderBase<T> {

  private TrackedValue<String> name = unsetValue();

  private TrackedValue<AccessModifier> visibility = unsetValue();

  private TrackedValue<JavadocDto> javadoc = unsetValue();

  private TrackedValue<List<AnnotationDto>> annotations = unsetValue();

  private TrackedValue<List<MethodDto>> methods = unsetValue();

  private TrackedValue<List<TypeDeclarationDto>> nestedTypes = unsetValue();

  private TrackedValue<String> unitPackageName = unsetValue();

  private TrackedValue<Set<ImportStatement>> unitImports = unsetValue();

  private TrackedValue<FormattingMode> unitFormattingMode = unsetValue();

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
  protected AbstractTypeDeclarationDtoBuilder() {}

  /**
   * Initializes a builder from a DTO, copying collection containers but retaining references to
   * their elements.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     new ClassDeclarationDtoBuilder(
   *         ClassDeclarationDtoBuilder.create().name("Person").build())
   *         .build();
   * }</pre>
   *
   * @param instance the source DTO to copy
   */
  protected AbstractTypeDeclarationDtoBuilder(T instance) {
    this.name = initialValue(instance.getName());
    this.visibility = initialValue(instance.getVisibility());
    this.javadoc = initialValue(instance.getJavadoc());
    this.annotations = initialValue(new ArrayList<>(instance.getAnnotations()));
    this.methods = initialValue(new ArrayList<>(instance.getMethods()));
    this.nestedTypes = initialValue(new ArrayList<>(instance.getNestedTypes()));
  }

  /**
   * Appends one entry to annotations.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .annotation(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build())
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public B annotation(AnnotationDto value) {
    List<AnnotationDto> values = new ArrayList<>(annotations.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.annotations = changedValue(values);
    return self();
  }

  /**
   * Appends annotations configured by the consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .annotation(b -> b.annotationType(Deprecated.class))
   *         .build();
   * }</pre>
   *
   * @param consumer configures the new value
   * @return this builder
   */
  public B annotation(Consumer<AnnotationDtoBuilder> consumer) {
    AnnotationDtoBuilder builder = AnnotationDtoBuilder.create();
    consumer.accept(builder);
    return annotation(builder.build());
  }

  /**
   * Appends an annotation identified by its Java class.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .annotation(Deprecated.class)
   *         .build();
   * }</pre>
   *
   * @param type the Java type
   * @return this builder
   */
  public B annotation(Class<?> type) {
    return annotation(AnnotationDtoBuilder.create().annotationType(type).build());
  }

  /**
   * Appends an annotation identified by its package and simple class name.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .annotation("java.lang", "Deprecated")
   *         .build();
   * }</pre>
   *
   * @param packageName the package name
   * @param className the simple class name
   * @return this builder
   */
  public B annotation(String packageName, String className) {
    return annotation(AnnotationDtoBuilder.create().annotationType(packageName, className).build());
  }

  /**
   * Replaces annotations, copying the collection container.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .annotations(
   *             List.of(AnnotationDtoBuilder.create().annotationType(Deprecated.class).build()))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public B annotations(List<AnnotationDto> values) {
    this.annotations = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return self();
  }

  /**
   * Appends annotations configured by each consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .annotations(b -> b.annotationType(Deprecated.class))
   *         .build();
   * }</pre>
   *
   * @param consumers configure the appended values
   * @return this builder
   */
  @SafeVarargs
  public final B annotations(Consumer<AnnotationDtoBuilder>... consumers) {
    for (Consumer<AnnotationDtoBuilder> consumer : consumers) {
      annotation(consumer);
    }
    return self();
  }

  /**
   * Appends a nested annotation type declaration configured by a consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .nestedAnnotationType(b -> b.name("PersonInfo"))
   *         .build();
   * }</pre>
   *
   * @param consumer configures the new value
   * @return this builder
   */
  public B nestedAnnotationType(Consumer<AnnotationTypeDeclarationDtoBuilder> consumer) {
    AnnotationTypeDeclarationDtoBuilder builder = AnnotationTypeDeclarationDtoBuilder.create();
    consumer.accept(builder);
    return nestedType(builder.build());
  }

  /**
   * Copies configured kind-specific members into the destination declaration.
   *
   * @param result the destination declaration
   */
  protected abstract void applyKindMembers(T result);

  /**
   * Evaluates the condition once and configures this builder with the matching consumer. A null
   * false-case consumer leaves it unchanged when the condition is false.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .conditional(
   *             () -> Boolean.getBoolean("person.publicApi"), b -> b.visibility(AccessModifier.PUBLIC))
   *         .build();
   * }</pre>
   *
   * @param condition the condition evaluated once
   * @param trueCase configures this builder when true
   * @return this builder
   */
  public B conditional(BooleanSupplier condition, Consumer<B> trueCase) {
    return conditional(condition, trueCase, null);
  }

  /**
   * Evaluates the condition once and configures this builder with the matching consumer. A null
   * false-case consumer leaves it unchanged when the condition is false.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .conditional(
   *             () -> Boolean.getBoolean("person.publicApi"),
   *             b -> b.visibility(AccessModifier.PUBLIC),
   *             b -> b.visibility(AccessModifier.PACKAGE_PRIVATE))
   *         .build();
   * }</pre>
   *
   * @param condition the condition evaluated once
   * @param trueCase configures this builder when true
   * @param falseCase configures this builder when false, or null
   * @return this builder
   */
  public B conditional(BooleanSupplier condition, Consumer<B> trueCase, Consumer<B> falseCase) {
    if (condition.getAsBoolean()) {
      trueCase.accept(self());
    } else if (falseCase != null) {
      falseCase.accept(self());
    }
    return self();
  }

  /**
   * Sets the declaration Javadoc.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .javadoc(JavadocDtoBuilder.create().description("A person.").build())
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public B javadoc(JavadocDto value) {
    this.javadoc = changedValue(value);
    return self();
  }

  /**
   * Sets the declaration Javadoc.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .javadoc(b -> b.description("A person."))
   *         .build();
   * }</pre>
   *
   * @param consumer configures the new value
   * @return this builder
   */
  public B javadoc(Consumer<JavadocDtoBuilder> consumer) {
    JavadocDtoBuilder builder = JavadocDtoBuilder.create();
    consumer.accept(builder);
    return javadoc(builder.build());
  }

  /**
   * Sets the declaration Javadoc.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .javadoc("A person.")
   *         .build();
   * }</pre>
   *
   * @param description the description
   * @return this builder
   */
  public B javadoc(String description) {
    return javadoc(j -> j.description(description));
  }

  /**
   * Formats the description once using String.format percent conversions and sets the Javadoc.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .javadoc("%s", "A person.")
   *         .build();
   * }</pre>
   *
   * @param format the percent-style format string
   * @param args the format arguments
   * @return this builder
   */
  public B javadoc(String format, Object... args) {
    return javadoc(String.format(format, args));
  }

  /**
   * Appends one entry to methods.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .method(
   *             MethodDtoBuilder.create()
   *                 .methodName("getName")
   *                 .returnType(String.class)
   *                 .code("return \"Ada Lovelace\";")
   *                 .build())
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public B method(MethodDto value) {
    List<MethodDto> values = new ArrayList<>(methods.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.methods = changedValue(values);
    return self();
  }

  /**
   * Appends methods configured by the consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .method(
   *             b -> {
   *               b.methodName("getName");
   *               b.returnType(String.class).code("return \"Ada Lovelace\";");
   *             })
   *         .build();
   * }</pre>
   *
   * @param consumer configures the new value
   * @return this builder
   */
  public B method(Consumer<MethodDtoBuilder> consumer) {
    MethodDtoBuilder builder = MethodDtoBuilder.create();
    consumer.accept(builder);
    return method(builder.build());
  }

  /**
   * Replaces methods, copying the collection container.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .methods(
   *             List.of(
   *                 MethodDtoBuilder.create()
   *                     .methodName("getName")
   *                     .returnType(String.class)
   *                     .code("return \"Ada Lovelace\";")
   *                     .build()))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public B methods(List<MethodDto> values) {
    this.methods = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return self();
  }

  /**
   * Appends methods configured by each consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .methods(
   *             b -> {
   *               b.methodName("getName");
   *               b.returnType(String.class).code("return \"Ada Lovelace\";");
   *             })
   *         .build();
   * }</pre>
   *
   * @param consumers configure the appended values
   * @return this builder
   */
  @SafeVarargs
  public final B methods(Consumer<MethodDtoBuilder>... consumers) {
    for (Consumer<MethodDtoBuilder> consumer : consumers) {
      method(consumer);
    }
    return self();
  }

  /**
   * Sets the simple declaration name, without a package qualifier.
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
   * @param value the value to use
   * @return this builder
   */
  public B name(String value) {
    this.name = changedValue(value);
    return self();
  }

  /**
   * Appends a nested class declaration configured by a consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .nestedClass(b -> b.name("Address"))
   *         .build();
   * }</pre>
   *
   * @param consumer configures the new value
   * @return this builder
   */
  public B nestedClass(Consumer<ClassDeclarationDtoBuilder> consumer) {
    ClassDeclarationDtoBuilder builder = ClassDeclarationDtoBuilder.create();
    consumer.accept(builder);
    return nestedType(builder.build());
  }

  /**
   * Appends a nested enum declaration configured by a consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .nestedEnum(
   *             b -> {
   *               b.name("PersonState")
   *                   .constant("READY")
   *                   .constant("NOT_READY");
   *             })
   *         .build();
   * }</pre>
   *
   * @param consumer configures the new value
   * @return this builder
   */
  public B nestedEnum(Consumer<EnumDeclarationDtoBuilder> consumer) {
    EnumDeclarationDtoBuilder builder = EnumDeclarationDtoBuilder.create();
    consumer.accept(builder);
    return nestedType(builder.build());
  }

  /**
   * Appends a nested interface declaration configured by a consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .nestedInterface(b -> b.name("PersonView"))
   *         .build();
   * }</pre>
   *
   * @param consumer configures the new value
   * @return this builder
   */
  public B nestedInterface(Consumer<InterfaceDeclarationDtoBuilder> consumer) {
    InterfaceDeclarationDtoBuilder builder = InterfaceDeclarationDtoBuilder.create();
    consumer.accept(builder);
    return nestedType(builder.build());
  }

  /**
   * Appends a nested record declaration configured by a consumer.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .nestedRecord(b -> b.name("PersonRecord"))
   *         .build();
   * }</pre>
   *
   * @param consumer configures the new value
   * @return this builder
   */
  public B nestedRecord(Consumer<RecordDeclarationDtoBuilder> consumer) {
    RecordDeclarationDtoBuilder builder = RecordDeclarationDtoBuilder.create();
    consumer.accept(builder);
    return nestedType(builder.build());
  }

  /**
   * Appends one entry to nested declarations.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .nestedType(ClassDeclarationDtoBuilder.create().name("Address").build())
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public B nestedType(TypeDeclarationDto value) {
    List<TypeDeclarationDto> values = new ArrayList<>(nestedTypes.valueOr(List.of()));
    values.add(Objects.requireNonNull(value));
    this.nestedTypes = changedValue(values);
    return self();
  }

  /**
   * Replaces nested declarations, copying the collection container.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .nestedTypes(List.of(ClassDeclarationDtoBuilder.create().name("Address").build()))
   *         .build();
   * }</pre>
   *
   * @param values the values to use
   * @return this builder
   */
  public B nestedTypes(List<TypeDeclarationDto> values) {
    this.nestedTypes = changedValue(new ArrayList<>(Objects.requireNonNull(values)));
    return self();
  }

  /**
   * Creates an empty declaration of the concrete kind.
   *
   * @return a new declaration
   */
  protected abstract T newDeclaration();

  /**
   * Returns the concrete builder for fluent chaining.
   *
   * @return this builder
   */
  protected abstract B self();

  /**
   * Sets declaration visibility; Java nesting rules are validated separately.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .visibility(AccessModifier.PUBLIC)
   *         .build();
   * }</pre>
   *
   * @param value the value to use
   * @return this builder
   */
  public B visibility(AccessModifier value) {
    this.visibility = changedValue(value);
    return self();
  }

  /**
   * Sets the package of the compilation unit for {@link #buildTarget()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .packageName("org.example")
   *         .build();
   * }</pre>
   *
   * @param value package of the generated unit, empty for the default package
   * @return this builder
   */
  public B packageName(String value) {
    unitPackageName = changedValue(Objects.requireNonNull(value));
    return self();
  }

  /**
   * Sets the formatting mode of the compilation unit for {@link #buildTarget()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .formattingMode(FormattingMode.NONE)
   *         .build();
   * }</pre>
   *
   * @param value formatting mode of the generated unit
   * @return this builder
   */
  public B formattingMode(FormattingMode value) {
    unitFormattingMode = changedValue(Objects.requireNonNull(value));
    return self();
  }

  /**
   * Appends an import statement to the compilation unit for {@link #buildTarget()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .importStatement(new RegularImport(String.class))
   *         .build();
   * }</pre>
   *
   * @param value the import to add
   * @return this builder
   */
  public B importStatement(ImportStatement value) {
    unitImportsCollector().add(value);
    return self();
  }

  /**
   * Appends a static import of a type member to the compilation unit for {@link #buildTarget()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .importStatic(TypeName.of(java.util.Objects.class), "requireNonNull")
   *         .build();
   * }</pre>
   *
   * @param type owning type of the member
   * @param member member name to import statically
   * @return this builder
   */
  public B importStatic(TypeName type, String member) {
    return importStatement(new StaticImport(type, member));
  }

  /**
   * Appends a static import of a type member identified by its Java class to the compilation unit
   * for {@link #buildTarget()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .importStatic(java.util.Objects.class, "requireNonNull")
   *         .build();
   * }</pre>
   *
   * @param type owning type of the member
   * @param member member name to import statically
   * @return this builder
   */
  public B importStatic(Class<?> type, String member) {
    return importStatic(TypeName.of(type), member);
  }

  /**
   * Appends a regular type import to the compilation unit for {@link #buildTarget()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .importType(new TypeName("org.example", "Person"))
   *         .build();
   * }</pre>
   *
   * @param value the type to import
   * @return this builder
   */
  public B importType(TypeName value) {
    ImportStatement.forType(value).forEach(this::importStatement);
    return self();
  }

  /**
   * Appends a regular type import identified by its Java class to the compilation unit for {@link
   * #buildTarget()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .importType(String.class)
   *         .build();
   * }</pre>
   *
   * @param value the type to import
   * @return this builder
   */
  public B importType(Class<?> value) {
    return importType(TypeName.of(value));
  }

  /**
   * Replaces the imports of the compilation unit for {@link #buildTarget()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .imports(Set.of(new RegularImport(String.class)))
   *         .build();
   * }</pre>
   *
   * @param values the imports to use
   * @return this builder
   */
  public B imports(Set<ImportStatement> values) {
    unitImports = changedValue(new LinkedHashSet<>(Objects.requireNonNull(values)));
    return self();
  }

  /**
   * Replaces the imports of the compilation unit for {@link #buildTarget()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * ClassDeclarationDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .imports(new RegularImport(String.class))
   *         .build();
   * }</pre>
   *
   * @param values the imports to use
   * @return this builder
   */
  public B imports(ImportStatement... values) {
    return imports(new LinkedHashSet<>(List.of(values)));
  }

  private Set<ImportStatement> unitImportsCollector() {
    if (!unitImports.isSet()) {
      unitImports = changedValue(new LinkedHashSet<>());
    }
    return unitImports.value();
  }

  /**
   * Builds the declaration for use as a nested type or as input to further model processing. Use
   * {@link #buildTarget()} instead when the declaration is the top-level type of a compilation unit
   * to be generated.
   *
   * @return the newly built declaration
   * @throws IllegalStateException if no name is configured
   */
  @Override
  /**
   * Builds a new DTO from the configured values without changing the builder.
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
   * @return the newly built DTO
   * @throws IllegalStateException if the name is missing or blank
   */
  public T build() {
    if (!name.isSet() || name.valueOr(null) == null || name.value().isBlank()) {
      throw new IllegalStateException("Required field 'name' must be set before calling build()");
    }
    T result = newDeclaration();
    name.ifSet(result::setName);
    visibility.ifSet(result::setVisibility);
    javadoc.ifSet(result::setJavadoc);
    annotations.ifSet(values -> result.getAnnotations().addAll(values));
    methods.ifSet(values -> result.getMethods().addAll(values));
    nestedTypes.ifSet(values -> result.getNestedTypes().addAll(values));
    applyKindMembers(result);
    return result;
  }

  /**
   * Builds the compilation unit for generation: the declaration as top-level type plus the package,
   * imports and formatting mode configured on this builder. Use {@link #build()} instead when the
   * declaration is meant as a nested type, where package, imports and formatting mode have no
   * meaning.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * GenerationTargetDto result =
   *     ClassDeclarationDtoBuilder.create()
   *         .name("Person")
   *         .packageName("org.example")
   *         .buildTarget();
   * }</pre>
   *
   * @return the newly built generation target
   * @throws IllegalStateException if no name is configured
   */
  public GenerationTargetDto buildTarget() {
    GenerationTargetDto result = new GenerationTargetDto();
    unitPackageName.ifSet(result::setPackageName);
    unitImports.ifSet(values -> result.getImports().addAll(values));
    unitFormattingMode.ifSet(result::setFormattingMode);
    result.setDeclaration(build());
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
    AbstractTypeDeclarationDtoBuilder that = (AbstractTypeDeclarationDtoBuilder) o;
    return new EqualsBuilder()
        .append(name, that.name)
        .append(visibility, that.visibility)
        .append(javadoc, that.javadoc)
        .append(annotations, that.annotations)
        .append(methods, that.methods)
        .append(nestedTypes, that.nestedTypes)
        .append(unitPackageName, that.unitPackageName)
        .append(unitImports, that.unitImports)
        .append(unitFormattingMode, that.unitFormattingMode)
        .isEquals();
  }

  @Override
  /** {@inheritDoc} */
  public int hashCode() {
    return new HashCodeBuilder(17, 37)
        .append(name)
        .append(visibility)
        .append(javadoc)
        .append(annotations)
        .append(methods)
        .append(nestedTypes)
        .append(unitPackageName)
        .append(unitImports)
        .append(unitFormattingMode)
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
        .append("name", name)
        .append("visibility", visibility)
        .append("javadoc", javadoc)
        .append("annotations", annotations)
        .append("methods", methods)
        .append("nestedTypes", nestedTypes)
        .append("packageName", unitPackageName)
        .append("imports", unitImports)
        .append("formattingMode", unitFormattingMode)
        .toString();
  }
}

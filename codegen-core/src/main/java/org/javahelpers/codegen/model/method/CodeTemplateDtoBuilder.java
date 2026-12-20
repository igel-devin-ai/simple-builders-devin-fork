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
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.javahelpers.codegen.builders.ArrayListBuilder;
import org.javahelpers.codegen.builders.HashSetBuilder;
import org.javahelpers.codegen.builders.IBuilderBase;
import org.javahelpers.codegen.builders.TrackedValue;
import org.javahelpers.codegen.model.imports.ImportStatement;
import org.javahelpers.codegen.model.imports.RegularImport;
import org.javahelpers.codegen.model.imports.StaticImport;
import org.javahelpers.codegen.model.type.TypeName;

/**
 * Builder for {@code org.javahelpers.codegen.model.method.CodeTemplateDto}.
 *
 * <p>This builder provides a fluent API for creating instances of
 * org.javahelpers.codegen.model.method.CodeTemplateDto with method chaining and validation. Use the
 * static {@code create()} method to obtain a new builder instance, configure the desired properties
 * using the setter methods, and then call {@code build()} to create the final DTO.
 *
 * <p>The example builds independent alternatives so each overload keeps its own result. Each chain
 * retains its result rather than overwriting an earlier choice.
 *
 * <h4>Example:</h4>
 *
 * <pre>{@code
 * CodeTemplateDto result =
 *     CodeTemplateDtoBuilder.create()
 *         .codeFormat("return name;")
 *         .build();
 * CodeTemplateDto alternative1 =
 *     CodeTemplateDtoBuilder.create()
 *         .codeFormat("return $name:N;")
 *         .codeArgument(new MethodCodeStringPlaceholder("name", "name"))
 *         .build();
 * CodeTemplateDto alternative2 =
 *     CodeTemplateDtoBuilder.create()
 *         .codeFormat("return $name:N;")
 *         .codeArgument("name", "name")
 *         .build();
 * CodeTemplateDto alternative3 =
 *     CodeTemplateDtoBuilder.create()
 *         .codeFormat("$personType:T person;")
 *         .codeArgument("personType", new TypeName("org.example", "Person"))
 *         .build();
 * CodeTemplateDto alternative4 =
 *     CodeTemplateDtoBuilder.create()
 *         .codeFormat("return $name:N;")
 *         .codeArguments(b -> b.add(new MethodCodeStringPlaceholder("name", "name")))
 *         .build();
 * CodeTemplateDto alternative5 =
 *     CodeTemplateDtoBuilder.create()
 *         .codeFormat("return $name:N;")
 *         .codeArguments(() -> List.of(new MethodCodeStringPlaceholder("name", "name")))
 *         .build();
 * CodeTemplateDto alternative6 =
 *     CodeTemplateDtoBuilder.create()
 *         .codeFormat("return $name:N;")
 *         .codeArguments(new MethodCodeStringPlaceholder("name", "name"))
 *         .build();
 * CodeTemplateDto alternative7 =
 *     CodeTemplateDtoBuilder.create()
 *         .codeFormat("return $name:N;")
 *         .codeArguments(List.of(new MethodCodeStringPlaceholder("name", "name")))
 *         .build();
 * CodeTemplateDto alternative8 =
 *     CodeTemplateDtoBuilder.create()
 *         .codeFormat("return Objects.requireNonNull(name);")
 *         .codeBlockImport(new RegularImport(java.util.Objects.class))
 *         .build();
 * CodeTemplateDto alternative9 =
 *     CodeTemplateDtoBuilder.create()
 *         .codeFormat("return Objects.requireNonNull(name);")
 *         .codeBlockImport(java.util.Objects.class)
 *         .build();
 * CodeTemplateDto alternative10 =
 *     CodeTemplateDtoBuilder.create()
 *         .codeFormat("return Objects.requireNonNull(name);")
 *         .codeBlockImport(TypeName.of(java.util.Objects.class))
 *         .build();
 * CodeTemplateDto alternative11 =
 *     CodeTemplateDtoBuilder.create()
 *         .codeFormat("return Objects.requireNonNull(name);")
 *         .codeBlockImports(new RegularImport(java.util.Objects.class))
 *         .build();
 * CodeTemplateDto alternative12 =
 *     CodeTemplateDtoBuilder.create()
 *         .codeFormat("return Objects.requireNonNull(name);")
 *         .codeBlockImports(b -> b.add(new RegularImport(java.util.Objects.class)))
 *         .build();
 * CodeTemplateDto alternative13 =
 *     CodeTemplateDtoBuilder.create()
 *         .codeFormat("return Objects.requireNonNull(name);")
 *         .codeBlockImports(() -> Set.of(new RegularImport(java.util.Objects.class)))
 *         .build();
 * CodeTemplateDto alternative14 =
 *     CodeTemplateDtoBuilder.create()
 *         .codeFormat("return Objects.requireNonNull(name);")
 *         .codeBlockImports(Set.of(new RegularImport(java.util.Objects.class)))
 *         .build();
 * CodeTemplateDto alternative15 =
 *     CodeTemplateDtoBuilder.create()
 *         .codeFormat("return requireNonNull(name);")
 *         .staticImport(java.util.Objects.class, "requireNonNull")
 *         .build();
 * CodeTemplateDto alternative16 =
 *     CodeTemplateDtoBuilder.create()
 *         .codeFormat(sb -> sb.append("return name;"))
 *         .build();
 * CodeTemplateDto alternative17 =
 *     CodeTemplateDtoBuilder.create()
 *         .codeFormat(() -> "return name;")
 *         .build();
 * CodeTemplateDto alternative18 =
 *     CodeTemplateDtoBuilder.create()
 *         .codeFormat("%s", "return name;")
 *         .build();
 * CodeTemplateDto alternative19 =
 *     CodeTemplateDtoBuilder.create()
 *         .codeFormat("return name;")
 *         .conditional(
 *             () -> Boolean.getBoolean("person.useDisplayName"),
 *             b -> b.codeFormat("return displayName;"))
 *         .build();
 * CodeTemplateDto alternative20 =
 *     CodeTemplateDtoBuilder.create()
 *         .conditional(
 *             () -> Boolean.getBoolean("person.useDisplayName"),
 *             b -> b.codeFormat("return displayName;"),
 *             b -> b.codeFormat("return name;"))
 *         .build();
 * CodeTemplateDto fresh =
 *     new CodeTemplateDtoBuilder()
 *         .codeFormat("return name;")
 *         .build();
 * CodeTemplateDto copy =
 *     new CodeTemplateDtoBuilder(result)
 *         .build();
 * class EditableTemplate extends CodeTemplateDto implements CodeTemplateDtoBuilder.With {}
 * EditableTemplate editable = new EditableTemplate();
 * editable.setCodeFormat("return name;");
 * CodeTemplateDto updated =
 *     editable
 *         .with(b -> b.codeFormat("return displayName;"));
 * CodeTemplateDto edited =
 *     editable
 *         .with()
 *         .codeFormat("return displayName;")
 *         .build();
 * }</pre>
 */
public class CodeTemplateDtoBuilder implements IBuilderBase<CodeTemplateDto> {

  /** Tracked value for <code>codeArguments</code>: the replacement collection (not null). */
  private TrackedValue<List<MethodCodePlaceholder<?>>> codeArguments = unsetValue();

  /** Tracked value for <code>codeBlockImports</code>: the replacement collection (not null). */
  private TrackedValue<Set<ImportStatement>> codeBlockImports = unsetValue();

  /** Tracked value for <code>codeFormat</code>: Codeformat. */
  private TrackedValue<String> codeFormat = unsetValue();

  /**
   * Creating a new builder for {@code org.javahelpers.codegen.model.method.CodeTemplateDto}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("return name;")
   *         .build();
   * }</pre>
   *
   * @return builder for {@code org.javahelpers.codegen.model.method.CodeTemplateDto}
   */
  public static CodeTemplateDtoBuilder create() {
    return new CodeTemplateDtoBuilder();
  }

  /**
   * Empty constructor of builder for {@code org.javahelpers.codegen.model.method.CodeTemplateDto}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     new CodeTemplateDtoBuilder()
   *         .codeFormat("return name;")
   *         .build();
   * }</pre>
   */
  public CodeTemplateDtoBuilder() {}

  /**
   * Initialisation of builder for {@code org.javahelpers.codegen.model.method.CodeTemplateDto} by a
   * instance.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto person =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("return name;")
   *         .build();
   * CodeTemplateDto copy =
   *     new CodeTemplateDtoBuilder(person)
   *         .build();
   * }</pre>
   *
   * @param instance object instance for initialisiation
   */
  public CodeTemplateDtoBuilder(CodeTemplateDto instance) {
    this.codeArguments = initialValue(instance.getCodeArguments());
    this.codeBlockImports = initialValue(instance.getCodeBlockImports());
    this.codeFormat = initialValue(instance.getCodeFormat());
  }

  /**
   * Adds a single element to <code>codeArguments</code>.
   *
   * <p>Configures {@link CodeTemplateDto#getCodeArguments()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("return $name:N;")
   *         .codeArgument(new MethodCodeStringPlaceholder("name", "name"))
   *         .build();
   * }</pre>
   *
   * @param element the element to add
   * @return current instance of builder
   */
  public CodeTemplateDtoBuilder codeArgument(MethodCodePlaceholder<?> element) {
    List<MethodCodePlaceholder<?>> newCollection;
    if (this.codeArguments.isSet()) {
      newCollection = new ArrayList<>(this.codeArguments.value());
    } else {
      newCollection = new ArrayList<>();
    }
    newCollection.add(element);
    this.codeArguments = changedValue(newCollection);
    return this;
  }

  /**
   * Adds a text placeholder argument for the code format (shortcut mirroring {@link
   * CodeTemplateDto#addArgument(String, String)}).
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("return $name:N;")
   *         .codeArgument("name", "name")
   *         .build();
   * }</pre>
   *
   * @param name name in codeformat
   * @param value value to fill in codeformat
   * @return current instance of builder
   */
  public CodeTemplateDtoBuilder codeArgument(String name, String value) {
    return codeArgument(new MethodCodeStringPlaceholder(name, value));
  }

  /**
   * Adds a type placeholder argument for the code format; the type is registered as code-block
   * import (shortcut mirroring {@link CodeTemplateDto#addArgument(String, TypeName)}).
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("$personType:T person;")
   *         .codeArgument("personType", new TypeName("org.example", "Person"))
   *         .build();
   * }</pre>
   *
   * @param name name in codeformat
   * @param value type value to fill in codeformat
   * @return current instance of builder
   */
  public CodeTemplateDtoBuilder codeArgument(String name, TypeName value) {
    codeBlockImport(value);
    return codeArgument(new MethodCodeTypePlaceholder(name, value));
  }

  /**
   * Sets the value for <code>codeArguments</code> using a builder consumer that produces the value.
   *
   * <p>Configures {@link CodeTemplateDto#getCodeArguments()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("return $name:N;")
   *         .codeArguments(b -> b.add(new MethodCodeStringPlaceholder("name", "name")))
   *         .build();
   * }</pre>
   *
   * @param codeArgumentsBuilderConsumer consumer providing an instance of a builder for the
   *     replacement collection (not null)
   * @return current instance of builder
   */
  public CodeTemplateDtoBuilder codeArguments(
      Consumer<ArrayListBuilder<MethodCodePlaceholder<?>>> codeArgumentsBuilderConsumer) {
    ArrayListBuilder<MethodCodePlaceholder<?>> builder =
        this.codeArguments.isSet()
            ? new ArrayListBuilder<MethodCodePlaceholder<?>>(this.codeArguments.value())
            : new ArrayListBuilder<MethodCodePlaceholder<?>>();
    codeArgumentsBuilderConsumer.accept(builder);
    this.codeArguments = changedValue(builder.build());
    return this;
  }

  /**
   * Sets the value for <code>codeArguments</code> by invoking the provided supplier.
   *
   * <p>Configures {@link CodeTemplateDto#getCodeArguments()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("return $name:N;")
   *         .codeArguments(() -> List.of(new MethodCodeStringPlaceholder("name", "name")))
   *         .build();
   * }</pre>
   *
   * @param codeArgumentsSupplier supplier for the replacement collection (not null)
   * @return current instance of builder
   */
  public CodeTemplateDtoBuilder codeArguments(
      Supplier<List<MethodCodePlaceholder<?>>> codeArgumentsSupplier) {
    this.codeArguments = changedValue(codeArgumentsSupplier.get());
    return this;
  }

  /**
   * Sets the value for <code>codeArguments</code>.
   *
   * <p>Configures {@link CodeTemplateDto#getCodeArguments()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("return $name:N;")
   *         .codeArguments(new MethodCodeStringPlaceholder("name", "name"))
   *         .build();
   * }</pre>
   *
   * @param codeArguments the replacement collection (not null)
   * @return current instance of builder
   */
  public CodeTemplateDtoBuilder codeArguments(MethodCodePlaceholder<?>... codeArguments) {
    this.codeArguments = changedValue(List.of(codeArguments));
    return this;
  }

  /**
   * Sets the value for <code>codeArguments</code>.
   *
   * <p>Configures {@link CodeTemplateDto#getCodeArguments()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("return $name:N;")
   *         .codeArguments(List.of(new MethodCodeStringPlaceholder("name", "name")))
   *         .build();
   * }</pre>
   *
   * @param codeArguments the replacement collection (not null)
   * @return current instance of builder
   */
  public CodeTemplateDtoBuilder codeArguments(List<MethodCodePlaceholder<?>> codeArguments) {
    this.codeArguments = changedValue(codeArguments);
    return this;
  }

  /**
   * Adds a single element to <code>codeBlockImports</code>.
   *
   * <p>Configures {@link CodeTemplateDto#getCodeBlockImports()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("return Objects.requireNonNull(name);")
   *         .codeBlockImport(new RegularImport(java.util.Objects.class))
   *         .build();
   * }</pre>
   *
   * @param element the element to add
   * @return current instance of builder
   */
  public CodeTemplateDtoBuilder codeBlockImport(ImportStatement element) {
    Set<ImportStatement> newCollection;
    if (this.codeBlockImports.isSet()) {
      newCollection = new LinkedHashSet<>(this.codeBlockImports.value());
    } else {
      newCollection = new LinkedHashSet<>();
    }
    newCollection.add(element);
    this.codeBlockImports = changedValue(newCollection);
    return this;
  }

  /**
   * Adds a code block import for the given class.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("return Objects.requireNonNull(name);")
   *         .codeBlockImport(java.util.Objects.class)
   *         .build();
   * }</pre>
   *
   * @param clazz class to import
   * @return this builder
   */
  public CodeTemplateDtoBuilder codeBlockImport(Class<?> clazz) {
    return codeBlockImport(new RegularImport(TypeName.of(clazz)));
  }

  /**
   * Adds a code block import for the given type.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("return Objects.requireNonNull(name);")
   *         .codeBlockImport(TypeName.of(java.util.Objects.class))
   *         .build();
   * }</pre>
   *
   * @param typeName type to import
   * @return this builder
   */
  public CodeTemplateDtoBuilder codeBlockImport(TypeName typeName) {
    ImportStatement.forType(typeName).forEach(this::codeBlockImport);
    return this;
  }

  /**
   * Sets the value for <code>codeBlockImports</code>.
   *
   * <p>Configures {@link CodeTemplateDto#getCodeBlockImports()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("return Objects.requireNonNull(name);")
   *         .codeBlockImports(new RegularImport(java.util.Objects.class))
   *         .build();
   * }</pre>
   *
   * @param codeBlockImports the replacement collection (not null)
   * @return current instance of builder
   */
  public CodeTemplateDtoBuilder codeBlockImports(ImportStatement... codeBlockImports) {
    this.codeBlockImports = changedValue(new LinkedHashSet<>(Arrays.asList(codeBlockImports)));
    return this;
  }

  /**
   * Sets the value for <code>codeBlockImports</code> using a builder consumer that produces the
   * value.
   *
   * <p>Configures {@link CodeTemplateDto#getCodeBlockImports()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("return Objects.requireNonNull(name);")
   *         .codeBlockImports(b -> b.add(new RegularImport(java.util.Objects.class)))
   *         .build();
   * }</pre>
   *
   * @param codeBlockImportsBuilderConsumer consumer providing an instance of a builder for the
   *     replacement collection (not null)
   * @return current instance of builder
   */
  public CodeTemplateDtoBuilder codeBlockImports(
      Consumer<HashSetBuilder<ImportStatement>> codeBlockImportsBuilderConsumer) {
    HashSetBuilder<ImportStatement> builder =
        this.codeBlockImports.isSet()
            ? new HashSetBuilder<ImportStatement>(this.codeBlockImports.value())
            : new HashSetBuilder<ImportStatement>();
    codeBlockImportsBuilderConsumer.accept(builder);
    this.codeBlockImports = changedValue(builder.build());
    return this;
  }

  /**
   * Sets the value for <code>codeBlockImports</code> by invoking the provided supplier.
   *
   * <p>Configures {@link CodeTemplateDto#getCodeBlockImports()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("return Objects.requireNonNull(name);")
   *         .codeBlockImports(() -> Set.of(new RegularImport(java.util.Objects.class)))
   *         .build();
   * }</pre>
   *
   * @param codeBlockImportsSupplier supplier for the replacement collection (not null)
   * @return current instance of builder
   */
  public CodeTemplateDtoBuilder codeBlockImports(
      Supplier<Set<ImportStatement>> codeBlockImportsSupplier) {
    this.codeBlockImports = changedValue(codeBlockImportsSupplier.get());
    return this;
  }

  /**
   * Sets the value for <code>codeBlockImports</code>.
   *
   * <p>Configures {@link CodeTemplateDto#getCodeBlockImports()}.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("return Objects.requireNonNull(name);")
   *         .codeBlockImports(Set.of(new RegularImport(java.util.Objects.class)))
   *         .build();
   * }</pre>
   *
   * @param codeBlockImports the replacement collection (not null)
   * @return current instance of builder
   */
  public CodeTemplateDtoBuilder codeBlockImports(Set<ImportStatement> codeBlockImports) {
    this.codeBlockImports = changedValue(codeBlockImports);
    return this;
  }

  /**
   * Adds a static import for a method/field used in the code block (shortcut mirroring {@link
   * CodeTemplateDto#addStaticImport}).
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("return requireNonNull(name);")
   *         .staticImport(java.util.Objects.class, "requireNonNull")
   *         .build();
   * }</pre>
   *
   * @param clazz the class containing the static member
   * @param memberName the name of the static member
   * @return current instance of builder
   */
  public CodeTemplateDtoBuilder staticImport(Class<?> clazz, String memberName) {
    return codeBlockImport(new StaticImport(TypeName.of(clazz), memberName));
  }

  /**
   * Sets the value for <code>codeFormat</code> by executing the provided consumer.
   *
   * <p>Generated from setter {@link CodeTemplateDto#setCodeFormat(String) setCodeFormat(String
   * codeFormat)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat(sb -> sb.append("return name;"))
   *         .build();
   * }</pre>
   *
   * @param codeFormatStringBuilderConsumer consumer providing an instance of Codeformat
   * @return current instance of builder
   */
  public CodeTemplateDtoBuilder codeFormat(
      Consumer<StringBuilder> codeFormatStringBuilderConsumer) {
    StringBuilder builder = new StringBuilder();
    codeFormatStringBuilderConsumer.accept(builder);
    this.codeFormat = changedValue(builder.toString());
    return this;
  }

  /**
   * Sets the value for <code>codeFormat</code> by invoking the provided supplier.
   *
   * <p>Generated from setter {@link CodeTemplateDto#setCodeFormat(String) setCodeFormat(String
   * codeFormat)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat(() -> "return name;")
   *         .build();
   * }</pre>
   *
   * @param codeFormatSupplier supplier for Codeformat
   * @return current instance of builder
   */
  public CodeTemplateDtoBuilder codeFormat(Supplier<String> codeFormatSupplier) {
    this.codeFormat = changedValue(codeFormatSupplier.get());
    return this;
  }

  /**
   * Sets the String value for <code>codeFormat</code> by using String.format(format, args). See
   * {@link String#format(String, Object...)} for details.
   *
   * <p>Generated from setter {@link CodeTemplateDto#setCodeFormat(String) setCodeFormat(String
   * codeFormat)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("%s", "return name;")
   *         .build();
   * }</pre>
   *
   * @param format A format string
   * @param args Arguments referenced by the format specifiers in the format string.
   * @return current instance of builder
   */
  public CodeTemplateDtoBuilder codeFormat(String format, Object... args) {
    this.codeFormat = changedValue(String.format(format, args));
    return this;
  }

  /**
   * Sets the value for <code>codeFormat</code>.
   *
   * <p>Generated from setter {@link CodeTemplateDto#setCodeFormat(String) setCodeFormat(String
   * codeFormat)}
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("return name;")
   *         .build();
   * }</pre>
   *
   * @param codeFormat Codeformat
   * @return current instance of builder
   */
  public CodeTemplateDtoBuilder codeFormat(String codeFormat) {
    this.codeFormat = changedValue(codeFormat);
    return this;
  }

  /**
   * Conditionally applies builder modifications if the condition is true.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("return name;")
   *         .conditional(
   *             () -> Boolean.getBoolean("person.useDisplayName"),
   *             b -> b.codeFormat("return displayName;"))
   *         .build();
   * }</pre>
   *
   * @param condition the condition to evaluate
   * @param yesCondition the consumer to apply if condition is true
   * @return this builder instance
   */
  public CodeTemplateDtoBuilder conditional(
      BooleanSupplier condition, Consumer<CodeTemplateDtoBuilder> yesCondition) {
    return conditional(condition, yesCondition, null);
  }

  /**
   * Conditionally applies builder modifications based on a condition evaluation.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .conditional(
   *             () -> Boolean.getBoolean("person.useDisplayName"),
   *             b -> b.codeFormat("return displayName;"),
   *             b -> b.codeFormat("return name;"))
   *         .build();
   * }</pre>
   *
   * @param condition the condition to evaluate
   * @param trueCase the consumer to apply if condition is true
   * @param falseCase the consumer to apply if condition is false (can be null)
   * @return this builder instance
   */
  public CodeTemplateDtoBuilder conditional(
      BooleanSupplier condition,
      Consumer<CodeTemplateDtoBuilder> trueCase,
      Consumer<CodeTemplateDtoBuilder> falseCase) {
    if (condition.getAsBoolean()) {
      trueCase.accept(this);
    } else if (falseCase != null) {
      falseCase.accept(this);
    }
    return this;
  }

  /**
   * Builds the configured DTO instance.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * CodeTemplateDto result =
   *     CodeTemplateDtoBuilder.create()
   *         .codeFormat("return name;")
   *         .build();
   * }</pre>
   */
  @Override
  public CodeTemplateDto build() {
    CodeTemplateDto result = new CodeTemplateDto();
    this.codeArguments.ifSet(
        values -> Objects.requireNonNull(values).forEach(result::addCodeArgument));
    this.codeBlockImports.ifSet(
        values -> result.getCodeBlockImports().addAll(Objects.requireNonNull(values)));
    this.codeFormat.ifSet(result::setCodeFormat);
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
    CodeTemplateDtoBuilder that = (CodeTemplateDtoBuilder) o;
    return new EqualsBuilder()
        .append(codeBlockImports, that.codeBlockImports)
        .append(codeFormat, that.codeFormat)
        .isEquals();
  }

  @Override
  /** {@inheritDoc} */
  public int hashCode() {
    return new HashCodeBuilder(17, 37).append(codeBlockImports).append(codeFormat).toHashCode();
  }

  /**
   * Returns a string representation of this builder, including the state of each tracked field.
   *
   * @return string representation of the builder
   */
  @Override
  public String toString() {
    return new ToStringBuilder(this)
        .append("codeArguments", this.codeArguments)
        .append("codeBlockImports", this.codeBlockImports)
        .append("codeFormat", this.codeFormat)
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
     * class EditableTemplate extends CodeTemplateDto implements CodeTemplateDtoBuilder.With {}
     * EditableTemplate person = new EditableTemplate();
     * person.setCodeFormat("return name;");
     * CodeTemplateDto updated =
     *     person
     *         .with(b -> b.codeFormat("return displayName;"));
     * }</pre>
     *
     * @param b the consumer to apply modifications
     * @return the modified instance
     */
    default CodeTemplateDto with(Consumer<CodeTemplateDtoBuilder> b) {
      CodeTemplateDtoBuilder builder;
      try {
        builder = new CodeTemplateDtoBuilder(CodeTemplateDto.class.cast(this));
      } catch (ClassCastException ex) {
        throw new IllegalArgumentException(
            "The interface 'CodeTemplateDtoBuilder.With' should only be implemented by classes, which could be casted to 'CodeTemplateDto'",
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
     * class EditableTemplate extends CodeTemplateDto implements CodeTemplateDtoBuilder.With {}
     * EditableTemplate person = new EditableTemplate();
     * person.setCodeFormat("return name;");
     * CodeTemplateDto edited =
     *     person
     *         .with()
     *         .codeFormat("return displayName;")
     *         .build();
     * }</pre>
     *
     * @return a builder initialized with this instance's values
     */
    default CodeTemplateDtoBuilder with() {
      try {
        return new CodeTemplateDtoBuilder(CodeTemplateDto.class.cast(this));
      } catch (ClassCastException ex) {
        throw new IllegalArgumentException(
            "The interface 'CodeTemplateDtoBuilder.With' should only be implemented by classes, which could be casted to 'CodeTemplateDto'",
            ex);
      }
    }
  }
}

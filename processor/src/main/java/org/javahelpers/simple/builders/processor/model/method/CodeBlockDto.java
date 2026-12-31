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

package org.javahelpers.simple.builders.processor.model.method;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.apache.commons.lang3.StringUtils;
import org.javahelpers.codegen.model.imports.ImportStatement;
import org.javahelpers.codegen.model.imports.StaticImport;
import org.javahelpers.codegen.model.method.MethodCodePlaceholder;
import org.javahelpers.codegen.model.method.MethodCodeStaticMethodReference;
import org.javahelpers.codegen.model.method.MethodCodeStringPlaceholder;
import org.javahelpers.codegen.model.method.MethodCodeTypePlaceholder;
import org.javahelpers.codegen.model.type.TypeName;

/**
 * A builder-domain code block: a format string with placeholders plus the imports the snippet
 * needs, carried as plain data right where the snippet is written (issue #580).
 *
 * <p>In Java, imports belong to the compilation unit only - the block-local channel exists for
 * ergonomics, not semantics. At assembly time, when the builder definition is mapped into core
 * DTOs, the imports are hoisted onto the {@code GenerationTargetDto} in one mechanical place, so
 * generators never deal with forwarding. Type imports needed by structured typed placeholders are
 * added automatically, as in the core template; the explicit channel is what plain-string code and
 * static or star imports need - the shapes a {@link TypeName} cannot express.
 */
public class CodeBlockDto {

  /** Format of code, holding placeholders for dynamic values. */
  private String codeFormat;

  /** Placeholder arguments of the code format, in insertion order. */
  private final List<MethodCodePlaceholder<?>> codeArguments = new ArrayList<>();

  /** Imports the snippet needs beyond what typed placeholders already carry. */
  private final Set<ImportStatement> snippetImports = new LinkedHashSet<>();

  /**
   * Appends a line of code to the block, formatted with the given arguments.
   *
   * @param formatted the format string
   * @param args the format arguments
   */
  public void append(String formatted, Object... args) {
    String formattedCode = args.length > 0 ? String.format(formatted, args) : formatted;
    if (StringUtils.isEmpty(codeFormat)) {
      codeFormat = formattedCode;
    } else {
      codeFormat += "\n" + formattedCode;
    }
  }

  /**
   * Sets the code format of the block.
   *
   * @param codeFormat the format string with placeholders
   */
  public void setCodeFormat(String codeFormat) {
    this.codeFormat = codeFormat;
  }

  /**
   * The code format of the block.
   *
   * @return the format string
   */
  public String getCodeFormat() {
    return codeFormat;
  }

  /**
   * Whether the block carries any code.
   *
   * @return true if a non-empty code format is set
   */
  public boolean hasCode() {
    return StringUtils.isNotEmpty(codeFormat);
  }

  /**
   * Adds a string-valued placeholder argument.
   *
   * @param name the placeholder label
   * @param value the replacement text
   */
  public void addArgument(String name, String value) {
    codeArguments.add(new MethodCodeStringPlaceholder(name, value));
  }

  /**
   * Adds a type-valued placeholder argument; the type is imported automatically.
   *
   * @param name the placeholder label
   * @param value the type rendered at the placeholder
   */
  public void addArgument(String name, TypeName value) {
    codeArguments.add(new MethodCodeTypePlaceholder(name, value));
    addImport(value);
  }

  /**
   * Adds a static-method placeholder argument; a static import for the method is recorded.
   *
   * @param name the placeholder label
   * @param owner the type owning the static method
   * @param methodName the static method name
   */
  public void addArgument(String name, TypeName owner, String methodName) {
    addStaticMethodReference(new MethodCodeStaticMethodReference(name, owner, methodName));
  }

  /**
   * Adds a static-method placeholder argument by qualified method name.
   *
   * @param name the placeholder label
   * @param qualifiedMethod the fully qualified method reference
   */
  public void addStaticMethodArgument(String name, String qualifiedMethod) {
    addStaticMethodReference(new MethodCodeStaticMethodReference(name, qualifiedMethod));
  }

  /**
   * Adds a static-method placeholder argument.
   *
   * @param reference the static method reference
   */
  public void addStaticMethodArgument(MethodCodeStaticMethodReference reference) {
    addStaticMethodReference(reference);
  }

  /**
   * Adds a placeholder argument directly.
   *
   * @param placeholder the placeholder to add
   */
  public void addCodeArgument(MethodCodePlaceholder<?> placeholder) {
    codeArguments.add(placeholder);
  }

  private void addStaticMethodReference(MethodCodeStaticMethodReference reference) {
    codeArguments.add(reference);
    snippetImports.add(new StaticImport(reference.getValue(), reference.getMethodName()));
  }

  /**
   * The placeholder arguments of the block.
   *
   * @return unmodifiable list of placeholders in insertion order
   */
  @SuppressWarnings("java:S1452")
  public List<MethodCodePlaceholder<?>> getCodeArguments() {
    return Collections.unmodifiableList(codeArguments);
  }

  /**
   * Adds an explicit import the snippet needs - for references in plain-string code that no typed
   * placeholder covers, and for static or star imports.
   *
   * @param typeName the type to import
   */
  public void addImport(TypeName typeName) {
    if (typeName != null) {
      snippetImports.addAll(ImportStatement.forType(typeName));
    }
  }

  /**
   * Adds an explicit import the snippet needs.
   *
   * @param clazz the type to import
   */
  public void addImport(Class<?> clazz) {
    addImport(TypeName.of(clazz));
  }

  /**
   * Adds a static import for a member of the given type - a shape no typed placeholder can express.
   *
   * @param clazz the type owning the static member
   * @param memberName the static member name
   */
  public void addStaticImport(Class<?> clazz, String memberName) {
    snippetImports.add(new StaticImport(TypeName.of(clazz), memberName));
  }

  /**
   * Adds an explicit import statement the snippet needs.
   *
   * @param importStatement the import statement
   */
  public void addImport(ImportStatement importStatement) {
    if (importStatement != null) {
      snippetImports.add(importStatement);
    }
  }

  /**
   * The imports the snippet needs, including the static imports of method-reference placeholders
   * and the types of typed placeholders.
   *
   * @return the mutable import set, hoisted onto the compilation unit at assembly time
   */
  public Set<ImportStatement> getSnippetImports() {
    return snippetImports;
  }

  /**
   * Transfers this block's format, arguments and imports into a core {@link MethodCodeDto} - the
   * assembly direction from the builder domain into core. The imports are handed to the per-block
   * core channel so that they take part in core's collision resolution, which hoists them onto the
   * compilation unit at render time. The core channel is the resolution input until its removal
   * (follow-up of issue #580); authoring them here keeps builder-domain snippets self-contained.
   *
   * @param target the core method code to fill
   */
  public void applyTo(org.javahelpers.codegen.model.method.MethodCodeDto target) {
    target.setCodeFormat(codeFormat);
    for (MethodCodePlaceholder<?> argument : codeArguments) {
      if (argument instanceof MethodCodeStringPlaceholder stringPlaceholder) {
        target.addArgument(stringPlaceholder.getLabel(), stringPlaceholder.getValue());
      } else if (argument instanceof MethodCodeStaticMethodReference methodReference) {
        target.addArgument(
            methodReference.getLabel(),
            methodReference.getValue(),
            methodReference.getMethodName());
      } else if (argument instanceof MethodCodeTypePlaceholder typePlaceholder) {
        target.addArgument(typePlaceholder.getLabel(), typePlaceholder.getValue());
      }
    }
    snippetImports.forEach(target.getCodeBlockImports()::add);
  }

  /**
   * Chainable registration of a static method reference, mirroring {@code MethodCodeDtoBuilder} for
   * custom generators: the reference is added as argument and its static import is tracked in the
   * snippet imports.
   *
   * @param reference the static method reference
   * @return this block for chaining
   */
  public CodeBlockDto codeArgumentStaticMethod(MethodCodeStaticMethodReference reference) {
    addCodeArgument(reference);
    snippetImports.add(new StaticImport(reference.getValue(), reference.getMethodName()));
    return this;
  }

  /**
   * Chainable variant of {@link #codeArgumentStaticMethod(MethodCodeStaticMethodReference)} taking
   * the qualified method as string (for example {@code com.example.Util.of}).
   *
   * @param name name of placeholder
   * @param qualifiedMethod fully qualified static method reference
   * @return this block for chaining
   */
  public CodeBlockDto codeArgumentStaticMethod(String name, String qualifiedMethod) {
    return codeArgumentStaticMethod(new MethodCodeStaticMethodReference(name, qualifiedMethod));
  }

  /**
   * Chainable variant of {@link #codeArgumentStaticMethod(MethodCodeStaticMethodReference)} taking
   * owner type and method name.
   *
   * @param name name of placeholder
   * @param owner type declaring the static method
   * @param methodName name of the static method
   * @return this block for chaining
   */
  public CodeBlockDto codeArgumentStaticMethod(String name, TypeName owner, String methodName) {
    return codeArgumentStaticMethod(new MethodCodeStaticMethodReference(name, owner, methodName));
  }

  /**
   * Chainable variant of {@link #setCodeFormat(String)} for fluent construction.
   *
   * @param format the format string with placeholders
   * @return this block
   */
  public CodeBlockDto codeFormat(String format) {
    setCodeFormat(format);
    return this;
  }

  /**
   * Chainable variant of {@link #addArgument(String, TypeName)} for fluent construction.
   *
   * @param name the placeholder label
   * @param value the type rendered at the placeholder
   * @return this block
   */
  public CodeBlockDto codeArgument(String name, TypeName value) {
    addArgument(name, value);
    return this;
  }

  /**
   * Chainable variant of {@link #addArgument(String, String)} for fluent construction.
   *
   * @param name the placeholder label
   * @param value the replacement text
   * @return this block
   */
  public CodeBlockDto codeArgument(String name, String value) {
    addArgument(name, value);
    return this;
  }

  /**
   * Chainable variant of {@link #addImport(Class)} for fluent construction.
   *
   * @param clazz the type to import
   * @return this block
   */
  public CodeBlockDto importType(Class<?> clazz) {
    addImport(clazz);
    return this;
  }

  /**
   * Chainable variant of {@link #addImport(TypeName)} for fluent construction.
   *
   * @param typeName the type to import
   * @return this block
   */
  public CodeBlockDto importType(TypeName typeName) {
    addImport(typeName);
    return this;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    CodeBlockDto that = (CodeBlockDto) o;
    return new org.apache.commons.lang3.builder.EqualsBuilder()
        .append(codeFormat, that.codeFormat)
        .append(codeArguments, that.codeArguments)
        .append(snippetImports, that.snippetImports)
        .isEquals();
  }

  @Override
  public int hashCode() {
    return new org.apache.commons.lang3.builder.HashCodeBuilder(17, 37)
        .append(codeFormat)
        .append(codeArguments)
        .append(snippetImports)
        .toHashCode();
  }

  @Override
  public String toString() {
    return new org.apache.commons.lang3.builder.ToStringBuilder(
            this, org.apache.commons.lang3.builder.ToStringStyle.SHORT_PREFIX_STYLE)
        .append("codeFormat", codeFormat)
        .append("codeArguments", codeArguments)
        .append("snippetImports", snippetImports)
        .toString();
  }
}

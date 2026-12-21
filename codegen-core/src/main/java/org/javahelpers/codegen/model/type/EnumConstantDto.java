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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;
import org.javahelpers.codegen.model.core.ClassFieldDto;
import org.javahelpers.codegen.model.expression.ValueExpression;
import org.javahelpers.codegen.model.method.MethodDto;

/**
 * A single enum constant: its name plus optional constructor argument expressions, e.g. {@code
 * FAST(100)} in {@code enum Speed { FAST(100) }}. Arguments are {@link ValueExpression} value
 * expressions — the same model as annotation members, including typed references whose imports are
 * collected during generation.
 *
 * <p>A constant may also carry a constant-specific class body with methods and fields, e.g. {@code
 * FAST(100) { @Override int speed() { return 100; } }} — following anonymous-class rules: no
 * constructors, no static members except constants, and every method must have a body.
 */
public class EnumConstantDto implements EnumConstantDtoBuilder.With {

  private String name;

  private final List<ValueExpression> arguments = new ArrayList<>();

  private final List<ClassFieldDto> fields = new ArrayList<>();

  private final List<MethodDto> methods = new ArrayList<>();

  /**
   * Gets the constructor argument expressions.
   *
   * @return unmodifiable list of argument expressions in source syntax
   */
  public List<ValueExpression> getArguments() {
    return Collections.unmodifiableList(arguments);
  }

  /**
   * Adds a constructor argument expression.
   *
   * @param argument argument in source syntax, e.g. {@code "100"} or {@code "Mode.FAST"}
   */
  public void addArgument(ValueExpression argument) {
    this.arguments.add(Objects.requireNonNull(argument, "argument cannot be null"));
  }

  /**
   * Adds a constructor argument as raw source expression, e.g. {@code "100"}.
   *
   * @param expression argument in source syntax, rendered verbatim
   */
  public void addArgument(String expression) {
    addArgument(new ValueExpression(expression, ValueExpression.Kind.RAW));
  }

  /**
   * Gets the fields of the constant-specific class body.
   *
   * @return unmodifiable list of body fields
   */
  public List<ClassFieldDto> getFields() {
    return Collections.unmodifiableList(fields);
  }

  /**
   * Adds a field to the constant-specific class body.
   *
   * @param field body field
   */
  public void addField(ClassFieldDto field) {
    this.fields.add(Objects.requireNonNull(field, "field cannot be null"));
  }

  /**
   * Gets the methods of the constant-specific class body.
   *
   * @return unmodifiable list of body methods
   */
  public List<MethodDto> getMethods() {
    return Collections.unmodifiableList(methods);
  }

  /**
   * Adds a method to the constant-specific class body.
   *
   * @param method body method
   */
  public void addMethod(MethodDto method) {
    this.methods.add(Objects.requireNonNull(method, "method cannot be null"));
  }

  /**
   * Gets the constant name.
   *
   * @return constant name
   */
  public String getName() {
    return name;
  }

  /**
   * Sets the constant name.
   *
   * @param name constant name
   */
  public void setName(String name) {
    this.name = Objects.requireNonNull(name, "name cannot be null");
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof EnumConstantDto other)) {
      return false;
    }
    return Objects.equals(name, other.name)
        && arguments.equals(other.arguments)
        && fields.equals(other.fields)
        && methods.equals(other.methods);
  }

  @Override
  public int hashCode() {
    return Objects.hash(name, arguments, fields, methods);
  }

  /**
   * Returns a deterministic structural representation for debugging and tests. This is not
   * backend-generated Java source: imports, annotations, generic signatures, collision handling and
   * placeholder resolution remain renderer responsibilities.
   */
  @Override
  public String toString() {
    if (name == null) {
      return super.toString();
    }
    StringBuilder result = new StringBuilder(name);
    if (!arguments.isEmpty()) {
      result.append('(');
      result.append(
          arguments.stream().map(ValueExpression::getValue).collect(Collectors.joining(", ")));
      result.append(')');
    }
    if (fields.isEmpty() && methods.isEmpty()) {
      return result.toString();
    }
    result.append(" {");
    fields.forEach(field -> result.append("\n  ").append(renderField(field)));
    methods.forEach(
        method -> result.append("\n  ").append(renderMethod(method).replace("\n", "\n  ")));
    result.append('\n').append('}');
    return result.toString();
  }

  private static String renderField(ClassFieldDto field) {
    StringBuilder result = new StringBuilder();
    if (field.getVisibility() != null) {
      result.append(field.getVisibility().toString().toLowerCase(Locale.ROOT)).append(' ');
    }
    if (field.isStatic()) {
      result.append("static ");
    }
    if (field.isFinal()) {
      result.append("final ");
    }
    if (field.getFieldType() != null) {
      result.append(field.getFieldType().getClassName()).append(' ');
    }
    result.append(field.getFieldName());
    if (field.getLiteralInitializer() != null) {
      result.append(" = ").append(field.getLiteralInitializer().getValue());
    }
    return result.append(';').toString();
  }

  private static String renderMethod(MethodDto method) {
    StringBuilder result = new StringBuilder(method.toString());
    if (!method.hasCode()) {
      return result.append(';').toString();
    }
    result.append(" {");
    String code = method.getMethodCodeDto().getCodeFormat();
    if (code != null && !code.isBlank()) {
      code.lines().forEach(line -> result.append("\n  ").append(line));
    }
    result.append('\n').append('}');
    return result.toString();
  }
}

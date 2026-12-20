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

import java.util.Objects;
import java.util.function.Consumer;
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
 *     .method(m -> m.methodName("speed").methodCode("return 100;").build())
 *     .build();
 * }</pre>
 */
public class EnumConstantDtoBuilder {

  private final EnumConstantDto instance = new EnumConstantDto();

  /**
   * Creates a new builder instance.
   *
   * @return new builder
   */
  public static EnumConstantDtoBuilder create() {
    return new EnumConstantDtoBuilder();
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
    instance.setName(name);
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
    instance.addArgument(expression);
    return this;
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
    instance.addArgument(expression);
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
    instance.addField(Objects.requireNonNull(field));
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
    instance.addMethod(Objects.requireNonNull(method));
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
  public EnumConstantDto build() {
    return instance;
  }
}

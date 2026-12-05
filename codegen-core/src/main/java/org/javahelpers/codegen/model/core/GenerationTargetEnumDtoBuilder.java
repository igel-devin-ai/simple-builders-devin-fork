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
package org.javahelpers.codegen.model.core;

import org.javahelpers.codegen.model.annotation.AnnotationMember;
import org.javahelpers.codegen.model.type.EnumConstantDto;
import org.javahelpers.codegen.model.type.TypeKind;

/**
 * Builder for a generation target of kind {@link TypeKind#ENUM}, exposing the helper functions
 * specific to this kind in addition to the common ones. Note: chained methods of the base builder
 * return the base type — kind-specific helpers should be used before or after the common chain or
 * in consumer style.
 */
public class GenerationTargetEnumDtoBuilder extends GenerationTargetClassDtoBuilder {

  /**
   * Creates a builder with kind preset to {@link TypeKind#ENUM}.
   *
   * @return builder with kind preset
   */
  public static GenerationTargetEnumDtoBuilder create() {
    GenerationTargetEnumDtoBuilder builder = new GenerationTargetEnumDtoBuilder();
    builder.kind(TypeKind.ENUM);
    return builder;
  }

  /**
   * Adds an enum constant by name.
   *
   * @param name constant name
   * @return current instance of builder
   */
  public GenerationTargetEnumDtoBuilder enumConstant(String name) {
    EnumConstantDto constant = new EnumConstantDto();
    constant.setName(name);
    this.enumConstants.add(constant);
    return this;
  }

  /**
   * Adds an enum constant with constructor arguments, e.g. {@code FAST(100)} — required when the
   * enum declares a constructor with parameters.
   *
   * @param name constant name
   * @param arguments constructor argument expressions in source syntax
   * @return current instance of builder
   */
  public GenerationTargetEnumDtoBuilder enumConstant(String name, String... arguments) {
    EnumConstantDto constant = new EnumConstantDto();
    constant.setName(name);
    for (String argument : arguments) {
      constant.addArgument(argument);
    }
    this.enumConstants.add(constant);
    return this;
  }

  /**
   * Adds an enum constant with constructor arguments as value expressions — the same model as
   * annotation members, e.g. typed class or enum constant references.
   *
   * @param name constant name
   * @param arguments constructor arguments
   * @return current instance of builder
   */
  public GenerationTargetEnumDtoBuilder enumConstant(String name, AnnotationMember... arguments) {
    EnumConstantDto constant = new EnumConstantDto();
    constant.setName(name);
    for (AnnotationMember argument : arguments) {
      constant.addArgument(argument);
    }
    this.enumConstants.add(constant);
    return this;
  }
}

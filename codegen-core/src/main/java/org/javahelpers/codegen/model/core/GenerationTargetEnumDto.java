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

import java.util.LinkedList;
import java.util.List;
import org.javahelpers.codegen.model.type.EnumConstantDto;
import org.javahelpers.codegen.model.type.TypeKind;

/**
 * Generation target of kind {@link TypeKind#ENUM}. Enums are really different from other type
 * kinds: they declare enum constants, cannot be generic, cannot extend a super type and their
 * constructors are never public. Modeling them as a dedicated type keeps these specifics off the
 * general target model — a plain class target cannot even carry enum constants anymore.
 */
public class GenerationTargetEnumDto extends GenerationTargetClassDto {

  private final List<EnumConstantDto> enumConstants = new LinkedList<>();

  /** Creates an enum target with kind preset to {@link TypeKind#ENUM}. */
  public GenerationTargetEnumDto() {
    setKind(TypeKind.ENUM);
  }

  /**
   * The kind of an enum target is fixed to {@link TypeKind#ENUM}; any other kind would strand the
   * enum constants on a non-enum type.
   *
   * @param kind must be {@link TypeKind#ENUM}
   */
  @Override
  public void setKind(TypeKind kind) {
    if (kind != TypeKind.ENUM) {
      throw new IllegalArgumentException("kind of an enum target cannot be changed from ENUM");
    }
    super.setKind(kind);
  }

  /**
   * Gets the enum constants.
   *
   * @return list of enum constants
   */
  @Override
  public List<EnumConstantDto> getEnumConstants() {
    return java.util.Collections.unmodifiableList(enumConstants);
  }

  /**
   * Adds an enum constant by name without constructor arguments.
   *
   * @param name constant name
   */
  public void addEnumConstant(String name) {
    EnumConstantDto constant = new EnumConstantDto();
    constant.setName(name);
    addEnumConstant(constant);
  }

  /**
   * Adds an enum constant.
   *
   * @param constant constant model
   */
  public void addEnumConstant(EnumConstantDto constant) {
    this.enumConstants.add(java.util.Objects.requireNonNull(constant, "constant cannot be null"));
  }
}

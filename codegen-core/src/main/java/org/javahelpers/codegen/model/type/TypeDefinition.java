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

import java.util.List;
import java.util.Set;
import org.javahelpers.codegen.model.annotation.InterfaceName;
import org.javahelpers.codegen.model.core.ClassFieldDto;
import org.javahelpers.codegen.model.method.ConstructorDto;
import org.javahelpers.codegen.model.method.MethodDto;

/**
 * Kind-dependent members of a type definition, shared by top-level generation targets ({@link
 * org.javahelpers.codegen.model.core.GenerationTargetClassDto}) and nested types ({@link
 * NestedTypeDto}). Validators and generators can work against this interface when a rule applies to
 * type declarations regardless of where they are declared — following the same direction as
 * member-container interfaces in generator libraries like Roaster.
 */
public interface TypeDefinition {

  /**
   * Kind of the type declaration.
   *
   * @return kind of this type
   */
  TypeKind getKind();

  /**
   * Simple name of the type declaration — the short form without package or enclosing type, as it
   * appears in the declaration itself.
   *
   * @return simple name of this type
   */
  String getSimpleName();

  /**
   * Enum constants — only meaningful when the kind is {@link TypeKind#ENUM}.
   *
   * @return enum constants of this type
   */
  /**
   * Enum constants of this type. Only enum types can declare constants, so non-enum implementations
   * use the empty default and never carry them.
   *
   * @return enum constants or an empty list for non-enum types
   */
  default List<EnumConstantDto> getEnumConstants() {
    return java.util.Collections.emptyList();
  }

  /**
   * Constructors of this type.
   *
   * @return constructors
   */
  List<ConstructorDto> getConstructors();

  /**
   * Fields of this type; for records the non-static fields act as record components.
   *
   * @return fields
   */
  List<ClassFieldDto> getClassFields();

  /**
   * Methods of this type.
   *
   * @return methods
   */
  List<MethodDto> getMethods();

  /**
   * Generic parameters declared by this type.
   *
   * @return generic parameters
   */
  List<GenericParameterDto> getGenericParameters();

  /**
   * Super type declared by this type. Defaults to {@code null}: nested types cannot declare a super
   * type in the current model, so the value is truthful until the model learns it.
   *
   * @return super type or {@code null}
   */
  default TypeName getSuperType() {
    return null;
  }

  /**
   * Interfaces implemented or extended by this type. Defaults to an empty set: nested types cannot
   * declare interfaces in the current model, so the value is truthful until the model learns it.
   *
   * @return interfaces of this type
   */
  default Set<InterfaceName> getInterfaces() {
    return Set.of();
  }
}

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

/**
 * Represents an import statement in generated code.
 *
 * <p>This is the base interface for all import types (regular and static imports). This is a pure
 * data holder - business logic for filtering imports belongs in ImportCollector.
 */
package org.javahelpers.codegen.model.imports;

import java.util.ArrayList;
import java.util.List;
import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.codegen.model.type.TypeNameArray;
import org.javahelpers.codegen.model.type.TypeNameGeneric;
import org.javahelpers.codegen.model.type.TypeNameWildcard;

public interface ImportStatement {

  /**
   * Returns regular imports for a type and its type arguments or wildcard bound.
   *
   * @param typeName the type to import (not null)
   * @return imports in traversal order; empty for an unbounded wildcard
   * @throws IllegalArgumentException if the type is null
   */
  static List<ImportStatement> forType(TypeName typeName) {
    if (typeName instanceof TypeNameWildcard wildcard) {
      return wildcard.getBound().map(ImportStatement::forType).orElseGet(List::of);
    } else if (typeName instanceof TypeNameGeneric generic) {
      List<ImportStatement> imports = new ArrayList<>(forType(generic.getRawType()));
      generic.getInnerTypeArguments().forEach(type -> imports.addAll(forType(type)));
      return imports;
    } else if (typeName instanceof TypeNameArray array) {
      return forType(array.getTypeOfArray());
    } else {
      return List.of(new RegularImport(typeName));
    }
  }

  /**
   * Returns the fully qualified name for this import.
   *
   * <p>For regular imports: {@code com.example.MyClass}
   *
   * <p>For static imports: {@code com.example.MyClass.staticMethod}
   *
   * @return the fully qualified name
   */
  String getFullyQualifiedName();

  /**
   * Returns the package name for this import.
   *
   * <p>Extracted from the fully qualified name by taking everything before the last dot.
   *
   * @return the package name, or empty string if no package
   */
  String getPackageName();

  /**
   * Checks if this is a static import.
   *
   * @return true if this is a static import, false for regular imports
   */
  boolean isStatic();

  /**
   * Whether this import names a wildcard scope rather than a single type or static member.
   *
   * @return true for a wildcard import
   */
  boolean isWildcard();
}

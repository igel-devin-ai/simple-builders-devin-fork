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

package org.javahelpers.codegen.util;

import java.util.ArrayList;
import java.util.List;

/**
 * The lexical position inside the generated compilation unit: the chain of type names from the root
 * type down to a nested type, outermost first. Positions decide scope-dependent rendering — a
 * method declared in the unit hides static-imported members in its own scope and lexically nested
 * scopes only, so the same reference can render unqualified in one scope and qualified in another.
 * See {@link ImportResolution} for an example.
 *
 * @param typeNames chain of type names, outermost type first
 */
public record TypePath(List<String> typeNames) {

  public TypePath {
    typeNames = List.copyOf(typeNames);
  }

  /**
   * The empty path for positions outside any known type scope — the conservative fallback of API
   * entry points without position information, where no declared member hides anything.
   *
   * @return the empty path
   */
  public static TypePath empty() {
    return new TypePath(List.of());
  }

  /**
   * Starts a path at the root type of the compilation unit.
   *
   * @param rootTypeName simple name of the compilation unit's root type
   * @return the base path every nested position extends
   */
  public static TypePath base(String rootTypeName) {
    return new TypePath(List.of(rootTypeName));
  }

  /**
   * Extends a path by a nested type or scope-forming member.
   *
   * @param path the path of the enclosing type
   * @param typeName simple name of the nested type or scope-forming member
   * @return the extended path
   */
  public static TypePath extend(TypePath path, String typeName) {
    List<String> extended = new ArrayList<>(path.typeNames);
    extended.add(typeName);
    return new TypePath(extended);
  }

  /**
   * Whether this position lexically encloses the given one — it is a prefix of it.
   *
   * @param position the position to test
   * @return true when this position is the same as or an outer scope of the given one
   */
  public boolean encloses(TypePath position) {
    return typeNames.size() <= position.typeNames.size()
        && position.typeNames.subList(0, typeNames.size()).equals(typeNames);
  }
}

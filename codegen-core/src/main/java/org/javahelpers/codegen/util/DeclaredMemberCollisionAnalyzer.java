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
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.javahelpers.codegen.model.core.ClassFieldDto;
import org.javahelpers.codegen.model.core.GenerationTargetDto;
import org.javahelpers.codegen.model.declaration.EnumDeclarationDto;
import org.javahelpers.codegen.model.declaration.RecordDeclarationDto;
import org.javahelpers.codegen.model.declaration.TypeDeclarationDto;
import org.javahelpers.codegen.model.type.EnumConstantDto;
import org.javahelpers.codegen.model.type.TypeName;

/**
 * Scans what the generated compilation unit declares itself: methods hiding static-imported members
 * of the same simple name in their lexical scope, and types shadowing same-named imported types
 * throughout the unit. Record components participate through their implicit accessor methods, and
 * enum constant class bodies form their own scopes.
 */
final class DeclaredMemberCollisionAnalyzer {

  /** A declared method with the lexical type path of its declaring scope, outermost type first. */
  record DeclaredMethod(String name, List<String> declarationPath) {

    /** Whether the declaration scope encloses the usage scope lexically. */
    boolean hidesIn(List<String> usageTypePath) {
      return declarationPath.size() <= usageTypePath.size()
          && usageTypePath.subList(0, declarationPath.size()).equals(declarationPath);
    }
  }

  /**
   * Everything the generated compilation unit declares itself, as the base of collision processing:
   * declared methods hide static-imported members in their lexical scope, declared types shadow
   * same-named imported types throughout the unit. Declared types carry their in-unit qualified
   * name (outer types qualified into the package-less type path), which never collides with a real
   * importable type and therefore always wins its simple name.
   */
  record DeclaredMembers(Set<DeclaredMethod> methods, Map<String, TypeName> typesBySimpleName) {

    /** Empty result for compilation units scanned without declarations. */
    static DeclaredMembers empty() {
      return new DeclaredMembers(Set.of(), java.util.Map.of());
    }
  }

  private final Set<DeclaredMethod> methods = new LinkedHashSet<>();
  private final Set<TypeName> types = new LinkedHashSet<>();

  private DeclaredMemberCollisionAnalyzer() {}

  /**
   * Scans the generation target for declared methods and types.
   *
   * @param target generation target to scan
   * @return everything the compilation unit declares itself
   */
  static DeclaredMembers scan(GenerationTargetDto target) {
    DeclaredMemberCollisionAnalyzer analyzer = new DeclaredMemberCollisionAnalyzer();
    String packageName = target.getPackageName() == null ? "" : target.getPackageName();
    analyzer.scanDeclaration(
        target.getDeclaration(), List.of(target.getDeclaration().getName()), packageName);
    Map<String, TypeName> typesBySimpleName = new LinkedHashMap<>();
    analyzer.types.forEach(type -> typesBySimpleName.put(type.getSimpleName(), type));
    return new DeclaredMembers(analyzer.methods, typesBySimpleName);
  }

  private void scanDeclaration(
      TypeDeclarationDto declaration, List<String> typePath, String packageName) {
    String typePathPrefix = String.join(".", typePath);
    String qualifiedName =
        packageName.isEmpty() ? typePathPrefix : packageName + "." + typePathPrefix;
    int prefixLength = qualifiedName.length() - declaration.getName().length() - 1;
    String packageOfType = prefixLength > 0 ? qualifiedName.substring(0, prefixLength) : "";
    types.add(new TypeName(packageOfType, declaration.getName()));
    if (declaration instanceof RecordDeclarationDto recordDeclaration) {
      recordDeclaration.getComponents().stream()
          .map(ClassFieldDto::getFieldName)
          .forEach(component -> methods.add(new DeclaredMethod(component, typePath)));
    }
    declaration
        .getMethods()
        .forEach(method -> methods.add(new DeclaredMethod(method.getMethodName(), typePath)));
    if (declaration instanceof EnumDeclarationDto enumeration) {
      enumeration.getConstants().forEach(constant -> scanEnumConstant(constant, typePath));
    }
    declaration
        .getNestedTypes()
        .forEach(
            nested -> scanDeclaration(nested, append(typePath, nested.getName()), packageName));
  }

  private void scanEnumConstant(EnumConstantDto constant, List<String> typePath) {
    List<String> constantBodyPath = append(typePath, constant.getName());
    constant
        .getMethods()
        .forEach(
            method -> methods.add(new DeclaredMethod(method.getMethodName(), constantBodyPath)));
  }

  private static List<String> append(List<String> path, String name) {
    List<String> result = new ArrayList<>(path);
    result.add(name);
    return List.copyOf(result);
  }
}

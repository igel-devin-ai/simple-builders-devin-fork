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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.javahelpers.codegen.model.annotation.AnnotationDto;
import org.javahelpers.codegen.model.core.ClassFieldDto;
import org.javahelpers.codegen.model.core.GenerationTargetDto;
import org.javahelpers.codegen.model.declaration.EnumDeclarationDto;
import org.javahelpers.codegen.model.declaration.RecordDeclarationDto;
import org.javahelpers.codegen.model.declaration.TypeDeclarationDto;
import org.javahelpers.codegen.model.expression.ValueExpression;
import org.javahelpers.codegen.model.imports.StaticImport;
import org.javahelpers.codegen.model.method.AnnotationElementDto;
import org.javahelpers.codegen.model.method.ConstructorDto;
import org.javahelpers.codegen.model.method.MethodCodeDto;
import org.javahelpers.codegen.model.method.MethodCodePlaceholder;
import org.javahelpers.codegen.model.method.MethodCodeStaticMethodReference;
import org.javahelpers.codegen.model.method.MethodDto;
import org.javahelpers.codegen.model.method.MethodParameterDto;
import org.javahelpers.codegen.model.type.EnumConstantDto;
import org.javahelpers.codegen.model.type.TypeName;

/** Finds structured static-method usages hidden by methods declared in the generated type scope. */
final class DeclaredMemberCollisionAnalyzer {

  private final List<DeclaredMethod> declaredMethods = new ArrayList<>();
  private final List<StaticMethodUsage> staticMethodUsages = new ArrayList<>();

  private DeclaredMemberCollisionAnalyzer() {}

  static Set<StaticImport> findHiddenStaticImports(GenerationTargetDto target) {
    DeclaredMemberCollisionAnalyzer analyzer = new DeclaredMemberCollisionAnalyzer();
    analyzer.scanDeclaration(target.getDeclaration(), List.of(target.getDeclaration().getName()));

    Set<StaticImport> result = new LinkedHashSet<>();
    for (StaticMethodUsage usage : analyzer.staticMethodUsages) {
      boolean hidden =
          analyzer.declaredMethods.stream()
              .filter(method -> method.name().equals(usage.memberName()))
              .anyMatch(method -> isPrefix(method.declarationPath(), usage.enclosingTypePath()));
      if (hidden) {
        result.add(new StaticImport(usage.owner(), usage.memberName()));
      }
    }
    return result;
  }

  private void scanDeclaration(TypeDeclarationDto declaration, List<String> typePath) {
    if (declaration instanceof RecordDeclarationDto record) {
      record.getComponents().stream()
          .map(ClassFieldDto::getFieldName)
          .forEach(component -> declaredMethods.add(new DeclaredMethod(component, typePath)));
    }
    declaration.getMethods().forEach(method -> scanMethod(method, typePath));
    JavaSignatures.constructors(declaration)
        .forEach(constructor -> scanConstructor(constructor, typePath));
    JavaSignatures.fields(declaration).forEach(field -> scanField(field, typePath));
    scanAnnotations(declaration.getAnnotations(), typePath);
    if (declaration instanceof EnumDeclarationDto enumeration) {
      enumeration.getConstants().forEach(constant -> scanEnumConstant(constant, typePath));
    }
    declaration
        .getNestedTypes()
        .forEach(nested -> scanDeclaration(nested, append(typePath, nested.getName())));
  }

  private void scanEnumConstant(EnumConstantDto constant, List<String> typePath) {
    constant.getArguments().forEach(expression -> scanExpression(expression, typePath));
    List<String> constantBodyPath = append(typePath, constant.getName());
    constant.getMethods().forEach(method -> scanMethod(method, constantBodyPath));
    constant.getFields().forEach(field -> scanField(field, constantBodyPath));
  }

  private void scanMethod(MethodDto method, List<String> typePath) {
    declaredMethods.add(new DeclaredMethod(method.getMethodName(), typePath));
    scanCode(method.getMethodCodeDto(), typePath);
    scanAnnotations(method.getAnnotations(), typePath);
    method.getParameters().stream()
        .map(MethodParameterDto::getAnnotations)
        .forEach(annotations -> scanAnnotations(annotations, typePath));
    if (method instanceof AnnotationElementDto element) {
      scanExpression(element.getDefaultValue(), typePath);
    }
  }

  private void scanConstructor(ConstructorDto constructor, List<String> typePath) {
    scanCode(constructor.getMethodCodeDto(), typePath);
    scanAnnotations(constructor.getAnnotations(), typePath);
    constructor.getParameters().stream()
        .map(MethodParameterDto::getAnnotations)
        .forEach(annotations -> scanAnnotations(annotations, typePath));
  }

  private void scanField(ClassFieldDto field, List<String> typePath) {
    scanExpression(field.getLiteralInitializer(), typePath);
  }

  private void scanCode(MethodCodeDto code, List<String> typePath) {
    for (MethodCodePlaceholder<?> argument : code.getCodeArguments()) {
      if (argument instanceof MethodCodeStaticMethodReference reference) {
        staticMethodUsages.add(
            new StaticMethodUsage(reference.getValue(), reference.getMethodName(), typePath));
      }
    }
  }

  private void scanExpression(ValueExpression expression, List<String> typePath) {
    if (expression == null) {
      return;
    }
    if (expression.getKind() == ValueExpression.Kind.STATIC_METHOD
        && expression.getReferencedType() != null) {
      staticMethodUsages.add(
          new StaticMethodUsage(expression.getReferencedType(), expression.getValue(), typePath));
    }
    if (expression.getAnnotation() != null) {
      scanAnnotation(expression.getAnnotation(), typePath);
    }
  }

  private void scanAnnotations(List<AnnotationDto> annotations, List<String> typePath) {
    annotations.forEach(annotation -> scanAnnotation(annotation, typePath));
  }

  private void scanAnnotation(AnnotationDto annotation, List<String> typePath) {
    annotation.getMembers().values().forEach(expression -> scanExpression(expression, typePath));
  }

  private static boolean isPrefix(List<String> prefix, List<String> path) {
    return prefix.size() <= path.size() && path.subList(0, prefix.size()).equals(prefix);
  }

  private static List<String> append(List<String> path, String name) {
    List<String> result = new ArrayList<>(path);
    result.add(name);
    return List.copyOf(result);
  }

  private record DeclaredMethod(String name, List<String> declarationPath) {}

  private record StaticMethodUsage(
      TypeName owner, String memberName, List<String> enclosingTypePath) {}
}

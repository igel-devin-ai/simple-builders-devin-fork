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

package org.javahelpers.codegen.validation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.lang.model.SourceVersion;
import org.apache.commons.lang3.StringUtils;
import org.javahelpers.codegen.CodeGenerationException;
import org.javahelpers.codegen.model.core.ClassFieldDto;
import org.javahelpers.codegen.model.core.GenerationTargetClassDto;
import org.javahelpers.codegen.model.imports.ImportStatement;
import org.javahelpers.codegen.model.imports.RegularImport;
import org.javahelpers.codegen.model.imports.StaticImport;
import org.javahelpers.codegen.model.method.ConstructorDto;
import org.javahelpers.codegen.model.method.MethodDto;
import org.javahelpers.codegen.model.method.MethodParameterDto;
import org.javahelpers.codegen.model.type.GenericParameterDto;
import org.javahelpers.codegen.model.type.NestedTypeDto;
import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.codegen.util.JavaSignatures;

/**
 * Validates generation-target DTOs before a backend-specific generator is invoked.
 *
 * <p>All violations are collected and reported together, pointing at the offending element. Covers
 * duplicate parameter names, duplicate method signatures, duplicate field names, nested type name
 * collisions, simple-name collisions of explicit imports and Java reserved words or illegal
 * identifiers for all name-bearing properties.
 */
public final class GenerationTargetValidator {

  private GenerationTargetValidator() {}

  /**
   * Validates a generation target.
   *
   * @param target target class definition
   * @throws CodeGenerationException if the target is invalid, listing all violations found
   */
  public static void validate(GenerationTargetClassDto target) throws CodeGenerationException {
    List<String> violations = new ArrayList<>();
    String targetName = target.getTypeName().getFullQualifiedName();

    Map<String, TypeName> targetTypeVariableUpperBounds =
        JavaSignatures.typeVariableUpperBounds(target.getGenerics());
    validateClassSignature(target, targetName, violations);
    validateFields(target.getClassFields(), targetName, violations);
    validateConstructors(
        target.getConstructors(), targetName, violations, targetTypeVariableUpperBounds);
    validateMethods(target.getMethods(), targetName, violations, targetTypeVariableUpperBounds);
    validateNestedTypes(target, targetName, violations, targetTypeVariableUpperBounds);
    validateImportCollisions(target, targetName, violations);

    if (!violations.isEmpty()) {
      throw new CodeGenerationException(
          "Invalid generation target %s:%n - %s"
              .formatted(targetName, String.join("\n - ", violations)));
    }
  }

  private static void validateClassSignature(
      GenerationTargetClassDto target, String targetName, List<String> violations) {
    validateName(target.getTypeName().getClassName(), "class name", targetName, violations);
    validateGenericNames(target.getGenerics(), targetName, violations);
  }

  private static void validateFields(
      List<ClassFieldDto> fields, String targetName, List<String> violations) {
    Set<String> seen = new HashSet<>();
    for (ClassFieldDto field : fields) {
      validateName(field.getFieldName(), "field name", targetName, violations);
      if (!seen.add(field.getFieldName())) {
        addViolation(
            violations,
            """
            Duplicate field name '%s' in %s\
            """,
            field.getFieldName(),
            targetName);
      }
    }
  }

  private static void validateConstructors(
      List<ConstructorDto> constructors,
      String targetName,
      List<String> violations,
      Map<String, TypeName> typeVariableUpperBounds) {
    Set<String> signatures = new HashSet<>();
    for (ConstructorDto constructor : constructors) {
      validateParameters(constructor.getParameters(), "constructor", targetName, violations);
      String signature =
          JavaSignatures.constructorSignature(constructor.getParameters(), typeVariableUpperBounds);
      if (!signatures.add(signature)) {
        addViolation(
            violations,
            """
            Duplicate constructor signature '%s' in %s\
            """,
            signature,
            targetName);
      }
    }
  }

  private static void validateMethods(
      List<MethodDto> methods,
      String targetName,
      List<String> violations,
      Map<String, TypeName> typeVariableUpperBounds) {
    Set<String> signatures = new HashSet<>();
    for (MethodDto method : methods) {
      validateParameters(
          method.getParameters(),
          "method '" + method.getMethodName() + "'",
          targetName,
          violations);
      validateName(method.getMethodName(), "method name", targetName, violations);
      validateGenericNames(method.getGenericParameters(), targetName, violations);
      String signature = JavaSignatures.methodSignature(method, typeVariableUpperBounds);
      if (!signatures.add(signature)) {
        addViolation(
            violations,
            """
            Duplicate method signature '%s' in %s\
            """,
            signature,
            targetName);
      }
    }
  }

  private static void validateNestedTypes(
      GenerationTargetClassDto target,
      String targetName,
      List<String> violations,
      Map<String, TypeName> typeVariableUpperBounds) {
    Set<String> names = new HashSet<>();
    for (NestedTypeDto nestedType : target.getNestedTypes()) {
      String nestedName = nestedType.getTypeName();
      validateName(nestedName, "nested type name", targetName, violations);
      validateGenericNames(nestedType.getGenericParameters(), targetName, violations);
      if (!names.add(nestedName)) {
        addViolation(
            violations,
            """
            Duplicate nested type name '%s' in %s\
            """,
            nestedName,
            targetName);
      }
      if (nestedName.equals(target.getTypeName().getClassName())) {
        addViolation(
            violations,
            """
            Nested type '%s' collides with the target class name in %s\
            """,
            nestedName,
            targetName);
      }
      Map<String, TypeName> nestedTypeVariableUpperBounds = new HashMap<>(typeVariableUpperBounds);
      JavaSignatures.addTypeVariableUpperBounds(
          nestedType.getGenericParameters(), nestedTypeVariableUpperBounds);
      String nestedQualifiedName = targetName + "." + nestedName;
      if (nestedType.getKind() == NestedTypeDto.NestedTypeKind.INTERFACE) {
        if (!nestedType.getConstructors().isEmpty()) {
          addViolation(
              violations,
              """
              Nested interface '%s' in %s declares constructors, but interfaces cannot have constructors\
              """,
              nestedName,
              targetName);
        }
        if (!nestedType.getClassFields().isEmpty()) {
          addViolation(
              violations,
              """
              Nested interface '%s' in %s declares fields, but fields on interfaces are implicit constants and cannot be generated as declared\
              """,
              nestedName,
              targetName);
        }
      }
      validateFields(nestedType.getClassFields(), nestedQualifiedName, violations);
      validateConstructors(
          nestedType.getConstructors(),
          nestedQualifiedName,
          violations,
          nestedTypeVariableUpperBounds);
      validateMethods(
          nestedType.getMethods(), nestedQualifiedName, violations, nestedTypeVariableUpperBounds);
    }
  }

  private static void validateGenericNames(
      List<GenericParameterDto> generics, String targetName, List<String> violations) {
    for (GenericParameterDto generic : generics) {
      validateName(generic.getName(), "type variable", targetName, violations);
    }
  }

  private static void validateImportCollisions(
      GenerationTargetClassDto target, String targetName, List<String> violations) {
    Map<String, String> simpleNameToFqn = new HashMap<>();
    Set<String> reported = new HashSet<>();
    for (ImportStatement importStatement : target.getImports()) {
      if (importStatement instanceof RegularImport regularImport) {
        registerSimpleName(
            regularImport.getType(), simpleNameToFqn, reported, violations, targetName);
      }
    }
    validateStaticImportCollisions(target, targetName, violations);
  }

  private static void validateStaticImportCollisions(
      GenerationTargetClassDto target, String targetName, List<String> violations) {
    Map<String, String> memberNameToOwner = new HashMap<>();
    Set<String> reported = new HashSet<>();
    for (ImportStatement importStatement : target.getImports()) {
      if (importStatement instanceof StaticImport staticImport) {
        registerStaticImport(staticImport, memberNameToOwner, reported, violations, targetName);
      }
    }
  }

  private static void registerStaticImport(
      StaticImport staticImport,
      Map<String, String> memberNameToOwner,
      Set<String> reported,
      List<String> violations,
      String targetName) {
    String memberName = staticImport.getMemberName();
    String owner = staticImport.getType().getRawQualifiedName();
    if (StringUtils.isBlank(memberName) || StringUtils.isBlank(owner)) {
      return;
    }
    String previous = memberNameToOwner.putIfAbsent(memberName, owner);
    if (previous != null && !previous.equals(owner) && reported.add(memberName)) {
      addViolation(
          violations,
          """
          Static import collision in %s: member '%s' is imported from both '%s' and '%s'\
          """,
          targetName,
          memberName,
          previous,
          owner);
    }
  }

  private static void registerSimpleName(
      TypeName type,
      Map<String, String> simpleNameToFqn,
      Set<String> reported,
      List<String> violations,
      String targetName) {
    String packageName = type.getPackageName();
    String simpleName = type.getSimpleName();
    if (StringUtils.isBlank(packageName) || StringUtils.isBlank(simpleName)) {
      return;
    }
    String fqn = type.getRawQualifiedName();
    String previous = simpleNameToFqn.putIfAbsent(simpleName, fqn);
    if (previous != null && !previous.equals(fqn) && reported.add(simpleName)) {
      addViolation(
          violations,
          """
          Simple name collision in %s: '%s' is referenced from both '%s' and '%s'\
          """,
          targetName,
          simpleName,
          previous,
          fqn);
    }
  }

  private static void validateParameters(
      Iterable<MethodParameterDto> parameters,
      String owner,
      String targetName,
      List<String> violations) {
    Set<String> seen = new HashSet<>();
    boolean blankReported = false;
    for (MethodParameterDto parameter : parameters) {
      if (StringUtils.isBlank(parameter.getParameterName())) {
        if (!blankReported) {
          addViolation(
              violations,
              """
              Unnamed parameter in %s of %s\
              """,
              owner,
              targetName);
          blankReported = true;
        }
        continue;
      }
      validateName(parameter.getParameterName(), "parameter name", targetName, violations);
      if (!seen.add(parameter.getParameterName())) {
        addViolation(
            violations,
            """
            Duplicate parameter name '%s' in %s of %s\
            """,
            parameter.getParameterName(),
            owner,
            targetName);
      }
    }
  }

  private static void validateName(
      String name, String kind, String targetName, List<String> violations) {
    if (StringUtils.isBlank(name)) {
      return;
    }
    if (SourceVersion.isKeyword(name)) {
      addViolation(
          violations,
          """
          %s '%s' is a Java reserved word in %s\
          """,
          kind,
          name,
          targetName);
      return;
    }
    if (!SourceVersion.isName(name)) {
      addViolation(
          violations,
          """
          %s '%s' is not a legal Java identifier in %s\
          """,
          kind,
          name,
          targetName);
    }
  }

  private static void addViolation(
      List<String> violations, String messageTemplate, Object... arguments) {
    violations.add(messageTemplate.strip().formatted(arguments));
  }
}

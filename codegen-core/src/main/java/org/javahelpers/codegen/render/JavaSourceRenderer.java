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

package org.javahelpers.codegen.render;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.apache.commons.collections4.CollectionUtils;
import org.javahelpers.codegen.model.annotation.AnnotationDto;
import org.javahelpers.codegen.model.annotation.InterfaceName;
import org.javahelpers.codegen.model.expression.ValueExpression;
import org.javahelpers.codegen.model.imports.ImportStatement;
import org.javahelpers.codegen.model.imports.StaticImport;
import org.javahelpers.codegen.model.method.CodeTemplateDto;
import org.javahelpers.codegen.model.method.MethodCodePlaceholder;
import org.javahelpers.codegen.model.method.MethodCodeStaticMethodReference;
import org.javahelpers.codegen.model.method.MethodCodeStringPlaceholder;
import org.javahelpers.codegen.model.method.MethodCodeTypePlaceholder;
import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.codegen.model.type.TypeNameArray;
import org.javahelpers.codegen.model.type.TypeNameGeneric;
import org.javahelpers.codegen.model.type.TypeNameNested;
import org.javahelpers.codegen.model.type.TypeNamePrimitive;
import org.javahelpers.codegen.model.type.TypeNameWildcard;
import org.javahelpers.codegen.util.ImportCollector.CollidingSimpleNames;
import org.javahelpers.codegen.util.JavaLiterals;

/**
 * Backend-independent renderer from codegen model types to Java source text.
 *
 * <p>Extracted from the Roaster backend ({@code RoasterMapper}) where it lived historically: none
 * of this logic depends on a specific code generation backend, because Java syntax and the
 * collision/qualification semantics are properties of the language, not of the backend. Every
 * backend consumes this renderer and only implements its own source-text handoff.
 */
public final class JavaSourceRenderer {

  private JavaSourceRenderer() {}

  /**
   * Maps a type model to Java source code, qualifying types whose simple name is ambiguous within
   * the generated class.
   *
   * @param typeName type to map
   * @param collidingSimpleNames simple names used by more than one distinct type in the generated
   *     class; affected types are emitted fully qualified (e.g. {@code java.sql.Date} next to
   *     {@code java.util.Date})
   * @return Java source representation of the type
   */
  public static String mapType(TypeName typeName, CollidingSimpleNames collidingSimpleNames) {
    String mappedType;
    if (typeName instanceof TypeNameWildcard wildcard) {
      mappedType =
          switch (wildcard.getBoundKind()) {
            case UNBOUNDED -> "?";
            case EXTENDS ->
                "? extends " + mapType(wildcard.getBound().orElseThrow(), collidingSimpleNames);
            case SUPER ->
                "? super " + mapType(wildcard.getBound().orElseThrow(), collidingSimpleNames);
          };
    } else if (typeName instanceof TypeNamePrimitive primitive) {
      mappedType = primitive.getFullQualifiedName();
    } else if (typeName instanceof TypeNameArray arrayType) {
      mappedType = mapType(arrayType.getTypeOfArray(), collidingSimpleNames) + "[]";
    } else if (typeName instanceof TypeNameGeneric genericType) {
      mappedType = mapGenericType(genericType, collidingSimpleNames);
    } else if (typeName instanceof TypeNameNested nested) {
      // Owner qualification is kept without the package name so that owner generics
      // remain intact. Only a collision of the innermost simple name requires the full qualified
      // name.
      if (collidingSimpleNames.useFullQualifiedName(nested)) {
        mappedType = nested.getFullQualifiedName();
      } else if (hasParameterizedOwner(nested)) {
        // generic owner arguments cannot come from imports, so owner qualification is kept
        // even when the nested declaration wins its simple-name collision
        mappedType =
            qualifiedOwner(nested.getEnclosingType(), collidingSimpleNames)
                + "."
                + nested.getSimpleName();
      } else {
        mappedType = nested.getSimpleName();
      }
    } else {
      mappedType =
          collidingSimpleNames.contains(typeName.getSimpleName())
              ? typeName.getFullQualifiedName()
              : typeName.getSimpleName();
    }

    return prependTypeUseAnnotations(mappedType, typeName.getAnnotations(), collidingSimpleNames);
  }

  /**
   * Maps a type to a boxed Java source representation, qualifying ambiguous simple names.
   *
   * @param typeName type to map
   * @param collidingSimpleNames simple names used by more than one distinct type in the generated
   *     class
   * @return boxed Java source representation of the type
   */
  public static String mapBoxedType(TypeName typeName, CollidingSimpleNames collidingSimpleNames) {
    if (typeName instanceof TypeNamePrimitive primitive) {
      String boxedType =
          switch (primitive.getType()) {
            case BOOLEAN -> Boolean.class.getSimpleName();
            case BYTE -> Byte.class.getSimpleName();
            case CHAR -> Character.class.getSimpleName();
            case DOUBLE -> Double.class.getSimpleName();
            case FLOAT -> Float.class.getSimpleName();
            case INT -> Integer.class.getSimpleName();
            case LONG -> Long.class.getSimpleName();
            case SHORT -> Short.class.getSimpleName();
            case VOID -> Void.class.getSimpleName();
          };
      return prependTypeUseAnnotations(boxedType, typeName.getAnnotations(), collidingSimpleNames);
    }
    return mapType(typeName, collidingSimpleNames);
  }

  private static String mapGenericType(
      TypeNameGeneric genericType, CollidingSimpleNames collidingSimpleNames) {
    // Nested generic types keep owner qualification so generic owner arguments remain visible;
    // only a collision of the innermost simple name requires the full qualified name.
    String baseName;
    if (genericType.isNestedType()) {
      baseName = mapType(genericType.getRawType(), collidingSimpleNames);
    } else if (collidingSimpleNames.contains(genericType.getSimpleName())) {
      baseName = genericType.getRawType().getFullQualifiedName();
    } else {
      baseName = genericType.getSimpleName();
    }
    if (genericType.getInnerTypeArguments().isEmpty()) {
      return baseName;
    }
    String innerTypes =
        genericType.getInnerTypeArguments().stream()
            .map(inner -> mapBoxedType(inner, collidingSimpleNames))
            .reduce((a, b) -> a + ", " + b)
            .orElse("");
    return baseName + "<" + innerTypes + ">";
  }

  private static String qualifiedOwner(TypeName type, CollidingSimpleNames collidingSimpleNames) {
    if (type instanceof TypeNameArray array) {
      String dimension =
          prependTypeUseAnnotations("[]", array.getAnnotations(), collidingSimpleNames);
      return qualifiedOwner(array.getTypeOfArray(), collidingSimpleNames)
          + (array.getAnnotations().isEmpty() ? "" : " ")
          + dimension;
    } else if (type instanceof TypeNameNested) {
      return mapType(type, collidingSimpleNames);
    } else if (type instanceof TypeNameGeneric generic) {
      String arguments =
          generic.getInnerTypeArguments().stream()
              .map(argument -> qualifiedArgument(argument, collidingSimpleNames))
              .collect(Collectors.joining(", "));
      return qualifiedOwner(generic.getRawType(), collidingSimpleNames)
          + (arguments.isEmpty() ? "" : "<" + arguments + ">");
    } else if (type.getAnnotations().isEmpty() || type.getPackageName().isEmpty()) {
      return prependTypeUseAnnotations(
          type.getFullQualifiedName(), type.getAnnotations(), collidingSimpleNames);
    } else {
      return type.getPackageName()
          + "."
          + prependTypeUseAnnotations(
              type.getSimpleName(), type.getAnnotations(), collidingSimpleNames);
    }
  }

  private static String qualifiedArgument(
      TypeName type, CollidingSimpleNames collidingSimpleNames) {
    if (type instanceof TypeNameWildcard wildcard) {
      return switch (wildcard.getBoundKind()) {
        case UNBOUNDED -> "?";
        case EXTENDS ->
            "? extends "
                + qualifiedArgument(wildcard.getBound().orElseThrow(), collidingSimpleNames);
        case SUPER ->
            "? super " + qualifiedArgument(wildcard.getBound().orElseThrow(), collidingSimpleNames);
      };
    }
    return qualifiedOwner(type, collidingSimpleNames);
  }

  /**
   * Maps an annotation to source code, qualifying ambiguous simple names.
   *
   * @param annotationDto annotation DTO
   * @param collidingSimpleNames simple names used by more than one distinct type in the generated
   *     class
   * @return Java source representation of the annotation
   */
  public static String mapAnnotation(
      AnnotationDto annotationDto, CollidingSimpleNames collidingSimpleNames) {
    try {
      String annotationType = mapType(annotationDto.getAnnotationType(), collidingSimpleNames);
      int memberCount = annotationDto.getMembers().size();
      if (memberCount == 0) {
        return "@%s".formatted(annotationType);
      } else if (memberCount == 1 && annotationDto.getMembers().containsKey("value")) {
        String value =
            mapValueExpression(annotationDto.getMembers().get("value"), collidingSimpleNames);
        return "@%s(%s)".formatted(annotationType, value);
      }
      String members =
          annotationDto.getMembers().entrySet().stream()
              .map(member -> mapAnnotationMember(member, collidingSimpleNames))
              .collect(Collectors.joining(", "));
      return "@%s(%s)".formatted(annotationType, members);
    } catch (Exception e) {
      throw new RendererException(
          e,
          "Failed to map annotation %s: %s",
          annotationDto.getAnnotationType().getSimpleName(),
          e.getMessage());
    }
  }

  /**
   * Maps one annotation member value, qualifying a typed member reference when its simple name
   * collides.
   *
   * <h4>Examples:</h4>
   *
   * <ul>
   *   <li>A plain string member {@code text = "\"abc\""} is rendered unchanged, it references no
   *       type.
   *   <li>A class member {@code type = String.class} is rendered unchanged as long as no other type
   *       named {@code String} is used in the generated class.
   *   <li>If {@code java.util.String} were also imported (hypothetically), the member would be
   *       rendered fully qualified as {@code java.lang.String.class} to stay unambiguous.
   *   <li>An enum member {@code mode = RetentionPolicy.RUNTIME} follows the same rule: the enum
   *       type prefix is qualified on collision, the constant name stays as is.
   * </ul>
   *
   * @param member member entry
   * @param collidingSimpleNames colliding simple type names
   * @return Java source representation of the member value
   */
  public static String mapAnnotationMemberValue(
      Map.Entry<String, ValueExpression> member, CollidingSimpleNames collidingSimpleNames) {
    return mapValueExpression(member.getValue(), collidingSimpleNames);
  }

  /**
   * Maps a value expression to its source representation, qualifying the referenced type on
   * simple-name collisions — used for annotation members, field initializers and enum constant
   * constructor arguments alike.
   *
   * @param expression value expression
   * @param collidingSimpleNames colliding simple type names
   * @return Java source representation of the value
   */
  public static String mapValueExpression(
      ValueExpression expression, CollidingSimpleNames collidingSimpleNames) {
    return mapValueExpression(expression, collidingSimpleNames, List.of());
  }

  /**
   * Maps a value expression to its Java source representation, resolving code templates through the
   * given imports of the compilation unit.
   *
   * @param expression value expression
   * @param collidingSimpleNames simple names colliding in the generated compilation unit
   * @param unitImports imports of the compilation unit for static method resolution
   * @return Java source representation of the value
   */
  public static String mapValueExpression(
      ValueExpression expression,
      CollidingSimpleNames collidingSimpleNames,
      Collection<? extends ImportStatement> unitImports) {
    if (expression.getKind() == ValueExpression.Kind.TEMPLATE) {
      return resolveCodeTemplate(expression.getTemplate(), collidingSimpleNames, unitImports);
    }
    if (expression.getKind() == ValueExpression.Kind.ANNOTATION) {
      // nested annotations render recursively, including their typed members
      return mapAnnotation(expression.getAnnotation(), collidingSimpleNames);
    }
    if (expression.getKind() == ValueExpression.Kind.ARRAY) {
      // arrays render every element through the same value mapping; braces are kept for
      // empty and single-element arrays since the element type is unknown here
      return expression.getElements().stream()
          .map(element -> mapValueExpression(element, collidingSimpleNames, unitImports))
          .collect(Collectors.joining(", ", "{", "}"));
    }
    String value =
        expression.getKind() == ValueExpression.Kind.STRING
            ? JavaLiterals.quote(expression.getValue())
            : expression.getValue();
    TypeName memberType = expression.getReferencedType();
    if (memberType != null
        && (expression.getKind() == ValueExpression.Kind.CLASS
            || expression.getKind() == ValueExpression.Kind.ENUM_CONSTANT)) {
      String member =
          expression.getKind() == ValueExpression.Kind.CLASS
              ? "class"
              : value.substring(value.lastIndexOf('.') + 1);
      value = mapType(memberType, collidingSimpleNames) + "." + member;
    }
    return value;
  }

  /**
   * Maps one annotation member to its {@code key = value} source representation.
   *
   * @param member member entry
   * @param collidingSimpleNames colliding simple type names
   * @return Java source representation of the member assignment
   */
  public static String mapAnnotationMember(
      Map.Entry<String, ValueExpression> member, CollidingSimpleNames collidingSimpleNames) {
    String value = mapAnnotationMemberValue(member, collidingSimpleNames);
    return member.getKey() + " = " + value;
  }

  /**
   * Maps an interface name to Java source code, qualifying ambiguous simple names.
   *
   * @param interfaceName interface model
   * @param collidingSimpleNames simple names used by more than one distinct type in the generated
   *     class
   * @return source representation of the interface type
   */
  public static String mapInterfaceToTypeName(
      InterfaceName interfaceName, CollidingSimpleNames collidingSimpleNames) {
    try {
      String qualifiedName =
          collidingSimpleNames.contains(interfaceName.getSimpleName())
              ? interfaceName.getPackageName() + "." + interfaceName.getSimpleName()
              : interfaceName.getSimpleName();
      if (interfaceName.hasTypeParameters()) {
        String typeParameters =
            interfaceName.getTypeParameters().stream()
                .map(t -> mapType(t, collidingSimpleNames))
                .reduce((a, b) -> a + ", " + b)
                .orElse("");
        qualifiedName = qualifiedName + "<" + typeParameters + ">";
      }
      return prependTypeUseAnnotations(
          qualifiedName, interfaceName.getAnnotations(), collidingSimpleNames);
    } catch (Exception e) {
      throw new RendererException(
          e, "Failed to map interface %s: %s", interfaceName.toString(), e.getMessage());
    }
  }

  /**
   * Resolves a code template without compilation-unit imports.
   *
   * @param codeDto code template DTO
   * @param collidingSimpleNames simple names used by more than one distinct type
   * @return resolved Java source code
   */
  public static String resolveCodeTemplate(
      CodeTemplateDto codeDto, CollidingSimpleNames collidingSimpleNames) {
    return resolveCodeTemplate(codeDto, collidingSimpleNames, List.of());
  }

  /**
   * Resolves the JavaPoet-style named template used in CodeTemplateDto to plain Java source code,
   * qualifying ambiguous simple names.
   *
   * @param codeDto code template DTO
   * @param collidingSimpleNames simple names used by more than one distinct type in the generated
   *     class
   * @param unitImports imports of the compilation unit
   * @return resolved Java source code
   */
  public static String resolveCodeTemplate(
      CodeTemplateDto codeDto,
      CollidingSimpleNames collidingSimpleNames,
      Collection<? extends ImportStatement> unitImports) {
    Map<String, Set<String>> staticImports =
        unitImports.stream()
            .filter(StaticImport.class::isInstance)
            .map(StaticImport.class::cast)
            .collect(
                Collectors.groupingBy(
                    value -> value.getType().getRawQualifiedName(),
                    Collectors.mapping(StaticImport::getMemberName, Collectors.toSet())));
    String code = codeDto.getCodeFormat();
    for (MethodCodePlaceholder<?> placeHolderValue : codeDto.getCodeArguments()) {
      String label = placeHolderValue.getLabel();
      if (placeHolderValue instanceof MethodCodeStringPlaceholder stringPlaceholder) {
        code = code.replace("$" + label + ":N", stringPlaceholder.getValue());
        code = code.replace("$" + label + ":L", stringPlaceholder.getValue());
        code = code.replace("$" + label + ":S", quote(stringPlaceholder.getValue()));
      } else if (placeHolderValue instanceof MethodCodeStaticMethodReference methodReference) {
        TypeName owner = methodReference.getValue();
        String methodName = methodReference.getMethodName();
        Set<String> importedMethods =
            staticImports.getOrDefault(owner.getRawQualifiedName(), Set.of());
        String reference =
            importedMethods.contains(methodName) || importedMethods.contains("*")
                ? methodName
                : mapType(owner, collidingSimpleNames) + "." + methodName;
        code = code.replace("$" + label + ":T", reference);
      } else if (placeHolderValue instanceof MethodCodeTypePlaceholder typePlaceholder) {
        code =
            code.replace(
                "$" + label + ":T", mapType(typePlaceholder.getValue(), collidingSimpleNames));
        code =
            code.replace(
                "$" + label + ":B", mapBoxedType(typePlaceholder.getValue(), collidingSimpleNames));
      } else {
        throw new RendererException(
            "Unsupported placeholder type: %s", placeHolderValue.getClass().getName());
      }
    }
    return code;
  }

  /**
   * Converts plain text to a Java string literal.
   *
   * @param value text value
   * @return quoted and escaped Java string literal
   */
  public static String quote(String value) {
    String escaped =
        value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");
    return "\"" + escaped + "\"";
  }

  /**
   * Extracts package name from fully qualified name.
   *
   * @param fqn fully qualified name
   * @return package name or empty string if no package
   */
  public static String packageNameOf(String fqn) {
    int idx = fqn.lastIndexOf('.');
    return idx < 0 ? "" : fqn.substring(0, idx);
  }

  /**
   * Whether the type structure contains a nested type whose owner is parameterized (carries
   * non-empty type arguments), anywhere in the structure — in enclosing-type chains, type
   * arguments, array element types or wildcard bounds. Generic owner arguments cannot come from
   * imports, so such types require owner qualification in rendering and string-form handoff in
   * backends that cannot parse parameterized owner syntax.
   *
   * @param type type to inspect, may be null (e.g. the return type of a void method)
   * @return true if a parameterized owner appears in the type structure
   */
  public static boolean hasParameterizedOwner(TypeName type) {
    if (type == null) {
      return false;
    } else if (type instanceof TypeNameNested nested) {
      return isParameterizedType(nested.getEnclosingType())
          || hasParameterizedOwner(nested.getEnclosingType());
    } else if (type instanceof TypeNameGeneric generic) {
      return hasParameterizedOwner(generic.getRawType())
          || generic.getInnerTypeArguments().stream()
              .anyMatch(JavaSourceRenderer::hasParameterizedOwner);
    } else if (type instanceof TypeNameArray arrayType) {
      return hasParameterizedOwner(arrayType.getTypeOfArray());
    } else if (type instanceof TypeNameWildcard wildcard) {
      return wildcard.getBound().map(JavaSourceRenderer::hasParameterizedOwner).orElse(false);
    }
    return false;
  }

  /**
   * Whether the type itself is parameterized — a generic with non-empty type arguments, or a nested
   * type whose enclosing chain is parameterized.
   */
  private static boolean isParameterizedType(TypeName type) {
    if (type instanceof TypeNameGeneric generic) {
      return !generic.getInnerTypeArguments().isEmpty()
          || isParameterizedType(generic.getRawType());
    } else if (type instanceof TypeNameNested nested) {
      return isParameterizedType(nested.getEnclosingType());
    }
    return false;
  }

  /**
   * Whether rendering the type requires full qualification anywhere in its structure: the type
   * itself or any nested part loses its simple name to a collision, or an enclosing type of a
   * nested type is affected. Backends use this to decide whether a reference must bypass
   * normalizing APIs.
   *
   * @param type type to inspect, may be null (e.g. the return type of a void method)
   * @param collidingSimpleNames simple names used by more than one distinct type in the generated
   *     class
   * @return true if any part of the type must render fully qualified
   */
  public static boolean requiresQualifiedType(
      TypeName type, CollidingSimpleNames collidingSimpleNames) {
    if (type == null) {
      return false;
    } else if (type instanceof TypeNameArray array) {
      return requiresQualifiedType(array.getTypeOfArray(), collidingSimpleNames);
    } else if (type instanceof TypeNameGeneric generic) {
      return requiresQualifiedType(generic.getRawType(), collidingSimpleNames)
          || generic.getInnerTypeArguments().stream()
              .anyMatch(argument -> requiresQualifiedType(argument, collidingSimpleNames));
    } else if (type instanceof TypeNameWildcard wildcard) {
      return wildcard
          .getBound()
          .map(bound -> requiresQualifiedType(bound, collidingSimpleNames))
          .orElse(false);
    }
    return collidingSimpleNames.useFullQualifiedName(type)
        || (type instanceof TypeNameNested nested
            && requiresQualifiedType(nested.getEnclosingType(), collidingSimpleNames));
  }

  private static String prependTypeUseAnnotations(
      String baseType, List<AnnotationDto> annotations, CollidingSimpleNames collidingSimpleNames) {
    if (CollectionUtils.isEmpty(annotations)) {
      return baseType;
    }
    String prefix =
        annotations.stream()
            .map(a -> mapAnnotation(a, collidingSimpleNames))
            .reduce((a, b) -> a + " " + b)
            .orElse("");
    return prefix + " " + baseType;
  }
}

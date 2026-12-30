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

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.apache.commons.collections4.CollectionUtils;
import org.javahelpers.codegen.model.annotation.AnnotationDto;
import org.javahelpers.codegen.model.annotation.InterfaceName;
import org.javahelpers.codegen.model.expression.ValueExpression;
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
import org.javahelpers.codegen.util.ImportResolution;
import org.javahelpers.codegen.util.JavaLiterals;
import org.javahelpers.codegen.util.TypePath;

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
   * @param resolution import bindings and qualification decisions for this compilation unit
   * @return Java source representation of the type
   */
  public static String mapType(TypeName typeName, ImportResolution resolution) {
    String mappedType;
    if (typeName instanceof TypeNameWildcard wildcard) {
      mappedType =
          switch (wildcard.getBoundKind()) {
            case UNBOUNDED -> "?";
            case EXTENDS -> "? extends " + mapType(wildcard.getBound().orElseThrow(), resolution);
            case SUPER -> "? super " + mapType(wildcard.getBound().orElseThrow(), resolution);
          };
    } else if (typeName instanceof TypeNamePrimitive primitive) {
      mappedType = primitive.getFullQualifiedName();
    } else if (typeName instanceof TypeNameArray arrayType) {
      mappedType = mapType(arrayType.getTypeOfArray(), resolution) + "[]";
    } else if (typeName instanceof TypeNameGeneric genericType) {
      mappedType = mapGenericType(genericType, resolution);
    } else if (typeName instanceof TypeNameNested nested) {
      // Owner qualification is kept without the package name so that owner generics
      // remain intact. Only a collision of the innermost simple name requires the full qualified
      // name.
      if (resolution.isFullyQualified(nested)) {
        mappedType = nested.getFullQualifiedName();
      } else if (hasParameterizedOwner(nested)) {
        // generic owner arguments cannot come from imports, so owner qualification is kept
        // even when the nested declaration wins its simple-name collision
        mappedType =
            qualifiedOwner(nested.getEnclosingType(), resolution) + "." + nested.getSimpleName();
      } else {
        mappedType = nested.getSimpleName();
      }
    } else {
      mappedType =
          resolution.isFullyQualified(typeName)
              ? typeName.getFullQualifiedName()
              : typeName.getSimpleName();
    }

    return prependTypeUseAnnotations(mappedType, typeName.getAnnotations(), resolution);
  }

  /**
   * Maps a type to a boxed Java source representation, qualifying ambiguous simple names.
   *
   * @param typeName type to map
   * @param resolution import bindings and qualification decisions for this compilation unit
   * @return boxed Java source representation of the type
   */
  public static String mapBoxedType(TypeName typeName, ImportResolution resolution) {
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
      return prependTypeUseAnnotations(boxedType, typeName.getAnnotations(), resolution);
    }
    return mapType(typeName, resolution);
  }

  private static String mapGenericType(TypeNameGeneric genericType, ImportResolution resolution) {
    // Nested generic types keep owner qualification so generic owner arguments remain visible;
    // only a collision of the innermost simple name requires the full qualified name.
    String baseName;
    if (genericType.isNestedType()) {
      baseName = mapType(genericType.getRawType(), resolution);
    } else if (resolution.isFullyQualified(genericType.getRawType())) {
      baseName = genericType.getRawType().getFullQualifiedName();
    } else {
      baseName = genericType.getSimpleName();
    }
    if (genericType.getInnerTypeArguments().isEmpty()) {
      return baseName;
    }
    String innerTypes =
        genericType.getInnerTypeArguments().stream()
            .map(inner -> mapBoxedType(inner, resolution))
            .reduce((a, b) -> a + ", " + b)
            .orElse("");
    return baseName + "<" + innerTypes + ">";
  }

  private static String qualifiedOwner(TypeName type, ImportResolution resolution) {
    if (type instanceof TypeNameArray array) {
      String dimension = prependTypeUseAnnotations("[]", array.getAnnotations(), resolution);
      return qualifiedOwner(array.getTypeOfArray(), resolution)
          + (array.getAnnotations().isEmpty() ? "" : " ")
          + dimension;
    } else if (type instanceof TypeNameNested) {
      return mapType(type, resolution);
    } else if (type instanceof TypeNameGeneric generic) {
      String arguments =
          generic.getInnerTypeArguments().stream()
              .map(argument -> qualifiedArgument(argument, resolution))
              .collect(Collectors.joining(", "));
      return qualifiedOwner(generic.getRawType(), resolution)
          + (arguments.isEmpty() ? "" : "<" + arguments + ">");
    } else if (type.getAnnotations().isEmpty() || type.getPackageName().isEmpty()) {
      return prependTypeUseAnnotations(
          type.getFullQualifiedName(), type.getAnnotations(), resolution);
    } else {
      return type.getPackageName()
          + "."
          + prependTypeUseAnnotations(type.getSimpleName(), type.getAnnotations(), resolution);
    }
  }

  private static String qualifiedArgument(TypeName type, ImportResolution resolution) {
    if (type instanceof TypeNameWildcard wildcard) {
      return switch (wildcard.getBoundKind()) {
        case UNBOUNDED -> "?";
        case EXTENDS ->
            "? extends " + qualifiedArgument(wildcard.getBound().orElseThrow(), resolution);
        case SUPER -> "? super " + qualifiedArgument(wildcard.getBound().orElseThrow(), resolution);
      };
    }
    return qualifiedOwner(type, resolution);
  }

  /**
   * Maps an annotation to source code, qualifying ambiguous simple names.
   *
   * @param annotationDto annotation DTO
   * @param resolution import bindings and qualification decisions for this compilation unit
   * @return Java source representation of the annotation
   */
  public static String mapAnnotation(AnnotationDto annotationDto, ImportResolution resolution) {
    try {
      String annotationType = mapType(annotationDto.getAnnotationType(), resolution);
      int memberCount = annotationDto.getMembers().size();
      if (memberCount == 0) {
        return "@%s".formatted(annotationType);
      } else if (memberCount == 1 && annotationDto.getMembers().containsKey("value")) {
        String value = mapValueExpression(annotationDto.getMembers().get("value"), resolution);
        return "@%s(%s)".formatted(annotationType, value);
      }
      String members =
          annotationDto.getMembers().entrySet().stream()
              .map(member -> mapAnnotationMember(member, resolution))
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
   * @param resolution import bindings and qualification decisions for this compilation unit
   * @return Java source representation of the member value
   */
  public static String mapAnnotationMemberValue(
      Map.Entry<String, ValueExpression> member, ImportResolution resolution) {
    return mapValueExpression(member.getValue(), resolution);
  }

  /**
   * Maps a value expression to its Java source representation, resolving code templates through the
   * given imports of the compilation unit.
   *
   * @param expression value expression
   * @param resolution import bindings and qualification decisions for this compilation unit
   * @return Java source representation of the value
   */
  public static String mapValueExpression(ValueExpression expression, ImportResolution resolution) {
    return mapValueExpression(expression, resolution, TypePath.empty());
  }

  /**
   * Maps a value expression to its Java source representation like {@link
   * #mapValueExpression(ValueExpression, ImportResolution)}, with the lexical type path of the
   * usage site deciding whether declared methods hide static-imported members.
   *
   * @param expression value expression
   * @param resolution import bindings and qualification decisions for this compilation unit
   * @param usageTypePath lexical position of the usage site
   * @return Java source representation of the value
   */
  public static String mapValueExpression(
      ValueExpression expression, ImportResolution resolution, TypePath usageTypePath) {
    switch (expression.getKind()) {
      case TEMPLATE -> {
        return resolveCodeTemplate(expression.getTemplate(), resolution, usageTypePath);
      }
      case ANNOTATION -> {
        // nested annotations render recursively, including their typed members
        return mapAnnotation(expression.getAnnotation(), resolution);
      }
      case ARRAY -> {
        // arrays render every element through the same value mapping; braces are kept for
        // empty and single-element arrays since the element type is unknown here
        return expression.getElements().stream()
            .map(element -> mapValueExpression(element, resolution, usageTypePath))
            .collect(Collectors.joining(", ", "{", "}"));
      }
      default -> {
        // simple value kinds continue below
      }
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
      value = mapType(memberType, resolution) + "." + member;
    } else if (memberType != null) {
      value = resolution.qualifyStaticAccessIfColliding(memberType, value);
    }
    return value;
  }

  /**
   * Maps one annotation member to its {@code key = value} source representation.
   *
   * @param member member entry
   * @param resolution import bindings and qualification decisions for this compilation unit
   * @return Java source representation of the member assignment
   */
  public static String mapAnnotationMember(
      Map.Entry<String, ValueExpression> member, ImportResolution resolution) {
    String value = mapAnnotationMemberValue(member, resolution);
    return member.getKey() + " = " + value;
  }

  /**
   * Maps an interface name to Java source code, qualifying ambiguous simple names.
   *
   * @param interfaceName interface model
   * @param resolution import bindings and qualification decisions for this compilation unit
   * @return source representation of the interface type
   */
  public static String mapInterfaceToTypeName(
      InterfaceName interfaceName, ImportResolution resolution) {
    try {
      String qualifiedName =
          resolution.isFullyQualified(interfaceName)
              ? interfaceName.getRawQualifiedName()
              : interfaceName.getSimpleName();
      if (interfaceName.hasTypeParameters()) {
        String typeParameters =
            interfaceName.getTypeParameters().stream()
                .map(t -> mapType(t, resolution))
                .reduce((a, b) -> a + ", " + b)
                .orElse("");
        qualifiedName = qualifiedName + "<" + typeParameters + ">";
      }
      return prependTypeUseAnnotations(qualifiedName, interfaceName.getAnnotations(), resolution);
    } catch (Exception e) {
      throw new RendererException(
          e, "Failed to map interface %s: %s", interfaceName.toString(), e.getMessage());
    }
  }

  /**
   * Resolves the JavaPoet-style named template used in CodeTemplateDto to plain Java source code,
   * qualifying ambiguous simple names.
   *
   * @param codeDto code template DTO
   * @param resolution import bindings and qualification decisions for this compilation unit
   * @return resolved Java source code
   */
  public static String resolveCodeTemplate(CodeTemplateDto codeDto, ImportResolution resolution) {
    return resolveCodeTemplate(codeDto, resolution, TypePath.empty());
  }

  /**
   * Resolves the JavaPoet-style named template used in CodeTemplateDto to plain Java source code
   * like {@link #resolveCodeTemplate(CodeTemplateDto, ImportResolution)}, with the lexical type
   * path of the usage site deciding whether declared methods hide static-imported members.
   *
   * @param codeDto code template DTO
   * @param resolution import bindings and qualification decisions for this compilation unit
   * @param usageTypePath lexical position of the usage site
   * @return resolved Java source code
   */
  public static String resolveCodeTemplate(
      CodeTemplateDto codeDto, ImportResolution resolution, TypePath usageTypePath) {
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
        String reference = resolution.renderStaticMethodReference(owner, methodName, usageTypePath);
        code = code.replace("$" + label + ":T", reference);
      } else if (placeHolderValue instanceof MethodCodeTypePlaceholder typePlaceholder) {
        code = code.replace("$" + label + ":T", mapType(typePlaceholder.getValue(), resolution));
        code =
            code.replace("$" + label + ":B", mapBoxedType(typePlaceholder.getValue(), resolution));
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
   * @param resolution import bindings and qualification decisions for this compilation unit
   * @return true if any part of the type must render fully qualified
   */
  public static boolean requiresQualifiedType(TypeName type, ImportResolution resolution) {
    if (type == null) {
      return false;
    } else if (type instanceof TypeNameArray array) {
      return requiresQualifiedType(array.getTypeOfArray(), resolution);
    } else if (type instanceof TypeNameGeneric generic) {
      return requiresQualifiedType(generic.getRawType(), resolution)
          || generic.getInnerTypeArguments().stream()
              .anyMatch(argument -> requiresQualifiedType(argument, resolution));
    } else if (type instanceof TypeNameWildcard wildcard) {
      return wildcard
          .getBound()
          .map(bound -> requiresQualifiedType(bound, resolution))
          .orElse(false);
    }
    return resolution.isFullyQualified(type)
        || (type instanceof TypeNameNested nested
            && requiresQualifiedType(nested.getEnclosingType(), resolution));
  }

  private static String prependTypeUseAnnotations(
      String baseType, List<AnnotationDto> annotations, ImportResolution resolution) {
    if (CollectionUtils.isEmpty(annotations)) {
      return baseType;
    }
    String prefix =
        annotations.stream()
            .map(a -> mapAnnotation(a, resolution))
            .reduce((a, b) -> a + " " + b)
            .orElse("");
    return prefix + " " + baseType;
  }
}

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

/**
 * Backend-independent renderer from codegen model types to Java source text.
 *
 * <p>None of this logic depends on a specific code generation backend, because Java syntax and the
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
   * @param resolution simple names used by more than one distinct type in the generated class;
   *     affected types are emitted fully qualified (e.g. {@code java.sql.Date} next to {@code
   *     java.util.Date})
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
      // Keep owner qualification without the package name so owner generics remain intact;
      // only a collision of the innermost simple name requires the full qualified name.
      if (resolution.resolveType(nested) == ImportResolution.TypeRendering.FULLY_QUALIFIED) {
        mappedType = nested.getFullQualifiedName();
      } else if (hasGenericOwner(nested.getEnclosingType())) {
        // generic owner arguments cannot come from imports, so owner qualification is kept
        // even when the nested declaration wins its simple-name collision
        mappedType =
            qualifiedOwner(nested.getEnclosingType(), resolution) + "." + nested.getSimpleName();
      } else {
        mappedType = nested.getSimpleName();
      }
    } else {
      mappedType =
          resolution.resolveType(typeName) == ImportResolution.TypeRendering.FULLY_QUALIFIED
              ? typeName.getFullQualifiedName()
              : typeName.getSimpleName();
    }

    return prependTypeUseAnnotations(mappedType, typeName.getAnnotations(), resolution);
  }

  /**
   * Maps a type to a boxed Java source representation, qualifying ambiguous simple names.
   *
   * @param typeName type to map
   * @param resolution simple names used by more than one distinct type in the generated class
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
    } else if (resolution.resolveType(genericType.getRawType())
        == ImportResolution.TypeRendering.FULLY_QUALIFIED) {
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

  private static boolean hasGenericOwner(TypeName type) {
    // only a parameterized owner forces owner qualification; raw or non-generic owners
    // carry no arguments that imports could not express
    if (type instanceof TypeNameGeneric generic && !generic.getInnerTypeArguments().isEmpty()) {
      return true;
    }
    return type instanceof TypeNameNested nested && hasGenericOwner(nested.getEnclosingType());
  }

  private static String qualifiedOwner(TypeName type, ImportResolution resolution) {
    if (type instanceof TypeNameNested) {
      return mapType(type, resolution);
    }
    if (type instanceof TypeNameGeneric generic) {
      String arguments =
          generic.getInnerTypeArguments().stream()
              .map(argument -> qualifiedArgument(argument, resolution))
              .collect(Collectors.joining(", "));
      return qualifiedOwner(generic.getRawType(), resolution)
          + (arguments.isEmpty() ? "" : "<" + arguments + ">");
    }
    if (type.getAnnotations().isEmpty() || type.getPackageName().isEmpty()) {
      return prependTypeUseAnnotations(
          type.getFullQualifiedName(), type.getAnnotations(), resolution);
    }
    return type.getPackageName()
        + "."
        + prependTypeUseAnnotations(type.getSimpleName(), type.getAnnotations(), resolution);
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
   * @param resolution simple names used by more than one distinct type in the generated class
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
   * @param resolution colliding simple type names
   * @return Java source representation of the member value
   */
  public static String mapAnnotationMemberValue(
      Map.Entry<String, ValueExpression> member, ImportResolution resolution) {
    return mapValueExpression(member.getValue(), resolution);
  }

  public static String mapValueExpression(ValueExpression expression, ImportResolution resolution) {
    return mapValueExpression(expression, resolution, java.util.List.of());
  }

  /**
   * Maps a value expression like {@link #mapValueExpression(ValueExpression, ImportResolution)},
   * resolving static methods at a usage site inside the given lexical type path.
   *
   * @param expression value expression
   * @param resolution import binding and rendering resolution
   * @param usageTypePath lexical type path of the usage site, outermost type first
   * @return Java source representation of the value
   */
  public static String mapValueExpression(
      ValueExpression expression,
      ImportResolution resolution,
      java.util.List<String> usageTypePath) {
    if (expression.getKind() == ValueExpression.Kind.TEMPLATE) {
      return resolveCodeTemplate(expression.getTemplate(), resolution, usageTypePath);
    } else if (expression.getKind() == ValueExpression.Kind.ANNOTATION) {
      // nested annotations render recursively, including their typed members
      return mapAnnotation(expression.getAnnotation(), resolution);
    }
    String value =
        expression.getKind() == ValueExpression.Kind.STRING
            ? JavaLiterals.quote(expression.getValue())
            : expression.getValue();
    TypeName memberType = expression.getReferencedType();
    if (memberType != null
        && resolution.resolveType(memberType) == ImportResolution.TypeRendering.FULLY_QUALIFIED) {
      String simplePrefix = memberType.getSimpleName() + ".";
      if (value.startsWith(simplePrefix)) {
        value = memberType.getFullQualifiedName() + "." + value.substring(simplePrefix.length());
      }
    }
    return value;
  }

  /** Returns the raw fully qualified owner type name usable as a static-access qualifier. */
  static String fullyQualifiedOwner(TypeName owner) {
    if (owner instanceof TypeNameGeneric genericType) {
      return fullyQualifiedOwner(genericType.getRawType());
    }
    return owner.getFullQualifiedName();
  }

  /**
   * Maps one annotation member to its {@code key = value} source representation.
   *
   * @param member member entry
   * @param resolution colliding simple type names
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
   * @param resolution simple names used by more than one distinct type in the generated class
   * @return source representation of the interface type
   */
  public static String mapInterfaceToTypeName(
      InterfaceName interfaceName, ImportResolution resolution) {
    try {
      String qualifiedName =
          resolution.resolveType(
                      new TypeName(interfaceName.getPackageName(), interfaceName.getSimpleName()))
                  == ImportResolution.TypeRendering.FULLY_QUALIFIED
              ? interfaceName.getPackageName() + "." + interfaceName.getSimpleName()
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

  public static String resolveCodeTemplate(CodeTemplateDto codeDto, ImportResolution resolution) {
    return resolveCodeTemplate(codeDto, resolution, java.util.List.of());
  }

  /**
   * Resolves the code template like {@link #resolveCodeTemplate(CodeTemplateDto,
   * ImportResolution)}, deciding static-method references at a usage site inside the given lexical
   * type path.
   *
   * @param codeDto code template DTO
   * @param resolution import binding and rendering resolution
   * @param usageTypePath lexical type path of the usage site, outermost type first
   * @return resolved Java source code
   */
  public static String resolveCodeTemplate(
      CodeTemplateDto codeDto, ImportResolution resolution, java.util.List<String> usageTypePath) {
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
        String reference =
            switch (resolution.resolveStaticMethod(owner, methodName, usageTypePath)) {
              case UNQUALIFIED -> methodName;
              case OWNER_QUALIFIED -> mapType(owner, resolution) + "." + methodName;
              case FULLY_QUALIFIED -> fullyQualifiedOwner(owner) + "." + methodName;
            };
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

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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import org.javahelpers.codegen.model.annotation.AnnotationDto;
import org.javahelpers.codegen.model.annotation.InterfaceName;
import org.javahelpers.codegen.model.core.ClassFieldDto;
import org.javahelpers.codegen.model.core.GenerationTargetDto;
import org.javahelpers.codegen.model.declaration.AnnotationTypeDeclarationDto;
import org.javahelpers.codegen.model.declaration.ClassDeclarationDto;
import org.javahelpers.codegen.model.declaration.EnumDeclarationDto;
import org.javahelpers.codegen.model.declaration.InterfaceDeclarationDto;
import org.javahelpers.codegen.model.declaration.RecordDeclarationDto;
import org.javahelpers.codegen.model.declaration.TypeDeclarationDto;
import org.javahelpers.codegen.model.expression.ValueExpression;
import org.javahelpers.codegen.model.javadoc.JavadocDto;
import org.javahelpers.codegen.model.method.ConstructorDto;
import org.javahelpers.codegen.model.method.MethodDto;
import org.javahelpers.codegen.model.method.MethodParameterDto;
import org.javahelpers.codegen.model.type.GenericParameterDto;
import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.codegen.model.type.TypeNameArray;
import org.javahelpers.codegen.model.type.TypeNameVariable;

/**
 * Calculates Java source-level constructor and method signatures from generation DTOs.
 *
 * <p>Signatures follow Java's type erasure rules (JLS §4.6): during compilation the compiler
 * replaces every type variable with its first upper bound — {@code T extends Number} becomes {@code
 * Number}, an unbounded {@code T} becomes {@code Object}. As a consequence two methods like {@code
 * m(T)} and {@code m(Number)} in a {@code <T extends Number>} class are the same method to the
 * compiler. Because the generated source is compiled with exactly these rules, signatures here are
 * calculated with the same substitution, so collisions are detected the way javac would see them.
 */
public final class JavaSignatures {

  private JavaSignatures() {}

  /**
   * Returns the Javadoc of a declaration, if present.
   *
   * @param declaration type declaration
   * @return declared Javadoc, if any
   */
  public static Optional<JavadocDto> javadoc(TypeDeclarationDto declaration) {
    return Optional.ofNullable(declaration.getJavadoc());
  }

  /**
   * Returns the annotations of a declaration in source order.
   *
   * @param declaration type declaration
   * @return declared annotations
   */
  public static List<AnnotationDto> annotations(TypeDeclarationDto declaration) {
    return declaration.getAnnotations();
  }

  /**
   * Returns the superclass of a class declaration, empty for all other kinds.
   *
   * @param declaration type declaration
   * @return declared superclass, if any
   */
  public static Optional<TypeName> superType(TypeDeclarationDto declaration) {
    return declaration instanceof ClassDeclarationDto value
        ? Optional.ofNullable(value.getSuperType())
        : Optional.empty();
  }

  /**
   * Returns enum constant argument expressions in declaration order.
   *
   * @param declaration type declaration
   * @return expressions, empty for non-enum declarations
   */
  public static List<ValueExpression> enumValueExpressions(TypeDeclarationDto declaration) {
    return declaration instanceof EnumDeclarationDto value
        ? value.getConstants().stream()
            .flatMap(constant -> constant.getArguments().stream())
            .toList()
        : List.of();
  }

  /**
   * Returns the methods of a declaration.
   *
   * @param declaration type declaration
   * @return declared methods
   */
  public static List<MethodDto> methods(TypeDeclarationDto declaration) {
    return declaration.getMethods();
  }

  /**
   * Returns the nested declarations in source order.
   *
   * @param declaration type declaration
   * @return nested declarations
   */
  public static List<TypeDeclarationDto> nestedTypes(TypeDeclarationDto declaration) {
    return declaration.getNestedTypes();
  }

  /**
   * Returns the constructors a declaration kind supports: classes, enums and records may declare
   * constructors, interfaces and annotation types may not.
   *
   * @param declaration type declaration
   * @return constructors of the declaration, empty for kinds without constructor support
   */
  public static List<ConstructorDto> constructors(TypeDeclarationDto declaration) {
    if (declaration instanceof ClassDeclarationDto value) {
      return value.getConstructors();
    } else if (declaration instanceof EnumDeclarationDto value) {
      return value.getConstructors();
    } else if (declaration instanceof RecordDeclarationDto value) {
      return value.getConstructors();
    } else {
      return List.of();
    }
  }

  /**
   * Returns the fields a declaration kind carries: class and enum fields, interface and annotation
   * type constants, and for records the components together with the static fields.
   *
   * @param declaration type declaration
   * @return fields of the declaration, empty for kinds without field support
   */
  public static List<ClassFieldDto> fields(TypeDeclarationDto declaration) {
    if (declaration instanceof ClassDeclarationDto value) {
      return value.getFields();
    } else if (declaration instanceof InterfaceDeclarationDto value) {
      return value.getConstantFields();
    } else if (declaration instanceof AnnotationTypeDeclarationDto value) {
      return value.getConstantFields();
    } else if (declaration instanceof EnumDeclarationDto value) {
      return value.getFields();
    } else if (declaration instanceof RecordDeclarationDto value) {
      List<ClassFieldDto> fields = new ArrayList<>(value.getComponents());
      fields.addAll(value.getStaticFields());
      return fields;
    } else {
      return List.of();
    }
  }

  /**
   * Returns the generic type parameters a declaration kind supports: classes, interfaces and
   * records may be generic, enums and annotation types may not.
   *
   * @param declaration type declaration
   * @return generic type parameters of the declaration, empty for non-generic kinds
   */
  public static List<GenericParameterDto> generics(TypeDeclarationDto declaration) {
    if (declaration instanceof ClassDeclarationDto value) {
      return value.getGenerics();
    } else if (declaration instanceof InterfaceDeclarationDto value) {
      return value.getGenerics();
    } else if (declaration instanceof RecordDeclarationDto value) {
      return value.getGenerics();
    } else {
      return List.of();
    }
  }

  /**
   * Returns the interfaces a declaration kind relates to: implemented interfaces of classes,
   * records and enums, and the extended interfaces of interface declarations.
   *
   * @param declaration type declaration
   * @return interfaces of the declaration, empty for annotation types
   */
  public static List<InterfaceName> interfaces(TypeDeclarationDto declaration) {
    if (declaration instanceof ClassDeclarationDto value) {
      return value.getInterfaces();
    } else if (declaration instanceof InterfaceDeclarationDto value) {
      return value.getExtendedInterfaces();
    } else if (declaration instanceof RecordDeclarationDto value) {
      return value.getInterfaces();
    } else if (declaration instanceof EnumDeclarationDto value) {
      return value.getInterfaces();
    } else {
      return List.of();
    }
  }

  /**
   * Returns the parameters a constructor effectively conflicts on: a constructor without parameters
   * on a record is the compact constructor, which is the canonical constructor — so it conflicts
   * with any constructor declared with the full component parameter list, even though it is written
   * without parameters. All other constructors conflict on their declared parameters.
   *
   * @param declaration type declaration the constructor belongs to
   * @param constructor constructor to inspect
   * @return component-derived parameters for compact record constructors, declared parameters
   *     otherwise
   */
  public static List<MethodParameterDto> effectiveConstructorParameters(
      TypeDeclarationDto declaration, ConstructorDto constructor) {
    if (declaration instanceof RecordDeclarationDto rec && constructor.getParameters().isEmpty()) {
      return rec.getComponents().stream()
          .map(
              field -> {
                MethodParameterDto parameter = new MethodParameterDto();
                parameter.setParameterName(field.getFieldName());
                parameter.setParameterTypeName(field.getFieldType());
                return parameter;
              })
          .toList();
    }
    return constructor.getParameters();
  }

  /**
   * Returns the signature of a method using type erasure for its declared type variables.
   *
   * @param method method model
   * @return method signature
   */
  public static String methodSignature(MethodDto method) {
    return methodSignature(method, Map.of());
  }

  /**
   * Deduplicates methods by their erased signature, keeping the first occurrence. Any backend
   * emitting methods must not emit duplicate signatures, so this safety net lives next to the
   * signature computation instead of being reimplemented per backend.
   *
   * @param methods methods to deduplicate, in emission order
   * @param typeVariableUpperBounds upper bounds substituting unresolved type variables
   * @param duplicateWarning consumer receiving a warning for every dropped duplicate
   * @return methods without duplicate signatures, in original order
   */
  public static List<MethodDto> deduplicateBySignature(
      List<MethodDto> methods,
      Map<String, TypeName> typeVariableUpperBounds,
      Consumer<String> duplicateWarning) {
    Set<String> seenSignatures = new HashSet<>();
    List<MethodDto> deduplicated = new ArrayList<>(methods.size());
    for (MethodDto method : methods) {
      String signature = methodSignature(method, typeVariableUpperBounds);
      if (seenSignatures.add(signature)) {
        deduplicated.add(method);
      } else {
        duplicateWarning.accept(signature);
      }
    }
    return deduplicated;
  }

  /**
   * Returns the signature of a method using type erasure for owner and method type variables.
   *
   * @param method method model
   * @param ownerTypeVariableUpperBounds upper bounds of type variables declared by the owner
   * @return method signature
   */
  public static String methodSignature(
      MethodDto method, Map<String, TypeName> ownerTypeVariableUpperBounds) {
    return methodSignature(
        method.getMethodName(),
        method.getParameters(),
        method.getGenericParameters(),
        ownerTypeVariableUpperBounds);
  }

  /**
   * Returns the signature of a method using type erasure for owner and method type variables.
   *
   * @param methodName method name
   * @param parameters method parameters
   * @param genericParameters type variables declared by the method
   * @param ownerTypeVariableUpperBounds upper bounds of type variables declared by the owner
   * @return method signature
   */
  public static String methodSignature(
      String methodName,
      List<MethodParameterDto> parameters,
      List<GenericParameterDto> genericParameters,
      Map<String, TypeName> ownerTypeVariableUpperBounds) {
    Map<String, TypeName> signatureTypeVariableUpperBounds =
        new HashMap<>(ownerTypeVariableUpperBounds);
    addTypeVariableUpperBounds(genericParameters, signatureTypeVariableUpperBounds);
    return methodName + parametersSignature(parameters, signatureTypeVariableUpperBounds);
  }

  /**
   * Returns the signature of constructor parameters using type erasure for owner type variables.
   *
   * @param parameters constructor parameters
   * @param ownerTypeVariableUpperBounds upper bounds of type variables declared by the owner
   * @return constructor parameter signature
   */
  public static String constructorSignature(
      List<MethodParameterDto> parameters, Map<String, TypeName> ownerTypeVariableUpperBounds) {
    return parametersSignature(parameters, ownerTypeVariableUpperBounds);
  }

  /**
   * Creates a lookup of type-variable names to their first upper bound for a generation target.
   *
   * @param target generation target class
   * @return upper bounds by type-variable name
   */
  public static Map<String, TypeName> typeVariableUpperBounds(GenerationTargetDto target) {
    return typeVariableUpperBounds(generics(target.getDeclaration()));
  }

  /**
   * Creates a lookup of type-variable names to their first upper bound for a type declaration.
   *
   * @param declaration type declaration
   * @return upper bounds by type-variable name
   */
  public static Map<String, TypeName> typeVariableUpperBounds(TypeDeclarationDto declaration) {
    return typeVariableUpperBounds(generics(declaration));
  }

  /**
   * Creates a lookup of type-variable names to their first upper bound.
   *
   * @param generics type variables
   * @return upper bounds by type-variable name
   */
  public static Map<String, TypeName> typeVariableUpperBounds(List<GenericParameterDto> generics) {
    Map<String, TypeName> result = new HashMap<>();
    addTypeVariableUpperBounds(generics, result);
    return result;
  }

  /**
   * Adds type-variable names and their first upper bounds to a lookup.
   *
   * @param generics type variables
   * @param typeVariableUpperBounds target lookup
   */
  public static void addTypeVariableUpperBounds(
      List<GenericParameterDto> generics, Map<String, TypeName> typeVariableUpperBounds) {
    for (GenericParameterDto generic : generics) {
      typeVariableUpperBounds.put(
          generic.getName(),
          generic.getUpperBounds().stream().findFirst().orElse(TypeName.of(Object.class)));
    }
  }

  private static String parametersSignature(
      List<MethodParameterDto> parameters, Map<String, TypeName> typeVariableUpperBounds) {
    StringBuilder signature = new StringBuilder("(");
    for (int i = 0; i < parameters.size(); i++) {
      if (i > 0) {
        signature.append(',');
      }
      signature.append(typeErasure(parameters.get(i).getParameterType(), typeVariableUpperBounds));
    }
    return signature.append(')').toString();
  }

  /**
   * Resolves a type to its erasure (JLS §4.6): type variables are replaced by their first upper
   * bound, applied recursively through array types; all other types are already their own erasure.
   */
  private static String typeErasure(TypeName type, Map<String, TypeName> typeVariableUpperBounds) {
    if (type instanceof TypeNameVariable) {
      TypeName bound = typeVariableUpperBounds.get(type.getSimpleName());
      return bound == null
          ? type.getRawQualifiedName()
          : typeErasure(bound, typeVariableUpperBounds);
    }
    if (type instanceof TypeNameArray arrayType) {
      return typeErasure(arrayType.getTypeOfArray(), typeVariableUpperBounds) + "[]";
    }
    return type.getRawQualifiedName();
  }
}

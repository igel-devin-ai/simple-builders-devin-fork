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

import static java.util.Objects.requireNonNull;

import java.util.Optional;
import org.apache.commons.lang3.Strings;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.javahelpers.codegen.model.annotation.AnnotationDto;

/**
 * TypeName is the unambiguously definition of a type. Holding name of class and package. Could be
 * extended to be a type with generic parts.
 */
public class TypeName {
  /** Name of package. */
  private final String packageName;

  /** Name of class. */
  private final String className;

  /** Annotations on this type (TYPE_USE). */
  private final java.util.List<AnnotationDto> annotations = new java.util.ArrayList<>();

  /** Whether this type has an empty constructor. */
  private boolean hasEmptyConstructor = false;

  /** Whether this type represents an enum. */
  private boolean enumType = false;

  /**
   * Constructor for TypeName.
   *
   * @param packageName name of package
   * @param className simple name of class without enclosing-type qualifiers, could not be null and
   *     must not contain {@code '.'}; model nested types explicitly as {@link TypeNameNested}
   */
  public TypeName(String packageName, String className) {
    this.packageName = packageName;
    this.className = validateSimpleName(className);
  }

  /**
   * Validates that a simple type name carries no enclosing-type qualifiers. Reusable by subclasses
   * modeling nested types explicitly.
   *
   * @param simpleName the simple name to validate, could not be null
   * @return the validated simple name
   * @throws IllegalArgumentException if the simple name contains {@code '.'}
   */
  protected static String validateSimpleName(String simpleName) {
    requireNonNull(simpleName);
    if (simpleName.contains(".")) {
      throw new IllegalArgumentException(
          "simple name must not contain '.': '"
              + simpleName
              + "' — model nested types explicitly as TypeNameNested");
    }
    return simpleName;
  }

  /**
   * Returns name of package
   *
   * @return package name of type {@code java.lang.String}
   */
  public String getPackageName() {
    return packageName;
  }

  /**
   * Returns name of class
   *
   * @return class name of type {@code java.lang.String}
   */
  public String getClassName() {
    // For a top-level type the class name is the simple name; subclasses modeling nesting or
    // type structure override this to carry the in-package class path instead.
    return getSimpleName();
  }

  /**
   * Returns the innermost simple type name.
   *
   * @return simple type name without package or enclosing-type qualifiers
   */
  public String getSimpleName() {
    // Most types are top-level types, so their simple name is the class name. The field is used
    // directly instead of the virtual getClassName(): subclasses may carry the in-package class
    // path there, while the simple name never contains enclosing-type qualifiers.
    return className;
  }

  /**
   * Checks whether this type is part of the {@code java.lang} package, which is auto-imported by
   * the Java language.
   *
   * @return false for types in any other package, including subpackages of {@code java.lang}
   */
  public boolean isInJavaLangPackage() {
    return Strings.CI.equals(packageName, "java.lang");
  }

  /**
   * Checks whether any immediate type argument is a wildcard.
   *
   * @return false for types without generic arguments
   */
  public boolean hasWildcardArguments() {
    return false;
  }

  /**
   * Returns the simple name with generic type arguments (if any), without package prefixes.
   *
   * <p>For a plain {@code TypeName} this is equivalent to {@link #getClassName()}. Subclasses like
   * {@link TypeNameGeneric} override this to include generic parameters, e.g. {@code List<String>}
   * instead of just {@code List}.
   *
   * @return simple name with generics, e.g. {@code String} or {@code List<String>}
   */
  public String getSimpleNameWithGenerics() {
    return getClassName();
  }

  /**
   * Returns the full qualified name (package + class name).
   *
   * @return full qualified name of type {@code java.lang.String}
   */
  public String getFullQualifiedName() {
    return packageName.isEmpty() ? className : packageName + "." + className;
  }

  /**
   * Returns the qualified type name without type arguments.
   *
   * @return raw qualified name, suitable for imports and element lookup
   */
  public String getRawQualifiedName() {
    return packageName.isEmpty() ? className : packageName + "." + className;
  }

  /** Returns the full qualified name of this type. */
  @Override
  public String toString() {
    return getFullQualifiedName();
  }

  /**
   * Returns the list of annotations on this type.
   *
   * @return list of annotations
   */
  public java.util.List<AnnotationDto> getAnnotations() {
    return annotations;
  }

  /**
   * Adds an annotation to this type.
   *
   * @param annotation the annotation to add
   */
  public void addAnnotation(AnnotationDto annotation) {
    this.annotations.add(annotation);
  }

  /**
   * Returns whether this type has an empty constructor.
   *
   * @return true if the type has an empty constructor
   */
  public boolean hasEmptyConstructor() {
    return hasEmptyConstructor;
  }

  /**
   * Sets whether this type has an empty constructor.
   *
   * @param hasEmptyConstructor true if the type has an empty constructor
   */
  public void setHasEmptyConstructor(boolean hasEmptyConstructor) {
    this.hasEmptyConstructor = hasEmptyConstructor;
  }

  /**
   * Returns whether this type is a nested (inner) class carrying an enclosing-type qualifier.
   *
   * @return true if this type is nested inside another class
   */
  public boolean isNestedType() {
    return false;
  }

  /**
   * Returns whether this type represents an enum.
   *
   * @return true if this type is an enum
   */
  public boolean isEnumType() {
    return enumType;
  }

  /**
   * Sets whether this type represents an enum.
   *
   * @param enumType true if this type is an enum
   */
  public void setEnumType(boolean enumType) {
    this.enumType = enumType;
  }

  /**
   * Helper function to hold a specific inner type.Is empty if this is a class without generic parts
   * or a class has multiple generics.
   *
   * @return {@code java.util.Optional<TypeName>} if there is a single inner generic type, otherwise
   *     {@code java.util.Optional.EMPTY}
   */
  public Optional<TypeName> getInnerType() {
    return Optional.empty();
  }

  /**
   * Checks whether this type name refers to the given class.
   *
   * <p>Compares the base class name ({@code List} for {@code List<String>}) and the package name
   * with the given class. Array types never match their element class.
   *
   * @param type the class to compare against, must not be null
   * @return true if this type name refers to the given class
   */
  public boolean is(Class<?> type) {
    requireNonNull(type);
    return !(this instanceof TypeNameArray)
        && Strings.CS.equals(className, type.getSimpleName())
        && Strings.CS.equals(packageName, type.getPackageName());
  }

  /**
   * Checks whether this type name refers to any of the given classes.
   *
   * @param types the classes to compare against, must not be null
   * @return true if this type name refers to at least one of the given classes
   */
  public boolean isAnyOf(Class<?>... types) {
    requireNonNull(types);
    return java.util.Arrays.stream(types).anyMatch(this::is);
  }

  /**
   * Parses a type from its Java source representation, e.g. {@code
   * TypeName.parse("java.util.List<other.Outer<String>.Inner<Integer>>")}. Convenience delegate to
   * {@link org.javahelpers.codegen.util.TypeNameParser#parse(String)} — see there for supported
   * syntax and conventions.
   *
   * @param sourceRepresentation type in Java source syntax
   * @return parsed type model
   */
  public static TypeName parse(String sourceRepresentation) {
    return org.javahelpers.codegen.util.TypeNameParser.parse(sourceRepresentation);
  }

  /**
   * Creates a new instance of {@code TypeName} from an existing {@code Class}. Primitive classes
   * are mapped to corresponding {@link TypeNamePrimitive} instances.
   *
   * @param clazz existing class to retrieve package and class-name from
   * @return a new TypeName instance representing the given class
   */
  public static TypeName of(Class<?> clazz) {
    if (clazz.isPrimitive()) {
      return TypeNamePrimitive.fromPrimitiveClass(clazz);
    }
    return new TypeName(clazz.getPackageName(), clazz.getSimpleName());
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }

    if (o == null || getClass() != o.getClass()) {
      return false;
    }

    TypeName typeName = (TypeName) o;

    return new EqualsBuilder()
        .append(packageName, typeName.packageName)
        .append(className, typeName.className)
        .isEquals();
  }

  @Override
  public int hashCode() {
    return new HashCodeBuilder(17, 37).append(packageName).append(className).toHashCode();
  }

  /**
   * Checks if this type has an annotation with the given fully qualified name.
   *
   * @param annotationFqn the fully qualified name of the annotation to check for
   * @return true if the type has the specified annotation
   */
  public boolean hasAnnotation(String annotationFqn) {
    if (annotationFqn == null || annotations.isEmpty()) {
      return false;
    }
    return annotations.stream()
        .anyMatch(
            annotation ->
                annotation.getAnnotationType() != null
                    && annotationFqn.equals(annotation.getAnnotationType().getFullQualifiedName()));
  }
}

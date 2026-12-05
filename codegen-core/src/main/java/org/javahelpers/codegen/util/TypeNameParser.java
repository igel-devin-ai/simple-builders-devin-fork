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
import org.javahelpers.codegen.model.annotation.AnnotationDto;
import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.codegen.model.type.TypeNameArray;
import org.javahelpers.codegen.model.type.TypeNameGeneric;
import org.javahelpers.codegen.model.type.TypeNameList;
import org.javahelpers.codegen.model.type.TypeNameMap;
import org.javahelpers.codegen.model.type.TypeNameNested;
import org.javahelpers.codegen.model.type.TypeNamePrimitive;
import org.javahelpers.codegen.model.type.TypeNameSet;
import org.javahelpers.codegen.model.type.TypeNameVariable;
import org.javahelpers.codegen.model.type.TypeNameWildcard;

/**
 * Parses a {@link TypeName} from its Java source representation, e.g. {@code
 * TypeNameParser.parse("java.util.List<other.Outer<String>.Inner<Integer>>")}. Covers the full type
 * model: parameterized types with nesting, owner-generic inner classes, arrays, wildcards, type
 * variables, primitives and type-use annotations.
 *
 * <h4>Conventions and limitations:</h4>
 *
 * <ul>
 *   <li>Package segments are lowercase-leading, class segments uppercase-leading (standard Java
 *       naming convention) — this is how nested classes are distinguished from packages.
 *   <li>A single uppercase letter without package (e.g. {@code T}) is parsed as a type variable;
 *       longer single-segment names are parsed as classes without package.
 *   <li>Type-use annotations are supported without member values only ({@code @Nullable String}).
 *   <li>Types assignable to {@code java.util.List}, {@code java.util.Set} or {@code java.util.Map}
 *       — interfaces and implementations like {@code LinkedList} — are recognized via reflection
 *       and produce the collection-specific subclasses ({@code TypeNameList}, {@code TypeNameSet},
 *       {@code TypeNameMap}); types not loadable at parse time stay plain {@link TypeNameGeneric}.
 * </ul>
 */
public final class TypeNameParser {

  private TypeNameParser() {}

  private String source;
  private int pos;

  /**
   * Parses the given Java source type representation into the type model.
   *
   * @param sourceRepresentation type in Java source syntax
   * @return parsed type model
   * @throws IllegalArgumentException if the source cannot be parsed as a Java type
   */
  public static TypeName parse(String sourceRepresentation) {
    TypeNameParser parser = new TypeNameParser();
    parser.source = sourceRepresentation;
    parser.pos = 0;
    TypeName result = parser.parseType();
    parser.skipWhitespace();
    if (parser.pos != parser.source.length()) {
      throw error(parser.source, parser.pos, "unexpected trailing characters");
    }
    return result;
  }

  private TypeName parseType() {
    skipWhitespace();
    List<AnnotationDto> annotations = parseAnnotations();
    TypeName result;
    if (peek('?')) {
      result = parseWildcard();
    } else {
      result = parseNamedType();
    }
    skipWhitespace();
    while (peek('[')) {
      expect('[');
      skipWhitespace();
      expect(']');
      result = new TypeNameArray(result);
      skipWhitespace();
    }
    for (AnnotationDto annotation : annotations) {
      result.getAnnotations().add(annotation);
    }
    return result;
  }

  private List<AnnotationDto> parseAnnotations() {
    List<AnnotationDto> annotations = new ArrayList<>();
    while (true) {
      skipWhitespace();
      if (!peek('@')) {
        return annotations;
      }
      pos++;
      List<String> segments = parseQualifiedSegments();
      TypeName type = toTypeName(segments);
      AnnotationDto annotation = new AnnotationDto();
      annotation.setAnnotationType(type);
      annotations.add(annotation);
      skipWhitespace();
    }
  }

  private TypeName parseWildcard() {
    expect('?');
    skipWhitespace();
    if (matchKeyword("extends")) {
      return TypeNameWildcard.extendsBound(parseType());
    }
    if (matchKeyword("super")) {
      return TypeNameWildcard.superBound(parseType());
    }
    return new TypeNameWildcard();
  }

  private TypeName parseNamedType() {
    List<String> segments = new ArrayList<>();
    List<List<TypeName>> genericArgsPerSegment = new ArrayList<>();
    segments.add(parseIdentifier());
    genericArgsPerSegment.add(parseOptionalTypeArguments());
    while (true) {
      skipWhitespace();
      if (!peek('.') || isGenericCloseAhead()) {
        break;
      }
      pos++;
      segments.add(parseIdentifier());
      genericArgsPerSegment.add(parseOptionalTypeArguments());
    }

    // single primitive or type variable
    if (segments.size() == 1 && genericArgsPerSegment.get(0) == null) {
      TypeNamePrimitive primitive = primitiveFor(segments.get(0));
      if (primitive != null) {
        return primitive;
      }
      String name = segments.get(0);
      if (name.length() == 1 && Character.isUpperCase(name.charAt(0))) {
        return new TypeNameVariable(name);
      }
    }

    // partition segments: lowercase-leading = package, then classes
    int firstClassIndex = 0;
    while (firstClassIndex < segments.size()
        && !Character.isUpperCase(segments.get(firstClassIndex).charAt(0))) {
      firstClassIndex++;
    }
    if (firstClassIndex >= segments.size()) {
      throw error(source, pos, "no class name found (segments must be uppercase-leading)");
    }
    String packageName = String.join(".", segments.subList(0, firstClassIndex));
    TypeName current =
        wrapGenerics(
            new TypeName(packageName, segments.get(firstClassIndex)),
            genericArgsPerSegment.get(firstClassIndex));
    for (int i = firstClassIndex + 1; i < segments.size(); i++) {
      current =
          wrapGenerics(new TypeNameNested(current, segments.get(i)), genericArgsPerSegment.get(i));
    }
    return current;
  }

  private static TypeName wrapGenerics(TypeName raw, List<TypeName> args) {
    if (args == null) {
      return raw;
    }
    if (args.isEmpty()) {
      throw new IllegalArgumentException("diamond operator <> is not a concrete type");
    }
    TypeName collectionType = asCollectionType(raw, args);
    if (collectionType != null) {
      return collectionType;
    }
    return new TypeNameGeneric(raw, args);
  }

  /**
   * Recognizes types assignable to {@link java.util.List}, {@link java.util.Set} or {@link
   * java.util.Map} — the interfaces themselves as well as implementations like {@code LinkedList} —
   * and produces the collection-specific model subclasses. Recognition uses reflection against the
   * runtime classpath; types that cannot be loaded or are no collections stay plain {@link
   * TypeNameGeneric}.
   */
  private static TypeName asCollectionType(TypeName raw, List<TypeName> args) {
    Class<?> clazz = tryLoad(raw.getFullQualifiedName());
    if (clazz == null) {
      return null;
    }
    if (java.util.Map.class.isAssignableFrom(clazz) && args.size() == 2) {
      return new TypeNameMap(raw, args, args.get(0), args.get(1));
    }
    if (java.util.List.class.isAssignableFrom(clazz) && args.size() == 1) {
      return new TypeNameList(raw, args, args.get(0));
    }
    if (java.util.Set.class.isAssignableFrom(clazz) && args.size() == 1) {
      return new TypeNameSet(raw, args, args.get(0));
    }
    return null;
  }

  private static Class<?> tryLoad(String fullQualifiedName) {
    try {
      return Class.forName(fullQualifiedName, false, TypeNameParser.class.getClassLoader());
    } catch (ClassNotFoundException | NoClassDefFoundError | ExceptionInInitializerError e) {
      return null;
    }
  }

  private List<TypeName> parseOptionalTypeArguments() {
    skipWhitespace();
    if (!peek('<')) {
      return null;
    }
    pos++;
    List<TypeName> args = new ArrayList<>();
    skipWhitespace();
    if (peek('>')) {
      pos++;
      return args;
    }
    while (true) {
      args.add(parseType());
      skipWhitespace();
      if (peek(',')) {
        pos++;
        continue;
      }
      expect('>');
      return args;
    }
  }

  private List<String> parseQualifiedSegments() {
    List<String> segments = new ArrayList<>();
    segments.add(parseIdentifier());
    while (true) {
      skipWhitespace();
      if (!peek('.')) {
        return segments;
      }
      pos++;
      segments.add(parseIdentifier());
    }
  }

  private static TypeName toTypeName(List<String> segments) {
    if (segments.size() == 1) {
      return new TypeName("", segments.get(0));
    }
    int firstClassIndex = 0;
    while (firstClassIndex < segments.size()
        && !Character.isUpperCase(segments.get(firstClassIndex).charAt(0))) {
      firstClassIndex++;
    }
    String packageName = String.join(".", segments.subList(0, firstClassIndex));
    TypeName current = new TypeName(packageName, segments.get(firstClassIndex));
    for (int i = firstClassIndex + 1; i < segments.size(); i++) {
      current = new TypeNameNested(current, segments.get(i));
    }
    return current;
  }

  private String parseIdentifier() {
    skipWhitespace();
    int start = pos;
    if (pos >= source.length() || !Character.isJavaIdentifierStart(source.charAt(pos))) {
      throw error(source, pos, "identifier expected");
    }
    pos++;
    while (pos < source.length() && Character.isJavaIdentifierPart(source.charAt(pos))) {
      pos++;
    }
    return source.substring(start, pos);
  }

  private boolean matchKeyword(String keyword) {
    if (source.startsWith(keyword, pos)) {
      int end = pos + keyword.length();
      if (end >= source.length() || !Character.isJavaIdentifierPart(source.charAt(end))) {
        pos = end;
        skipWhitespace();
        return true;
      }
    }
    return false;
  }

  private boolean isGenericCloseAhead() {
    return false;
  }

  private void skipWhitespace() {
    while (pos < source.length() && Character.isWhitespace(source.charAt(pos))) {
      pos++;
    }
  }

  private boolean peek(char c) {
    return pos < source.length() && source.charAt(pos) == c;
  }

  private void expect(char c) {
    if (!peek(c)) {
      throw error(source, pos, "'" + c + "' expected");
    }
    pos++;
  }

  private static TypeNamePrimitive primitiveFor(String name) {
    return switch (name) {
      case "void" -> TypeNamePrimitive.VOID;
      case "boolean" -> TypeNamePrimitive.BOOLEAN;
      case "byte" -> TypeNamePrimitive.BYTE;
      case "short" -> TypeNamePrimitive.SHORT;
      case "int" -> TypeNamePrimitive.INT;
      case "long" -> TypeNamePrimitive.LONG;
      case "char" -> TypeNamePrimitive.CHAR;
      case "float" -> TypeNamePrimitive.FLOAT;
      case "double" -> TypeNamePrimitive.DOUBLE;
      default -> null;
    };
  }

  private static IllegalArgumentException error(String source, int pos, String message) {
    return new IllegalArgumentException(
        "Cannot parse type '%s': %s at position %d".formatted(source, message, pos));
  }
}

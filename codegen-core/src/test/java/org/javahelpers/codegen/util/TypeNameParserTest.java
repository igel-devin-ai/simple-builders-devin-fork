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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.codegen.model.type.TypeNameArray;
import org.javahelpers.codegen.model.type.TypeNameGeneric;
import org.javahelpers.codegen.model.type.TypeNameNested;
import org.javahelpers.codegen.model.type.TypeNamePrimitive;
import org.javahelpers.codegen.model.type.TypeNameVariable;
import org.javahelpers.codegen.model.type.TypeNameWildcard;
import org.junit.jupiter.api.Test;

class TypeNameParserTest {

  @Test
  void parsesPlainClassName() {
    TypeName result = TypeNameParser.parse("java.lang.String");
    assertEquals(new TypeName("java.lang", "String"), result);
  }

  @Test
  void parsesParameterizedType() {
    TypeName result = TypeNameParser.parse("java.util.List<java.lang.String>");
    assertEquals(
        org.javahelpers.codegen.model.type.TypeNameList.of(new TypeName("java.lang", "String")),
        result);
  }

  @Test
  void parsesNestedGenerics() {
    TypeName result = TypeNameParser.parse("java.util.Map<String, java.util.List<Integer>>");
    assertInstanceOf(TypeNameGeneric.class, result);
    TypeNameGeneric generic = (TypeNameGeneric) result;
    assertEquals(2, generic.getInnerTypeArguments().size());
    assertEquals(new TypeName("java.lang", "String"), generic.getInnerTypeArguments().get(0));
    assertInstanceOf(TypeNameGeneric.class, generic.getInnerTypeArguments().get(1));
  }

  @Test
  void parsesOwnerGenericInnerClass() {
    TypeName result =
        TypeNameParser.parse("other.Outer<java.lang.String>.Inner<java.lang.Integer>");
    assertInstanceOf(TypeNameGeneric.class, result);
    TypeNameGeneric inner = (TypeNameGeneric) result;
    assertEquals(new TypeName("java.lang", "Integer"), inner.getInnerTypeArguments().get(0));
    assertInstanceOf(TypeNameNested.class, inner.getRawType());
    TypeNameNested nested = (TypeNameNested) inner.getRawType();
    assertEquals("other.Outer.Inner", nested.getRawQualifiedName());
    assertInstanceOf(TypeNameGeneric.class, nested.getEnclosingType());
  }

  @Test
  void parsesArrays() {
    assertEquals(
        new TypeNameArray(new TypeName("java.lang", "String")),
        TypeNameParser.parse("java.lang.String[]"));
    TypeName result = TypeNameParser.parse("int[][]");
    assertInstanceOf(TypeNameArray.class, result);
    assertEquals(new TypeNameArray(new TypeNameArray(TypeNamePrimitive.INT)), result);
  }

  @Test
  void parsesArrayOfGeneric() {
    TypeName result = TypeNameParser.parse("java.util.List<String>[]");
    assertInstanceOf(TypeNameArray.class, result);
    assertInstanceOf(TypeNameGeneric.class, ((TypeNameArray) result).getTypeOfArray());
  }

  @Test
  void parsesWildcards() {
    assertEquals(new TypeNameWildcard(), TypeNameParser.parse("?"));
    assertEquals(
        TypeNameWildcard.extendsBound(new TypeName("java.lang", "Number")),
        TypeNameParser.parse("? extends java.lang.Number"));
    assertEquals(
        TypeNameWildcard.superBound(new TypeName("java.lang", "Number")),
        TypeNameParser.parse("? super java.lang.Number"));
  }

  @Test
  void parsesWildcardInsideGenerics() {
    TypeName result = TypeNameParser.parse("java.util.List<? extends Number>");
    TypeNameGeneric generic = assertInstanceOf(TypeNameGeneric.class, result);
    assertEquals(
        TypeNameWildcard.extendsBound(new TypeName("java.lang", "Number")),
        generic.getInnerTypeArguments().get(0));
  }

  @Test
  void parsesTypeVariables() {
    assertEquals(new TypeNameVariable("T"), TypeNameParser.parse("T"));
    assertEquals(new TypeNameVariable("E"), TypeNameParser.parse("E"));
  }

  @Test
  void parsesPrimitives() {
    assertEquals(TypeNamePrimitive.INT, TypeNameParser.parse("int"));
    assertEquals(TypeNamePrimitive.VOID, TypeNameParser.parse("void"));
    assertEquals(TypeNamePrimitive.DOUBLE, TypeNameParser.parse("double"));
  }

  @Test
  void parsesTypeUseAnnotations() {
    TypeName result = TypeNameParser.parse("@org.jetbrains.Nullable java.lang.String");
    assertEquals(1, result.getAnnotations().size());
    assertEquals(
        new TypeName("org.jetbrains", "Nullable"),
        result.getAnnotations().get(0).getAnnotationType());
    assertEquals(new TypeName("java.lang", "String"), withoutAnnotations(result));
  }

  @Test
  void recognizesCollectionInterfaces() {
    assertInstanceOf(
        org.javahelpers.codegen.model.type.TypeNameList.class,
        TypeNameParser.parse("java.util.List<String>"));
    assertInstanceOf(
        org.javahelpers.codegen.model.type.TypeNameSet.class,
        TypeNameParser.parse("java.util.Set<String>"));
    assertInstanceOf(
        org.javahelpers.codegen.model.type.TypeNameMap.class,
        TypeNameParser.parse("java.util.Map<String, Integer>"));
  }

  @Test
  void recognizesCollectionImplementations() {
    TypeName result = TypeNameParser.parse("java.util.LinkedList<String>");
    assertInstanceOf(org.javahelpers.codegen.model.type.TypeNameList.class, result);
    assertEquals(new TypeName("java.util", "LinkedList"), ((TypeNameGeneric) result).getRawType());
    assertInstanceOf(
        org.javahelpers.codegen.model.type.TypeNameSet.class,
        TypeNameParser.parse("java.util.HashSet<String>"));
    assertInstanceOf(
        org.javahelpers.codegen.model.type.TypeNameMap.class,
        TypeNameParser.parse("java.util.HashMap<String, Integer>"));
  }

  @Test
  void keepsUnrelatedTypesAsPlainGeneric() {
    TypeName result = TypeNameParser.parse("java.util.Optional<String>");
    assertInstanceOf(TypeNameGeneric.class, result);
    assertEquals(
        TypeNameGeneric.class, result.getClass(), "Optional must stay a plain TypeNameGeneric");
  }

  @Test
  void resolvesWellKnownBareTypes() {
    assertEquals(new TypeName("java.lang", "String"), TypeNameParser.parse("String"));
    assertEquals(new TypeName("java.util", "Optional"), TypeNameParser.parse("Optional"));
    assertEquals(new TypeName("java.util", "LinkedList"), TypeNameParser.parse("LinkedList"));
    // unknown bare names stay package-less classes
    assertEquals(new TypeName("", "MyCustomType"), TypeNameParser.parse("MyCustomType"));
  }

  @Test
  void typeNameParseDelegatesToParser() {
    assertEquals(
        TypeNameParser.parse("java.util.List<String>"), TypeName.parse("java.util.List<String>"));
  }

  @Test
  void toleratesWhitespace() {
    assertEquals(
        org.javahelpers.codegen.model.type.TypeNameList.of(new TypeName("java.lang", "String")),
        TypeNameParser.parse("java.util.List< String >"));
  }

  @Test
  void rejectsInvalidInput() {
    assertThrows(IllegalArgumentException.class, () -> TypeNameParser.parse("java.util.List<>"));
    assertThrows(IllegalArgumentException.class, () -> TypeNameParser.parse("java.util.List<"));
    assertThrows(IllegalArgumentException.class, () -> TypeNameParser.parse(""));
    assertThrows(
        IllegalArgumentException.class, () -> TypeNameParser.parse("java.util.List extra"));
  }

  private static TypeName withoutAnnotations(TypeName type) {
    type.getAnnotations().clear();
    return type;
  }
}

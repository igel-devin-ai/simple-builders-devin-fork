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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Unit tests for {@link TypeName}. */
class TypeNameTest {

  @Test
  void ofMapsPrimitiveClasses() {
    assertEquals(TypeNamePrimitive.VOID, TypeName.of(void.class));
    assertEquals(TypeNamePrimitive.BOOLEAN, TypeName.of(boolean.class));
    assertEquals(TypeNamePrimitive.BYTE, TypeName.of(byte.class));
    assertEquals(TypeNamePrimitive.SHORT, TypeName.of(short.class));
    assertEquals(TypeNamePrimitive.INT, TypeName.of(int.class));
    assertEquals(TypeNamePrimitive.LONG, TypeName.of(long.class));
    assertEquals(TypeNamePrimitive.CHAR, TypeName.of(char.class));
    assertEquals(TypeNamePrimitive.FLOAT, TypeName.of(float.class));
    assertEquals(TypeNamePrimitive.DOUBLE, TypeName.of(double.class));
  }

  @Test
  void ofMapsDefaultPackageClass() throws ClassNotFoundException {
    TypeName result = TypeName.of(Class.forName("DefaultPackageType"));

    assertEquals("", result.getPackageName());
    assertEquals("DefaultPackageType", result.getSimpleName());
    assertEquals("DefaultPackageType", result.getFullQualifiedName());
  }

  @Test
  void primitiveClassHelpersUsePrimitiveTypeNames() {
    assertEquals(
        TypeNamePrimitive.INT,
        org.javahelpers.codegen.model.core.ClassFieldDtoBuilder.create()
            .fieldName("count")
            .fieldType(int.class)
            .build()
            .getFieldType());
  }

  @Test
  void hasWildcardArgumentsDefaultsToFalse() {
    assertFalse(TypeName.of(String.class).hasWildcardArguments());
  }

  @Test
  void hasWildcardArgumentsChecksImmediateGenericArguments() {
    TypeName unbounded = new TypeNameGeneric(TypeName.of(List.class), new TypeNameWildcard());
    TypeName upperBounded =
        new TypeNameGeneric(
            TypeName.of(List.class), TypeNameWildcard.extendsBound(TypeName.of(Number.class)));
    TypeName lowerBounded =
        new TypeNameGeneric(
            TypeName.of(List.class), TypeNameWildcard.superBound(TypeName.of(Integer.class)));
    TypeName concrete = new TypeNameGeneric(List.class, String.class);
    TypeName empty = new TypeNameGeneric(TypeName.of(List.class), List.of());
    TypeName nested = new TypeNameGeneric(TypeName.of(List.class), unbounded);

    assertTrue(unbounded.hasWildcardArguments());
    assertTrue(upperBounded.hasWildcardArguments());
    assertTrue(lowerBounded.hasWildcardArguments());
    assertFalse(concrete.hasWildcardArguments());
    assertFalse(empty.hasWildcardArguments());
    assertFalse(nested.hasWildcardArguments());
  }

  @Test
  void is_qualifiedName_matchesExactClass() {
    assertTrue(new TypeName("java.lang", "String").is(String.class));
    assertTrue(new TypeName("java.util", "Optional").is(java.util.Optional.class));
  }

  @Test
  void is_qualifiedName_rejectsOtherPackageOrClass() {
    assertFalse(new TypeName("com.example", "String").is(String.class));
    assertFalse(new TypeName("java.lang", "Integer").is(String.class));
  }

  @Test
  void is_emptyPackage_doesNotMatchPackagedClass() {
    assertFalse(new TypeName("", "String").is(String.class));
  }

  @Test
  void is_arrayType_doesNotMatchElementClass() {
    assertFalse(new TypeNameArray("java.lang", "String").is(String.class));
    assertFalse(new TypeNameArray("", "String").is(String.class));
  }

  @Test
  void is_genericType_matchesRawClass() {
    TypeNameGeneric optionalOfString =
        new TypeNameGeneric("java.util", "Optional", List.of(new TypeName("java.lang", "String")));
    assertTrue(optionalOfString.is(java.util.Optional.class));
    assertFalse(optionalOfString.is(String.class));
  }

  @Test
  void isAnyOf_matchesAnyListedClass() {
    TypeName longType = new TypeName("java.lang", "Long");
    assertTrue(longType.isAnyOf(Integer.class, Long.class, Float.class, Double.class));
    assertFalse(longType.isAnyOf(Integer.class, Float.class));
    assertFalse(new TypeName("java.lang", "String").isAnyOf(Integer.class, Long.class));
  }

  @Test
  void nestedType_exposesEnclosingTypeAndQualifiedName() {
    TypeNameNested inner = new TypeNameNested(new TypeName("test", "Outer"), "Inner");

    assertEquals("test.Outer.Inner", inner.getRawQualifiedName());
    assertEquals("test.Outer.Inner", inner.getFullQualifiedName());
    assertTrue(inner.isNestedType());
    assertFalse(new TypeName("test", "Plain").isNestedType());
  }

  @Test
  void nestedType_rawQualifiedNameErasesOwnerAndMemberArguments() {
    TypeName owner =
        new TypeNameGeneric(
            new TypeName("other", "Outer"),
            TypeNameWildcard.extendsBound(TypeName.of(Number.class)));
    TypeName inner =
        new TypeNameGeneric(new TypeNameNested(owner, "Inner"), TypeName.of(String.class));
    assertEquals(
        """
        other.Outer.Inner""",
        inner.getRawQualifiedName());
    assertEquals(
        """
        other.Outer.Inner.Deep""",
        new TypeNameNested(inner, "Deep").getRawQualifiedName());
    assertEquals(
        """
        other.Outer<? extends java.lang.Number>.Inner<java.lang.String>""",
        inner.getFullQualifiedName());
    assertEquals(
        """
        other.Outer.Inner[][]""",
        new TypeNameArray(new TypeNameArray(inner)).getRawQualifiedName());
  }

  @Test
  void nestedType_supportsArbitraryDepth() {
    TypeNameNested middle = new TypeNameNested(new TypeName("test", "Outer"), "Middle");
    TypeNameNested deep = new TypeNameNested(middle, "Inner");

    assertEquals("test.Outer.Middle.Inner", deep.getRawQualifiedName());
    assertEquals("test.Outer.Middle.Inner", deep.getFullQualifiedName());
    assertEquals("test.Outer.Middle", deep.getEnclosingType().getRawQualifiedName());
  }

  @Test
  void nestedType_preservesParameterizedOwnersInRendering() {
    TypeName outer = new TypeNameGeneric(new TypeName("test", "Outer"), TypeName.of(String.class));
    TypeNameNested inner = new TypeNameNested(outer, "Inner");
    TypeName genericInner = new TypeNameGeneric(inner, TypeName.of(Integer.class));
    assertEquals("test.Outer.Inner", inner.getRawQualifiedName());
    assertEquals("test.Outer<java.lang.String>.Inner", inner.getFullQualifiedName());
    assertEquals("Outer<String>.Inner", inner.getSimpleNameWithGenerics());
    assertEquals("test.Outer.Inner", genericInner.getRawQualifiedName());
    assertEquals(
        "test.Outer<java.lang.String>.Inner<java.lang.Integer>",
        genericInner.getFullQualifiedName());
    assertEquals("Outer<String>.Inner<Integer>", genericInner.getSimpleNameWithGenerics());
    assertEquals(
        "test.Outer<java.lang.String>.Inner<java.lang.Integer>.Deep",
        new TypeNameNested(genericInner, "Deep").getFullQualifiedName());
  }

  @Test
  void genericType_preservesNestedFlag() {
    TypeNameNested pair = new TypeNameNested(new TypeName("test", "Outer"), "Pair");
    TypeNameGeneric pairOfString =
        new TypeNameGeneric(pair, List.of(new TypeName("java.lang", "String")));

    assertTrue(pairOfString.isNestedType());
    assertEquals("test.Outer.Pair", pairOfString.getRawType().getFullQualifiedName());
  }

  @Test
  void of_factoriesMatchConstructorResults() {
    TypeName string = TypeName.of(String.class);

    assertEquals(
        new TypeNameList(TypeName.of(List.class), List.of(string), string),
        TypeNameList.of(string));
    assertEquals(TypeNameList.of(string), TypeNameList.of(String.class));

    TypeNameSet expectedSet =
        new TypeNameSet(TypeName.of(java.util.Set.class), List.of(string), string);
    assertEquals(expectedSet, TypeNameSet.of(string));
    assertEquals(TypeNameSet.of(string), TypeNameSet.of(String.class));

    TypeName integer = TypeName.of(Integer.class);
    TypeNameMap expectedMap =
        new TypeNameMap(
            TypeName.of(java.util.Map.class), List.of(string, integer), string, integer);
    assertEquals(expectedMap, TypeNameMap.of(string, integer));
    assertEquals(TypeNameMap.of(string, integer), TypeNameMap.of(String.class, Integer.class));

    assertEquals(new TypeNameArray(string), TypeNameArray.of(string));
    assertEquals(TypeNameArray.of(string), TypeNameArray.of(String.class));

    assertEquals(new TypeNameGeneric(string, integer), TypeNameGeneric.of(string, integer));
    assertEquals(
        TypeNameGeneric.of(string, integer), TypeNameGeneric.of(String.class, Integer.class));
  }

  @Test
  void typeName_rejectsDottedClassNames() {
    IllegalArgumentException exception =
        assertThrows(IllegalArgumentException.class, () -> new TypeName("alpha", "Outer.Inner"));
    assertTrue(exception.getMessage().contains("Outer.Inner"));
  }

  @Test
  void typeNameNested_rejectsDottedSimpleNames() {
    TypeName enclosing = new TypeName("alpha", "Outer");
    assertThrows(IllegalArgumentException.class, () -> new TypeNameNested(enclosing, "Inner.Deep"));
  }

  @Test
  void simpleNames_neverContainDots() {
    TypeNameNested inner = new TypeNameNested(new TypeName("alpha", "Outer"), "Inner");
    assertEquals("Inner", inner.getSimpleName());
    assertFalse(inner.getSimpleName().contains("."));
    assertEquals("alpha.Outer.Inner", inner.getRawQualifiedName());

    TypeNameGeneric genericInner = new TypeNameGeneric(inner, TypeName.of(String.class));
    assertFalse(genericInner.getSimpleName().contains("."));
    assertEquals("alpha.Outer.Inner", genericInner.getRawQualifiedName());

    TypeNameArray arrayOfInner = new TypeNameArray(inner);
    assertFalse(arrayOfInner.getSimpleName().contains("."));
    assertEquals("alpha.Outer.Inner[]", arrayOfInner.getRawQualifiedName());

    TypeNameNested deep = new TypeNameNested(genericInner, "Deep");
    assertFalse(deep.getSimpleName().contains("."));
    assertEquals("Deep", deep.getSimpleName());
  }

  /**
   * Guards type identity checks against comparing simple names only.
   *
   * <p>A nested type such as {@code java.util.Outer.List} has the simple name {@code List} and the
   * package {@code java.util}, but it is not {@code java.util.List}. Collection, map and
   * platform-type recognition must therefore compare the raw qualified name. This test passes with
   * the former {@code getClassName()} comparison and fails if that is replaced by a {@code
   * getSimpleName()} comparison.
   */
  @Test
  void qualifiedIdentityDistinguishesNestedCollectionNames() {
    TypeName element = TypeName.of(String.class);
    TypeName nestedList = new TypeNameNested(new TypeName("java.util", "Outer"), "List");
    TypeName nestedSet = new TypeNameNested(new TypeName("java.util", "Outer"), "Set");
    TypeName nestedMap = new TypeNameNested(new TypeName("java.util", "Outer"), "Map");
    assertTrue(new TypeNameList(nestedList, List.of(element), element).isConcreteImplementation());
    assertTrue(new TypeNameSet(nestedSet, List.of(element), element).isConcreteImplementation());
    assertTrue(
        new TypeNameMap(nestedMap, List.of(element, element), element, element)
            .isConcreteImplementation());
    assertFalse(TypeNameList.of(element).isConcreteImplementation());
    assertFalse(TypeNameSet.of(element).isConcreteImplementation());
    assertFalse(TypeNameMap.of(element, element).isConcreteImplementation());
    assertFalse(new TypeNameNested(new TypeName("java.lang", "Outer"), "String").is(String.class));
  }

  @Test
  void reflectionFactoryPreservesNestedAndArrayStructure() {
    TypeName entry = TypeName.of(java.util.Map.Entry.class);
    assertEquals("Entry", entry.getSimpleName());
    assertEquals("java.util.Map.Entry", entry.getRawQualifiedName());
    assertInstanceOf(TypeNameNested.class, entry);
    TypeName array = TypeName.of(java.util.Map.Entry[].class);
    assertInstanceOf(TypeNameArray.class, array);
    assertEquals("java.util.Map.Entry[]", array.getRawQualifiedName());
  }
}

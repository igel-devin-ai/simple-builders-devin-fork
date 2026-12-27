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

package org.javahelpers.simple.builders.processor.generators.util;

import static org.javahelpers.simple.builders.processor.generators.util.MethodGeneratorUtil.builderBackedExampleResolver;

import java.util.Optional;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.NestingKind;
import javax.lang.model.element.TypeElement;
import org.javahelpers.codegen.analysis.JavaLangAnalyser;
import org.javahelpers.codegen.model.method.CodeTemplateDto;
import org.javahelpers.codegen.model.type.TypeNameMap;
import org.javahelpers.codegen.util.JavadocExampleValues;
import org.javahelpers.simple.builders.processor.processing.BuilderProcessingContext;

/** Shared applicability and Javadoc-example support for flat map entry generators. */
public final class MapGeneratorUtil {

  public static final String KEY_PARAMETER_NAME = "key";

  private MapGeneratorUtil() {}

  /**
   * Returns whether the declared map type can be instantiated for copy-on-write entry addition.
   *
   * @param mapType parameterized map type
   * @param context processing context
   * @return true for map interfaces and safely instantiable concrete implementations
   */
  public static boolean canInstantiateMap(TypeNameMap mapType, BuilderProcessingContext context) {
    if (!mapType.isConcreteImplementation()) {
      return true;
    }
    TypeElement typeElement = context.getTypeElement(mapType.getRawType().getFullQualifiedName());
    return typeElement != null
        && typeElement.getKind().isClass()
        && !typeElement.getModifiers().contains(Modifier.ABSTRACT)
        && (typeElement.getNestingKind() != NestingKind.MEMBER
            || typeElement.getModifiers().contains(Modifier.STATIC))
        && JavaLangAnalyser.hasEmptyConstructor(typeElement, context);
  }

  /**
   * Resolves a Javadoc example value for a map key. String keys use the role-based {@code "key"}
   * example instead of repeating the field name.
   *
   * @param mapType parameterized map type
   * @param originalFieldName original field name in the DTO
   * @param context processing context
   * @return example source text, empty when no suitable example is known
   */
  public static Optional<String> getMapKeyExample(
      TypeNameMap mapType,
      String originalFieldName,
      BuilderProcessingContext context,
      CodeTemplateDto template) {
    if (mapType.getKeyType().is(String.class)) {
      return Optional.of("\"key\"");
    }
    return JavadocExampleValues.getExampleValue(
        mapType.getKeyType(),
        originalFieldName,
        builderBackedExampleResolver(context::resolveBuilderType, template::typeReference),
        template::typeReference);
  }
}

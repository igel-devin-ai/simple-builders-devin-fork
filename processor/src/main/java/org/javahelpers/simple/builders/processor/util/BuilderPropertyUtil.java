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
package org.javahelpers.simple.builders.processor.util;

import java.util.Optional;
import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import org.apache.commons.lang3.StringUtils;
import org.javahelpers.codegen.analysis.JavaLangAnalyser;
import org.javahelpers.simple.builders.core.annotations.BuilderProperty;

/** Shared reading of {@link BuilderProperty} property bindings on accessor methods. */
public final class BuilderPropertyUtil {

  private BuilderPropertyUtil() {}

  /**
   * Returns the property name explicitly defined by {@link BuilderProperty} on the element, or
   * empty when the annotation is absent or carries a blank value (blank falls back to automatic
   * name detection).
   *
   * @param element element to inspect
   * @return property name defined by annotation
   */
  public static Optional<String> propertyNameByAnnotation(Element element) {
    return Optional.ofNullable(element.getAnnotation(BuilderProperty.class))
        .map(BuilderProperty::value)
        .filter(StringUtils::isNotBlank);
  }

  /**
   * Returns the effective property name of an accessor method: the name defined by {@link
   * BuilderProperty} when present, otherwise the name derived from the method name by JavaBeans
   * conventions.
   *
   * @param method accessor method to inspect
   * @return effective property name
   */
  public static String propertyNameByMethod(ExecutableElement method) {
    return propertyNameByAnnotation(method)
        .orElseGet(() -> JavaLangAnalyser.propertyNameFromAccessor(method));
  }
}

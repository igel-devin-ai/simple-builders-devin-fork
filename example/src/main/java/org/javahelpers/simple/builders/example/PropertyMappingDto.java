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
package org.javahelpers.simple.builders.example;

import org.javahelpers.simple.builders.core.annotations.BuilderProperty;
import org.javahelpers.simple.builders.core.annotations.SimpleBuilder;

/**
 * Example for property mapping defined by {@link BuilderProperty}: accessors whose names do not
 * follow JavaBeans conventions are bound to builder properties by annotation, so copies keep
 * their values.
 */
@SimpleBuilder
public class PropertyMappingDto implements PropertyMappingDtoBuilder.With {

  private final String parameterTypeName;
  private String complexName;

  public PropertyMappingDto(String parameterTypeName) {
    this.parameterTypeName = parameterTypeName;
  }

  /** Bound to the constructor property although the getter name differs. */
  @BuilderProperty("parameterTypeName")
  public String getParameterType() {
    return parameterTypeName;
  }

  /** Bound to property "name" although the setter name derives "complexName". */
  @BuilderProperty("name")
  public void setComplexName(String complexName) {
    this.complexName = complexName;
  }

  /** Bound to property "name" although the getter name derives nothing usable. */
  @BuilderProperty("name")
  public String readName() {
    return complexName;
  }
}

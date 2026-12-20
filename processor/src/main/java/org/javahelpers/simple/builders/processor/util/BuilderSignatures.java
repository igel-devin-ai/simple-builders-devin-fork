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

import java.util.Map;
import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.codegen.util.JavaSignatures;
import org.javahelpers.simple.builders.processor.model.method.BuilderMethodDto;

/** Calculates Java source-level method signatures for builder method DTOs. */
public final class BuilderSignatures {

  private BuilderSignatures() {}

  /**
   * Returns the signature of a builder method using type erasure for its declared type variables.
   *
   * @param method builder method model
   * @return method signature
   */
  public static String methodSignature(BuilderMethodDto method) {
    return methodSignature(method, Map.of());
  }

  /**
   * Returns the signature of a builder method using type erasure for owner and method type
   * variables.
   *
   * @param method builder method model
   * @param ownerTypeVariableUpperBounds upper bounds of type variables declared by the owner
   * @return method signature
   */
  public static String methodSignature(
      BuilderMethodDto method, Map<String, TypeName> ownerTypeVariableUpperBounds) {
    return JavaSignatures.methodSignature(
        method.getMethodName(),
        method.getParameters(),
        method.getGenericParameters(),
        ownerTypeVariableUpperBounds);
  }
}

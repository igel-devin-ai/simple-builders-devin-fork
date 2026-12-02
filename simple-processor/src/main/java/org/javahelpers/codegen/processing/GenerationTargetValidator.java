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

package org.javahelpers.codegen.processing;

import org.apache.commons.lang3.StringUtils;
import org.javahelpers.codegen.CodeGenerationException;
import org.javahelpers.codegen.model.core.GenerationTargetClassDto;
import org.javahelpers.codegen.model.method.MethodDto;
import org.javahelpers.codegen.model.method.MethodParameterDto;
import org.javahelpers.codegen.model.type.NestedTypeDto;

/** Validates generation-target DTOs before a backend-specific generator is invoked. */
public final class GenerationTargetValidator {

  private GenerationTargetValidator() {}

  /**
   * Validates a generation target.
   *
   * @param target target class definition
   * @throws CodeGenerationException if the target is invalid
   */
  public static void validate(GenerationTargetClassDto target) throws CodeGenerationException {
    for (var constructor : target.getConstructors()) {
      validateParameters(target, constructor.getParameters(), "constructor");
    }
    for (MethodDto method : target.getMethods()) {
      validateMethod(target, method);
    }
    for (NestedTypeDto nestedType : target.getNestedTypes()) {
      for (MethodDto method : nestedType.getMethods()) {
        validateMethod(target, method);
      }
    }
  }

  private static void validateMethod(GenerationTargetClassDto target, MethodDto method)
      throws CodeGenerationException {
    validateParameters(target, method.getParameters(), "method '" + method.getMethodName() + "'");
  }

  private static void validateParameters(
      GenerationTargetClassDto target, Iterable<MethodParameterDto> parameters, String owner)
      throws CodeGenerationException {
    for (MethodParameterDto parameter : parameters) {
      if (StringUtils.isBlank(parameter.getParameterName())) {
        throw new CodeGenerationException(
            "Unnamed parameter in " + owner + " of " + target.getTypeName().getFullQualifiedName());
      }
    }
  }
}

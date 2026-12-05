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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.javahelpers.codegen.CodeGenerationException;
import org.javahelpers.codegen.model.core.GenerationTargetClassDtoBuilder;
import org.javahelpers.codegen.model.method.MethodDto;
import org.javahelpers.codegen.model.method.MethodParameterDto;
import org.javahelpers.codegen.model.type.TypeName;
import org.junit.jupiter.api.Test;

/** Tests for backend-independent generation-target validation. */
class GenerationTargetValidatorTest {

  /** Blank method parameter names are rejected before backend generation. */
  @Test
  void blankMethodParameterFails() {
    MethodDto method = new MethodDto();
    method.setMethodName("run");
    method.addParameter(unnamedParameter());

    CodeGenerationException thrown =
        assertThrows(
            CodeGenerationException.class,
            () ->
                GenerationTargetValidator.validate(
                    GenerationTargetClassDtoBuilder.create()
                        .typeName("com.example", "Target")
                        .method(method)
                        .build()));

    assertEquals("Unnamed parameter in method 'run' of com.example.Target", thrown.getMessage());
  }

  /** Blank constructor parameter names are rejected before backend generation. */
  @Test
  void blankConstructorParameterFails() {
    CodeGenerationException thrown =
        assertThrows(
            CodeGenerationException.class,
            () ->
                GenerationTargetValidator.validate(
                    GenerationTargetClassDtoBuilder.create()
                        .typeName("com.example", "Target")
                        .constructor(c -> c.parameter(unnamedParameter()))
                        .build()));

    assertEquals("Unnamed parameter in constructor of com.example.Target", thrown.getMessage());
  }

  private static MethodParameterDto unnamedParameter() {
    MethodParameterDto parameter = new MethodParameterDto();
    parameter.setParameterTypeName(TypeName.of(String.class));
    parameter.setParameterName(" ");
    return parameter;
  }
}

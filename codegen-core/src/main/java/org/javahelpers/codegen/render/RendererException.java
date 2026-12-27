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

package org.javahelpers.codegen.render;

/** Failure to render a codegen model element into Java source text. */
public class RendererException extends RuntimeException {

  /**
   * Creates an exception wrapping the causing exception.
   *
   * @param cause causing exception
   */
  public RendererException(Throwable cause) {
    super(cause.getMessage(), cause);
  }

  /**
   * Creates an exception with a formatted message.
   *
   * @param message message format
   * @param args message arguments
   */
  public RendererException(String message, Object... args) {
    super(String.format(message, args));
  }

  /**
   * Creates an exception with a formatted message and cause.
   *
   * @param cause causing exception
   * @param message message format
   * @param args message arguments
   */
  public RendererException(Throwable cause, String message, Object... args) {
    super(String.format(message, args), cause);
  }
}

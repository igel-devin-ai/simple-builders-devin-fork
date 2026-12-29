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

package org.javahelpers.codegen;

/**
 * Generation-wide option keys shared by all backends, resolved processor-wide ({@code
 * <prefix>.<key>}) with backend-scoped ({@code <prefix>.<backend>.<key>}) override.
 */
public final class CodegenOptions {

  /**
   * Compiler option key for automatic import creation. Defaults to {@code true}; when set to {@code
   * false}, only imports declared explicitly on the compilation unit are emitted and all other type
   * and static member references render qualified. Intended as an escape hatch when automatic
   * import creation misbehaves, not as a primary configuration.
   */
  public static final String AUTO_IMPORTS_KEY = "autoImports";

  private CodegenOptions() {}

  /**
   * Whether automatic import creation is enabled.
   *
   * @param options backend options view to read
   * @return true unless explicitly set to {@code false}
   */
  public static boolean autoImportsEnabled(BackendOptions options) {
    return options
        .get(AUTO_IMPORTS_KEY)
        .map(value -> !"false".equalsIgnoreCase(value))
        .orElse(true);
  }
}

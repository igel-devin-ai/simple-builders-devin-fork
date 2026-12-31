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
 * Generation-wide settings shared by all backends, resolved processor-wide ({@code <prefix>.<key>})
 * with backend-scoped ({@code <prefix>.<backend>.<key>}) override.
 *
 * @param autoImports whether type usages become import candidates automatically. When false, only
 *     imports declared explicitly on the compilation unit are emitted and every other type or
 *     static member reference renders qualified — the escape hatch when automatic import creation
 *     misbehaves, not a primary configuration
 */
public record GenerationSettings(boolean autoImports) {

  /** Compiler option key for automatic import creation. */
  public static final String AUTO_IMPORTS_KEY = "autoImports";

  /** The default settings: automatic import creation enabled. */
  public static final GenerationSettings DEFAULT = new GenerationSettings(true);

  /**
   * Parses generation settings from a backend options view.
   *
   * @param options options view to read
   * @return the configured settings, or defaults for absent keys
   */
  public static GenerationSettings parse(BackendOptions options) {
    boolean autoImports =
        options.get(AUTO_IMPORTS_KEY).map(value -> !"false".equalsIgnoreCase(value)).orElse(true);
    return new GenerationSettings(autoImports);
  }
}

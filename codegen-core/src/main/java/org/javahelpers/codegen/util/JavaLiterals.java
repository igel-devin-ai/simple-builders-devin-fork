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

package org.javahelpers.codegen.util;

/**
 * Java string-literal escaping shared by all backends: turns an unquoted string value into the
 * escaped, quoted Java literal ({@code hello} → {@code "hello"}). Central so that every backend
 * renders {@code ValueExpression.Kind.STRING} identically instead of each re-implementing escapes.
 */
public final class JavaLiterals {

  private JavaLiterals() {}

  /**
   * Escapes and quotes a string value as a Java string literal.
   *
   * @param value unquoted string value
   * @return quoted Java literal, e.g. {@code "hello"} for input {@code hello}
   */
  public static String quote(String value) {
    StringBuilder result = new StringBuilder("\"");
    for (int i = 0; i < value.length(); i++) {
      char c = value.charAt(i);
      switch (c) {
        // backslash itself must be escaped, otherwise it would start a new escape sequence
        case '\\' -> result.append("\\\\");
        // double quote would terminate the string literal
        case '\"' -> result.append("\\\"");
        // backspace
        case '\b' -> result.append("\\b");
        // form feed
        case '\f' -> result.append("\\f");
        // newline would terminate the string literal in a single-line source
        case '\n' -> result.append("\\n");
        // carriage return
        case '\r' -> result.append("\\r");
        // tab is escaped for predictable formatting of the generated source
        case '\t' -> result.append("\\t");
        default -> {
          if (c < 0x20) {
            // remaining control characters have no shorthand escape: use unicode escape
            result.append("\\u%04x".formatted((int) c));
          } else {
            result.append(c);
          }
        }
      }
    }
    return result.append('\"').toString();
  }
}

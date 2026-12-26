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

import javax.lang.model.element.Element;
import org.javahelpers.codegen.logging.ProcessingLogger;

/** Test-scoped logger discarding all messages. */
public class NoopProcessingLogger implements ProcessingLogger {

  /** Shared instance since the logger carries no state. */
  public static final NoopProcessingLogger INSTANCE = new NoopProcessingLogger();

  @Override
  public void error(String format, Object... args) {}

  @Override
  public void error(Element e, String format, Object... args) {}

  @Override
  public void info(String message) {}

  @Override
  public void info(String format, Object... args) {}

  @Override
  public void debug(String message) {}

  @Override
  public void debug(String format, Object... args) {}

  @Override
  public void warning(String format, Object... args) {}

  @Override
  public void warning(Element e, String format, Object... args) {}

  @Override
  public void debugStartOperation(String formatClosingMessage, Object... args) {}

  @Override
  public void debugEndOperation() {}

  @Override
  public void debugEndOperation(String formatClosingMessage, Object... args) {}

  @Override
  public void resetIndentation() {}

  @Override
  public int getCurrentIndentationLevel() {
    return 0;
  }
}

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
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY RECORD, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package org.javahelpers.codegen.model.core;

import org.javahelpers.codegen.model.type.TypeKind;

/**
 * Builder for a generation target of kind {@link TypeKind#RECORD}, exposing the helper functions
 * specific to this kind in addition to the common ones. Note: chained methods of the base builder
 * return the base type — kind-specific helpers should be used before or after the common chain or
 * in consumer style.
 */
public class GenerationTargetRecordDtoBuilder extends GenerationTargetClassDtoBuilder {

  /**
   * Creates a builder with kind preset to {@link TypeKind#RECORD}.
   *
   * @return builder with kind preset
   */
  public static GenerationTargetRecordDtoBuilder create() {
    GenerationTargetRecordDtoBuilder builder = new GenerationTargetRecordDtoBuilder();
    builder.kind(TypeKind.RECORD);
    return builder;
  }

  /**
   * Adds a record component as a field — the fields of a record are its components (JLS 8.10),
   * rendered in the record header.
   *
   * @param componentConsumer consumer configuring the component field
   * @return current instance of builder
   */
  public GenerationTargetRecordDtoBuilder recordComponent(
      java.util.function.Consumer<ClassFieldDtoBuilder> componentConsumer) {
    classField(componentConsumer);
    return this;
  }
}

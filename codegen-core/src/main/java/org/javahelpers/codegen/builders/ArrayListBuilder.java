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

package org.javahelpers.codegen.builders;

import java.util.ArrayList;
import java.util.List;

/**
 * Generic Builder for Lists. Helperclass for being able to provide functional interfaces in
 * extending lists. Using ArrayLists inside.
 *
 * <p><b>Origin:</b> copied from {@code
 * org.javahelpers.simple.builders.core.builders.ArrayListBuilder} of simple-builders-core so that
 * codegen-core does not depend on the builders runtime module. The DTO builders committed in this
 * module must work without forcing a simple-builders-core dependency onto codegen users.
 *
 * <p>The example builds independent alternatives so each overload keeps its own result. Each chain
 * retains its result rather than overwriting an earlier choice.
 *
 * <h4>Example:</h4>
 *
 * <pre>{@code
 * List<String> result =
 *     new ArrayListBuilder<String>()
 *         .build();
 * List<String> alternative1 =
 *     new ArrayListBuilder<String>()
 *         .add("Ada Lovelace")
 *         .build();
 * List<String> alternative2 =
 *     new ArrayListBuilder<String>()
 *         .addAll(List.of("Ada Lovelace"))
 *         .build();
 * List<String> copy =
 *     new ArrayListBuilder<>(result)
 *         .build();
 * }</pre>
 *
 * @param <T> the type of elements in the targeting list
 */
public class ArrayListBuilder<T> {
  private final List<T> mList = new ArrayList<>();

  /**
   * Creates an empty ArrayListBuilder.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * List<String> result =
   *     new ArrayListBuilder<String>()
   *         .build();
   * }</pre>
   */
  public ArrayListBuilder() {}

  /**
   * Creates an ArrayListBuilder initialized with the elements from the given list.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * List<String> result =
   *     new ArrayListBuilder<>(List.of("Ada Lovelace"))
   *         .build();
   * }</pre>
   *
   * @param initialList list to initialize from
   */
  public ArrayListBuilder(List<T> initialList) {
    if (initialList != null) {
      mList.addAll(initialList);
    }
  }

  /**
   * Appends the element to the end of the internal list. Calling add-function on inner ArrayList
   * field.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * List<String> result =
   *     new ArrayListBuilder<String>()
   *         .add("Ada Lovelace")
   *         .build();
   * }</pre>
   *
   * @param element Element to be appended
   * @return current instance of ArrayListBuilder for using in stream-notation
   */
  public ArrayListBuilder<T> add(T element) {
    mList.add(element);
    return this;
  }

  /**
   * Appends a list of elements to the end of the internal list. Calling addAll-function on inner
   * ArrayList field.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * List<String> result =
   *     new ArrayListBuilder<String>()
   *         .addAll(List.of("Ada Lovelace"))
   *         .build();
   * }</pre>
   *
   * @param elements list of Elements to be appended
   * @return current instance of ArrayListBuilder for using in stream-notation
   */
  public ArrayListBuilder<T> addAll(List<T> elements) {
    mList.addAll(elements);
    return this;
  }

  /**
   * Builds a new list based on the elements appended by the other functions.
   *
   * <h4>Example:</h4>
   *
   * <pre>{@code
   * List<String> result =
   *     new ArrayListBuilder<String>()
   *         .build();
   * }</pre>
   *
   * @return new ArrayList holding all elements which have been added before
   */
  public List<T> build() {
    return new ArrayList<>(mList);
  }
}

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

import java.util.LinkedHashSet;
import java.util.Set;
import org.javahelpers.codegen.model.imports.ImportStatement;
import org.javahelpers.codegen.model.imports.RegularImport;
import org.javahelpers.codegen.model.imports.StaticImport;

/**
 * Import statements split by the four binding kinds java distinguishes: exact static, star static,
 * exact regular and star regular. Shared classification of {@link ImportCollector} (candidate
 * accumulation during collection) and {@link ImportResolution} (lookup indexing at construction),
 * so the kind decision exists exactly once.
 */
record ImportCategories(
    Set<StaticImport> exactStaticImports,
    Set<StaticImport> starStaticImports,
    Set<RegularImport> exactRegularImports,
    Set<RegularImport> starRegularImports) {

  static ImportCategories empty() {
    return new ImportCategories(
        new LinkedHashSet<>(), new LinkedHashSet<>(), new LinkedHashSet<>(), new LinkedHashSet<>());
  }

  /** Splits the imports by kind, iterating them in sorted order. */
  static ImportCategories split(Set<ImportStatement> imports) {
    ImportCategories categories = empty();
    ImportCollector.sortImports(imports).forEach(statement -> add(categories, statement));
    return categories;
  }

  static void add(ImportCategories categories, ImportStatement statement) {
    if (statement instanceof StaticImport staticImport) {
      if (staticImport.isExact()) {
        categories.exactStaticImports().add(staticImport);
      } else {
        categories.starStaticImports().add(staticImport);
      }
    } else if (statement instanceof RegularImport regularImport) {
      if (regularImport.isWildcard()) {
        categories.starRegularImports().add(regularImport);
      } else {
        categories.exactRegularImports().add(regularImport);
      }
    }
  }

  Set<RegularImport> allRegularImports() {
    Set<RegularImport> all = new LinkedHashSet<>(exactRegularImports);
    all.addAll(starRegularImports);
    return all;
  }
}

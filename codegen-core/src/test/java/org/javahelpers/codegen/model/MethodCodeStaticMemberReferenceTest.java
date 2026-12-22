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

package org.javahelpers.codegen.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.javahelpers.codegen.model.method.CodeTemplateDto;
import org.javahelpers.codegen.model.method.MethodCodeStaticMemberReference;
import org.javahelpers.codegen.model.method.MethodCodeTypePlaceholder;
import org.javahelpers.codegen.model.type.TypeName;
import org.junit.jupiter.api.Test;

class MethodCodeStaticMemberReferenceTest {

  @Test
  void equalityIncludesMemberOwnerAndLabel() {
    TypeName owner = new TypeName("example", "Factory");
    MethodCodeStaticMemberReference reference =
        new MethodCodeStaticMemberReference("value", owner, "create");
    MethodCodeStaticMemberReference equal =
        new MethodCodeStaticMemberReference("value", owner, "create");

    assertEquals(reference, reference);
    assertEquals(reference, equal);
    assertEquals(reference.hashCode(), equal.hashCode());
    assertNotEquals(reference, new MethodCodeStaticMemberReference("value", owner, "other"));
    assertNotEquals(reference, new MethodCodeStaticMemberReference("other", owner, "create"));
    assertNotEquals(
        reference,
        new MethodCodeStaticMemberReference("value", new TypeName("other", "Factory"), "create"));
    assertNotEquals(reference, new MethodCodeTypePlaceholder("value", owner));
    assertNotEquals(reference, null);
  }

  @Test
  void registrationPreservesMemberAndOwnerImport() {
    TypeName owner = new TypeName("example", "Factory");
    CodeTemplateDto code = new CodeTemplateDto();
    code.addArgument("value", owner, "create");

    MethodCodeStaticMemberReference reference =
        assertInstanceOf(MethodCodeStaticMemberReference.class, code.getCodeArguments().get(0));
    assertEquals("value", reference.getLabel());
    assertEquals(owner, reference.getValue());
    assertEquals("create", reference.getMemberName());
    assertEquals(1, code.getCodeBlockImports().size());
    assertEquals(
        "example.Factory", code.getCodeBlockImports().iterator().next().getFullyQualifiedName());
  }

  @Test
  void rejectsMissingOwnerOrMember() {
    assertThrows(
        NullPointerException.class,
        () -> new MethodCodeStaticMemberReference("value", null, "create"));
    assertThrows(
        NullPointerException.class,
        () -> new MethodCodeStaticMemberReference("value", TypeName.of(String.class), null));
  }
}

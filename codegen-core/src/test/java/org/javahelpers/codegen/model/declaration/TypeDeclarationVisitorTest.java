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

package org.javahelpers.codegen.model.declaration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

class TypeDeclarationVisitorTest {
  @TestFactory
  Stream<DynamicTest> dispatchesEachDeclarationToItsVisitMethod() {
    TypeDeclarationVisitor<String> visitor =
        new TypeDeclarationVisitor<>() {
          @Override
          public String visitClass(ClassDeclarationDto declaration) {
            return "Class";
          }

          @Override
          public String visitInterface(InterfaceDeclarationDto declaration) {
            return "Interface";
          }

          @Override
          public String visitEnum(EnumDeclarationDto declaration) {
            return "Enum";
          }

          @Override
          public String visitRecord(RecordDeclarationDto declaration) {
            return "Record";
          }

          @Override
          public String visitAnnotationType(AnnotationTypeDeclarationDto declaration) {
            return "AnnotationType";
          }
        };
    return Stream.of(
            new ClassDeclarationDto(),
            new InterfaceDeclarationDto(),
            new EnumDeclarationDto(),
            new RecordDeclarationDto(),
            new AnnotationTypeDeclarationDto())
        .map(
            declaration ->
                DynamicTest.dynamicTest(
                    declaration.getClass().getSimpleName(),
                    () ->
                        assertEquals(
                            declaration.getClass().getSimpleName().replace("DeclarationDto", ""),
                            declaration.accept(visitor))));
  }
}

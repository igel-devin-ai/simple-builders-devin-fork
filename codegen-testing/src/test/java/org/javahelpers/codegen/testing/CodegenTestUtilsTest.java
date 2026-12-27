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

package org.javahelpers.codegen.testing;

import static com.google.testing.compile.CompilationSubject.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.testing.compile.Compilation;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.tools.JavaFileObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Unit tests for {@link CodegenTestUtils} — the compile-testing helpers themselves. */
class CodegenTestUtilsTest {

  @Test
  void forSource_derivesQualifiedNameFromSource() {
    JavaFileObject file =
        CodegenTestUtils.forSource(
            """
            package test.sub;
            public record Item(String value) {}
            """);

    // compile-testing names in-memory files after the derived qualified name
    assertTrue(file.getName().endsWith("Item.java"));
    assertTrue(file.getName().contains("test/sub"));
  }

  @Test
  void forSource_derivesNameWithTabsAndMixedWhitespace() {
    JavaFileObject file = CodegenTestUtils.forSource("package test;\npublic\tclass\tTabbed {}\n");
    assertTrue(file.getName().endsWith("Tabbed.java"));
  }

  @Test
  void forSource_derivesFirstDeclarationWithMultipleTypes() {
    JavaFileObject file =
        CodegenTestUtils.forSource("package test;\nclass First {}\nclass Second {}\n");
    assertTrue(file.getName().endsWith("First.java"));
  }

  @Test
  void forSource_derivesAnnotationTypeDeclaration() {
    JavaFileObject file =
        CodegenTestUtils.forSource("package test;\npublic @interface Marker {}\n");
    assertTrue(file.getName().endsWith("Marker.java"));
  }

  @Test
  void forSource_ignoresTypeKeywordInComment() {
    JavaFileObject file =
        CodegenTestUtils.forSource("package test;\n// class Fake {}\nclass Real {}\n");
    assertTrue(file.getName().endsWith("Real.java"));
  }

  @Test
  void forSource_rejectsSourceWithoutTypeDeclaration() {
    assertThrows(
        IllegalArgumentException.class,
        () -> CodegenTestUtils.forSource("package test;\n// no type here\n"));
  }

  @Test
  void createMockAnnotation_producesCompilableAnnotation() {
    JavaFileObject annotation =
        CodegenTestUtils.createMockAnnotation(
            "test.anno", "Marker", "ElementType.FIELD", "String value();");

    Compilation compilation =
        CodegenTestUtils.createCompiler()
            .compile(
                annotation,
                CodegenTestUtils.forSource(
                    """
                    package test;
                    public class Dto {
                      @test.anno.Marker("x")
                      private String field;
                    }
                    """));

    assertThat(compilation).succeeded();
  }

  @Test
  void loadResourceAsString_resolvesRelativeToAnchorPackage() {
    String content =
        CodegenTestUtils.loadResourceAsString(
            CodegenTestUtilsTest.class, "CodegenTestUtilsTest.resource.txt");

    assertEquals("resource content line 1\nresource content line 2\n", content);
  }

  @Test
  void loadResourceAsString_resolvesAbsoluteClasspathPath() {
    String content =
        CodegenTestUtils.loadResourceAsString(
            CodegenTestUtilsTest.class,
            "/org/javahelpers/codegen/testing/CodegenTestUtilsTest.resource.txt");

    assertEquals("resource content line 1\nresource content line 2\n", content);
  }

  @Test
  void loadResourceAsString_notFoundExceptionNamesResolvedPath() {
    IllegalStateException ex =
        assertThrows(
            IllegalStateException.class,
            () ->
                CodegenTestUtils.loadResourceAsString(
                    CodegenTestUtilsTest.class, "Missing.resource.txt"));

    assertTrue(ex.getMessage().contains("/org/javahelpers/codegen/testing/Missing.resource.txt"));
  }

  @Test
  void writeResourceAsString_writesFileLoadableAgain(@TempDir Path tempDir) throws Exception {
    CodegenTestUtils.writeResourceAsString(
        CodegenTestUtilsTest.class, "CodegenTestUtilsTest.write.txt", "written content\n", tempDir);

    Path written =
        tempDir.resolve("org/javahelpers/codegen/testing/CodegenTestUtilsTest.write.txt");
    assertTrue(Files.exists(written));
    assertEquals("written content\n", Files.readString(written));
  }

  @Test
  void writeResourceAsString_ioFailureIsUncheckedIOException(@TempDir Path tempDir)
      throws Exception {
    // a target root that is a file, not a directory, makes the write fail deterministically
    Path rootAsFile = tempDir.resolve("not-a-directory");
    Files.writeString(rootAsFile, "occupied");

    UncheckedIOException ex =
        assertThrows(
            UncheckedIOException.class,
            () ->
                CodegenTestUtils.writeResourceAsString(
                    CodegenTestUtilsTest.class, "never-existing.txt", "content", rootAsFile));

    assertTrue(ex.getMessage().contains("Failed to write resource"));
  }

  @Test
  void loadGeneratedSource_readsEmittedFile() {
    Compilation compilation =
        CodegenTestUtils.probe(
            (roundEnv, env) -> emitGeneratedSource(env),
            CodegenTestUtils.forSource("package test;\npublic class Dto {}\n"));

    assertThat(compilation).succeeded();
    assertEquals(
        "package test;\npublic class Generated {}\n",
        CodegenTestUtils.loadGeneratedSource(compilation, "Generated"));
  }

  @Test
  void loadGeneratedSource_failsForMissingFile() {
    Compilation compilation =
        CodegenTestUtils.createCompiler()
            .compile(CodegenTestUtils.forSource("package test;\npublic class Dto {}\n"));

    assertThat(compilation).succeeded();
    assertThrows(
        AssertionError.class, () -> CodegenTestUtils.loadGeneratedSource(compilation, "Missing"));
  }

  @Test
  void assertNoWarningContaining_passesWithoutMatchingWarning() {
    final String warningMessage = "a warning";
    Compilation compilation =
        CodegenTestUtils.probe(
            (roundEnv, env) ->
                env.getMessager().printMessage(javax.tools.Diagnostic.Kind.WARNING, warningMessage),
            CodegenTestUtils.forSource("package test;\npublic class Dto {}\n"));

    assertThat(compilation).succeeded();
    CodegenTestUtils.assertNoWarningContaining(compilation, "never emitted");
    assertThrows(
        AssertionError.class,
        () -> CodegenTestUtils.assertNoWarningContaining(compilation, warningMessage));
  }

  @Test
  void readSource_readsForSourceContent() {
    JavaFileObject file = CodegenTestUtils.forSource("package test;\npublic class Dto {}\n");
    assertEquals("package test;\npublic class Dto {}\n", CodegenTestUtils.readSource(file));
  }

  @Test
  void printDiagnosticsAndSources_emitToLog() {
    Compilation compilation =
        CodegenTestUtils.probe(
            (roundEnv, env) -> emitGeneratedSource(env),
            CodegenTestUtils.forSource("package test;\npublic class Dto {}\n"));

    assertThat(compilation).succeeded();
    String captured;
    try (CapturingLogHandler handler =
        new CapturingLogHandler(
            java.util.logging.Logger.getLogger(CodegenTestUtils.class.getName()))) {
      CodegenTestUtils.printDiagnostics(compilation);
      CodegenTestUtils.printGeneratedSources(compilation);
      captured = handler.output();
    }
    assertTrue(captured.contains("Compilation Diagnostics"));
    assertTrue(captured.contains("Generated Source Files"));
    assertTrue(captured.contains("Generated.java"));
    assertTrue(captured.contains("public class Generated"));
  }

  /**
   * Writes one fixed generated source file so {@code loadGeneratedSource} has something to read.
   */
  private static void emitGeneratedSource(javax.annotation.processing.ProcessingEnvironment env) {
    try {
      var file = env.getFiler().createSourceFile("test.Generated");
      try (var writer = file.openWriter()) {
        writer.write("package test;\npublic class Generated {}\n");
      }
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }
}

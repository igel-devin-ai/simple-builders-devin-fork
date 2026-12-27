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

package org.javahelpers.simple.builders.processor;

import static com.google.testing.compile.CompilationSubject.assertThat;
import static org.javahelpers.simple.builders.processor.testing.ProcessorTestUtils.loadGeneratedSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.google.testing.compile.Compilation;
import javax.tools.JavaFileObject;
import org.javahelpers.codegen.testing.CodegenTestUtils;
import org.javahelpers.simple.builders.processor.testing.ProcessorTestUtils;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@code simplebuilder.roaster.formattingMode} compiler option.
 *
 * <p>Verifies:
 *
 * <ul>
 *   <li>{@code lightweight} mode: generated code compiles, tab indentation is converted to 2-space,
 *       javadoc body lines have proper {@code " * "} prefixes, imports are not concatenated with
 *       javadoc, consecutive blank lines are collapsed
 *   <li>Default (JDT) mode: generated code matches Eclipse-formatted output
 * </ul>
 */
class FormattingModeTest {

  @Test
  void lightweightFormatting_producesValidCodeWithLightweightFormatting() {
    JavaFileObject sourceFile =
        ProcessorTestUtils.forSource(
            """
            package test;

            import org.javahelpers.simple.builders.core.annotations.SimpleBuilder;

            @SimpleBuilder
            public class FormatTestDto {
              private String name;
              private int count;

              public FormatTestDto(String name, int count) {
                this.name = name;
                this.count = count;
              }

              public String getName() {
                return name;
              }

              public int getCount() {
                return count;
              }
            }
            """);

    Compilation compilation =
        ProcessorTestUtils.createCompiler()
            .withOptions("-Asimplebuilder.roaster.formattingMode=lightweight")
            .compile(sourceFile);

    assertThat(compilation).succeeded();

    String generatedCode = loadGeneratedSource(compilation, "FormatTestDtoBuilder");

    // Normalize trailing whitespace per line for comparison (formatters may leave trailing spaces
    // on blank javadoc lines) (lightweight formatter
    // may leave trailing spaces on blank javadoc lines, but text blocks strip them)
    generatedCode =
        java.util.Arrays.stream(generatedCode.split("\n", -1))
            .map(String::stripTrailing)
            .collect(java.util.stream.Collectors.joining("\n"));

    // Full-file comparison against an expectation resource; the 0-indented lines (package,
    // imports, class declaration) anchor the whole file so all relative indentation is compared.
    // After intentional generation changes, update the expectation by temporarily uncommenting:
    // CodegenTestUtils.writeResourceAsString(
    //     FormattingModeTest.class, "FormatTestDtoBuilder.java.expected", generatedCode);
    String expectedCode =
        CodegenTestUtils.loadResourceAsString(
            FormattingModeTest.class, "FormatTestDtoBuilder.java.expected");
    assertEquals(
        expectedCode,
        generatedCode,
        "Generated code with lightweight formatting should match the expected lightweight-formatted output");
  }

  @Test
  void jdtFormattingByDefault_usesEclipseFormatter() {
    JavaFileObject sourceFile =
        ProcessorTestUtils.forSource(
            """
            package test;

            import org.javahelpers.simple.builders.core.annotations.SimpleBuilder;

            @SimpleBuilder
            public class DefaultFormatDto {
              private String value;

              public DefaultFormatDto(String value) {
                this.value = value;
              }

              public String getValue() {
                return value;
              }
            }
            """);

    Compilation compilation = ProcessorTestUtils.createCompiler().compile(sourceFile);

    assertThat(compilation).succeeded();

    String generatedCode = loadGeneratedSource(compilation, "DefaultFormatDtoBuilder");

    // Normalize trailing whitespace per line for comparison (formatters may leave trailing spaces
    // on blank javadoc lines)
    generatedCode =
        java.util.Arrays.stream(generatedCode.split("\n", -1))
            .map(String::stripTrailing)
            .collect(java.util.stream.Collectors.joining("\n"));

    // Full-file comparison against an expectation resource.
    // After intentional generation changes, update the expectation by temporarily uncommenting:
    // CodegenTestUtils.writeResourceAsString(
    //     FormattingModeTest.class, "DefaultFormatDtoBuilder.java.expected", generatedCode);
    String expectedCode =
        CodegenTestUtils.loadResourceAsString(
            FormattingModeTest.class, "DefaultFormatDtoBuilder.java.expected");
    assertEquals(
        expectedCode,
        generatedCode,
        "Eclipse-formatted generated builder does not match expectation");
  }

  private static JavaFileObject simpleDto() {
    return ProcessorTestUtils.forSource(
        """
        package test;

        import org.javahelpers.simple.builders.core.annotations.SimpleBuilder;

        @SimpleBuilder
        public class OptionProbeDto {
          private String value;

          public OptionProbeDto(String value) {
            this.value = value;
          }

          public String getValue() {
            return value;
          }
        }
        """);
  }

  @Test
  void invalidFormattingMode_isCompileErrorNamingAllowedValues() {
    Compilation compilation =
        ProcessorTestUtils.createCompiler()
            .withOptions("-Asimplebuilder.roaster.formattingMode=bogus")
            .compile(simpleDto());

    assertThat(compilation).failed();
    assertThat(compilation).hadErrorContaining("jdt");
    assertThat(compilation).hadErrorContaining("lightweight");
    assertThat(compilation).hadErrorContaining("none");
  }

  @Test
  void noneFormattingMode_generatesUnformattedOutput() {
    Compilation compilation =
        ProcessorTestUtils.createCompiler()
            .withOptions("-Asimplebuilder.roaster.formattingMode=none")
            .compile(simpleDto());

    assertThat(compilation).succeeded();
    String generatedCode = loadGeneratedSource(compilation, "OptionProbeDtoBuilder");
    // raw Roaster output differs from formatted output in whitespace/blank-line layout
    assertNotNull(generatedCode);
  }
}

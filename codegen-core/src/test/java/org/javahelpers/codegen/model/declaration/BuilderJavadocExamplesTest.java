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

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringWriter;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BuilderJavadocExamplesTest {
  @TempDir Path output;

  @Test
  void everyBuilderExampleCompilesAgainstThePublicApi() throws Exception {
    Path model = Path.of("src/main/java/org/javahelpers/codegen/model");
    List<Path> builders = new ArrayList<>();
    try (var files = Files.list(model.resolve("declaration"))) {
      files.filter(p -> p.toString().endsWith("Builder.java")).forEach(builders::add);
    }
    builders.add(model.resolve("core/GenerationTargetDtoBuilder.java"));
    StringBuilder source =
        new StringBuilder(
            """
        import java.util.List;
        import java.util.Set;
        import org.javahelpers.codegen.enums.*;
        import org.javahelpers.codegen.model.annotation.*;
        import org.javahelpers.codegen.model.core.*;
        import org.javahelpers.codegen.model.declaration.*;
        import org.javahelpers.codegen.model.expression.*;
        import org.javahelpers.codegen.model.imports.*;
        import org.javahelpers.codegen.model.javadoc.*;
        import org.javahelpers.codegen.model.method.*;
        import org.javahelpers.codegen.model.type.*;
        class BuilderExamples {
        """);
    Pattern example =
        Pattern.compile("<pre>\\{@code\\s*\\n(.*?)\\n\\s*\\*\\s*}</pre>", Pattern.DOTALL);
    int count = 0;
    for (Path builder : builders) {
      var matches = example.matcher(Files.readString(builder));
      int fileExamples = 0;
      while (matches.find()) {
        String snippet = matches.group(1).replaceAll("(?m)^\\s*\\* ?", "");
        source
            .append("void example")
            .append(count++)
            .append("() {\n")
            .append(snippet)
            .append("\n}\n");
        fileExamples++;
      }
      assertTrue(fileExamples > 0, builder + " has no examples");
    }
    source.append("}");
    JavaFileObject input =
        new SimpleJavaFileObject(
            URI.create("string:///BuilderExamples.java"), JavaFileObject.Kind.SOURCE) {
          @Override
          public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return source;
          }
        };
    var compiler = ToolProvider.getSystemJavaCompiler();
    StringWriter diagnostics = new StringWriter();
    try (var manager = compiler.getStandardFileManager(null, null, null)) {
      assertTrue(
          compiler
              .getTask(
                  diagnostics,
                  manager,
                  null,
                  List.of(
                      "-proc:none",
                      "-classpath",
                      System.getProperty("java.class.path"),
                      "-d",
                      output.toString()),
                  null,
                  List.of(input))
              .call(),
          diagnostics::toString);
    }
  }
}

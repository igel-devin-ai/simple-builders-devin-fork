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
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.testing.compile.Compilation;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.tools.JavaFileObject;
import org.javahelpers.codegen.model.declaration.ClassDeclarationDto;
import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.codegen.model.type.TypeNameNested;
import org.javahelpers.codegen.processing.logging.MessagerProcessingLogger;
import org.javahelpers.codegen.roaster.RoasterCodeGenerator;
import org.javahelpers.codegen.roaster.RoasterFormattingMode;
import org.javahelpers.codegen.roaster.RoasterOptions;
import org.javahelpers.codegen.roaster.RoasterSourceFormatter;
import org.javahelpers.codegen.testing.CodegenTestUtils;
import org.javahelpers.codegen.testing.ProbeProcessor;
import org.javahelpers.codegen.testing.ProcessorAsserts;
import org.javahelpers.codegen.testing.TestingGenerationEnvironment;
import org.javahelpers.simple.builders.processor.generators.integration.JacksonModuleGenerator;
import org.javahelpers.simple.builders.processor.model.core.BuilderConfiguration;
import org.javahelpers.simple.builders.processor.model.core.BuilderDefinitionDto;
import org.javahelpers.simple.builders.processor.testing.ProcessorTestUtils;
import org.junit.jupiter.api.Test;

class JacksonModuleTest {

  @Test
  void generateJacksonModule_WhenEnabled_ShouldGenerateModuleClass() {
    // Given
    JavaFileObject dto1 =
        ProcessorTestUtils.simpleBuilderClass(
            "test",
            "FirstDto",
            """
            private String name;
            public String getName() { return name; }
            public void setName(String name) { this.name = name; }
            """);

    JavaFileObject dto2 =
        ProcessorTestUtils.simpleBuilderClass(
            "test",
            "SecondDto",
            """
            private int age;
            public int getAge() { return age; }
            public void setAge(int age) { this.age = age; }
            """);

    // When
    Compilation compilation =
        ProcessorTestUtils.createCompiler()
            .withOptions(
                "-Asimplebuilder.generateJacksonModule=true",
                "-Asimplebuilder.usingJacksonDeserializerAnnotation=true")
            .compile(dto1, dto2);

    // Then
    assertThat(compilation).succeeded();

    // Check for generated module class
    // It should be in the same package as the first DTO ("test")
    String generatedModule =
        ProcessorTestUtils.loadGeneratedSource(compilation, "SimpleBuildersJacksonModule");

    ProcessorAsserts.assertContaining(
        generatedModule,
        "package test;",
        "public class SimpleBuildersJacksonModule extends SimpleModule",
        "setMixInAnnotation(FirstDto.class, FirstDtoMixin.class)",
        "setMixInAnnotation(SecondDto.class, SecondDtoMixin.class)",
        "@JsonDeserialize(builder = FirstDtoBuilder.class)",
        "@JsonDeserialize(builder = SecondDtoBuilder.class)");
  }

  @Test
  void generateJacksonModule_WhenDisabled_ShouldNotGenerateModuleClass() {
    // Given
    JavaFileObject dto =
        ProcessorTestUtils.simpleBuilderClass(
            "test",
            "ModuleDisabledDto",
            """
            private String name;
            public String getName() { return name; }
            public void setName(String name) { this.name = name; }
            """);

    // When
    Compilation compilation =
        ProcessorTestUtils.createCompiler()
            .withOptions("-Asimplebuilder.generateJacksonModule=false")
            .compile(dto);

    // Then
    assertThat(compilation).succeeded();

    // Verify file is NOT generated
    try {
      ProcessorTestUtils.loadGeneratedSource(compilation, "SimpleBuildersJacksonModule");
      throw new AssertionError("SimpleBuildersJacksonModule should not have been generated");
    } catch (AssertionError e) {
      // Expected
    }
  }

  @Test
  void nestedDtoMixinNamesAreLegalAndUnique() throws Exception {
    var library =
        ProcessorTestUtils.forSource(
            """
        package lib;
        public class Outer {
          public static class First { public static class Value {} }
          public static class Second { public static class Value {} }
        }
        """);
    var target =
        ProbeProcessor.probe(
            (round, environment) -> {
              var logger = MessagerProcessingLogger.create(environment);
              var generator = new JacksonModuleGenerator(environment, logger);
              var config =
                  BuilderConfiguration.builder()
                      .generateJacksonModule(true)
                      .usingJacksonDeserializerAnnotation(true)
                      .build();
              for (String owner : List.of("First", "Second")) {
                var definition = new BuilderDefinitionDto();
                definition.setConfiguration(config);
                definition.setBuilderTypeName(new TypeName("test", owner + "Builder"));
                definition.setBuildingTargetTypeName(
                    new TypeNameNested(
                        new TypeNameNested(new TypeName("lib", "Outer"), owner), "Value"));
                generator.addEntry(
                    definition, environment.getElementUtils().getTypeElement("lib.Outer"));
              }
              return generator.getModuleDefinitions().get(0);
            },
            library);
    var declaration = (ClassDeclarationDto) target.getDeclaration();
    var names =
        declaration.getNestedTypes().stream().map(t -> t.getName()).collect(Collectors.toSet());
    assertEquals(Set.of("ValueMixin", "ValueMixin2"), names);
    var environment = TestingGenerationEnvironment.create();
    new RoasterCodeGenerator(
            environment,
            new RoasterSourceFormatter(
                environment.getLogger(), new RoasterOptions(RoasterFormattingMode.NONE, null)))
        .generateClass(target);
    String generated = environment.generatedSource();
    assertThat(
            CodegenTestUtils.createCompiler()
                .compile(
                    library,
                    com.google.testing.compile.JavaFileObjects.forSourceString(
                        "test.SimpleBuildersJacksonModule", generated),
                    ProcessorTestUtils.forSource("package test;\npublic class FirstBuilder {}"),
                    ProcessorTestUtils.forSource("package test;\npublic class SecondBuilder {}")))
        .succeeded();
  }
}

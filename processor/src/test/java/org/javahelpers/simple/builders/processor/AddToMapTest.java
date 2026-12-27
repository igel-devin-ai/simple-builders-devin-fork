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

import static org.javahelpers.simple.builders.processor.testing.BuilderAsserts.assertGenerationSucceeded;
import static org.javahelpers.simple.builders.processor.testing.ProcessorTestUtils.compile;
import static org.javahelpers.simple.builders.processor.testing.ProcessorTestUtils.loadGeneratedSource;

import com.google.testing.compile.Compilation;
import javax.tools.JavaFileObject;
import org.javahelpers.codegen.testing.ProcessorAsserts;
import org.javahelpers.simple.builders.processor.testing.ProcessorTestUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Tests for addToFieldName helper methods that add single entries to Map fields. */
class AddToMapTest {

  @Test
  void addToMethod_generatedForMapField() {
    JavaFileObject dto =
        ProcessorTestUtils.simpleBuilderClass(
            "test",
            "ProjectDto",
            """
                private final java.util.Map<String, Integer> ratings;

                public ProjectDto(java.util.Map<String, Integer> ratings) {
                  this.ratings = ratings;
                }

                public java.util.Map<String, Integer> getRatings() {
                  return ratings;
                }
            """);

    Compilation compilation = compile(dto);
    String generatedCode = loadGeneratedSource(compilation, "ProjectDtoBuilder");
    assertGenerationSucceeded(compilation, "ProjectDtoBuilder", generatedCode);

    ProcessorAsserts.assertContaining(
        generatedCode,
        "public ProjectDtoBuilder addToRatings(String key, Integer value)",
        "newMap = new LinkedHashMap<>();",
        "newMap.putAll(this.ratings.value());",
        "newMap.put(key, value);",
        "this.ratings = changedValue(newMap);");
  }

  @Test
  void addToBuilderConsumer_generatedForBuilderBackedValue() {
    JavaFileObject taskDto =
        ProcessorTestUtils.simpleBuilderClass(
            "test",
            "TaskDto",
            """
                private final String title;

                public TaskDto(String title) {
                  this.title = title;
                }

                public String getTitle() {
                  return title;
                }
            """);
    JavaFileObject projectDto =
        ProcessorTestUtils.simpleBuilderClass(
            "test",
            "ProjectDto",
            """
                private final java.util.Map<String, TaskDto> tasks;

                public ProjectDto(java.util.Map<String, TaskDto> tasks) {
                  this.tasks = tasks;
                }

                public java.util.Map<String, TaskDto> getTasks() {
                  return tasks;
                }
            """);

    Compilation compilation = compile(taskDto, projectDto);
    String generatedCode = loadGeneratedSource(compilation, "ProjectDtoBuilder");
    assertGenerationSucceeded(compilation, "ProjectDtoBuilder", generatedCode);

    ProcessorAsserts.assertContaining(
        generatedCode,
        """
          /**
           * Adds a single entry to <code>tasks</code>, built by the provided value builder consumer.
           * <p>
           * Generated from parameter in constructor {@link ProjectDto#ProjectDto(Map) ProjectDto(Map<String, TaskDto> tasks)}
           *
           * <h4>Example:</h4>
           *
           * <pre>{@code
           * builder.addToTasks("key", value -> value);
           * }</pre>
           *
           * @param key the key with which the built value is associated
           * @param valueBuilderConsumer consumer configuring the value builder
           * @return current instance of builder
           */
          public ProjectDtoBuilder addToTasks(String key, Consumer<TaskDtoBuilder> valueBuilderConsumer) {
            TaskDtoBuilder valueBuilder = TaskDtoBuilder.create();
            valueBuilderConsumer.accept(valueBuilder);
            return addToTasks(key, valueBuilder.build());
          }
        """);
  }

  @Test
  void addToBuilderConsumer_usesCustomBuildMethod() {
    JavaFileObject task =
        ProcessorTestUtils.forSource(
            """
                package test;

                public class Task {
                }
            """);
    JavaFileObject taskBuilder =
        ProcessorTestUtils.forSource(
            """
                package test;

                public class TaskBuilder {
                  public static TaskBuilder create() {
                    return new TaskBuilder();
                  }

                  public Task finish() {
                    return new Task();
                  }
                }
            """);
    JavaFileObject projectDto =
        ProcessorTestUtils.simpleBuilderClass(
            "test",
            "ProjectDto",
            """
                private final java.util.Map<String, Task> tasks;

                public ProjectDto(java.util.Map<String, Task> tasks) {
                  this.tasks = tasks;
                }

                public java.util.Map<String, Task> getTasks() {
                  return tasks;
                }
            """);

    Compilation compilation = compile(task, taskBuilder, projectDto);
    String generatedCode = loadGeneratedSource(compilation, "ProjectDtoBuilder");
    assertGenerationSucceeded(compilation, "ProjectDtoBuilder", generatedCode);

    ProcessorAsserts.assertContaining(
        generatedCode,
        """
        public ProjectDtoBuilder addToTasks(String key, Consumer<TaskBuilder> valueBuilderConsumer) {
          TaskBuilder valueBuilder = TaskBuilder.create();
          valueBuilderConsumer.accept(valueBuilder);
          return addToTasks(key, valueBuilder.finish());
        }
        """);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "-Asimplebuilder.generateAddByBuilderToMapHelpers=DISABLED",
        "-Asimplebuilder.deactivateGenerationComponents=AddByBuilderToMapGenerator"
      })
  void addToBuilderConsumer_independentlyDeactivatable(String compilerOption) {
    JavaFileObject taskDto =
        ProcessorTestUtils.simpleBuilderClass(
            "test",
            "TaskDto",
            """
                private final String title;

                public TaskDto(String title) {
                  this.title = title;
                }

                public String getTitle() {
                  return title;
                }
            """);
    JavaFileObject projectDto =
        ProcessorTestUtils.simpleBuilderClass(
            "test",
            "ProjectDto",
            """
                private final java.util.Map<String, TaskDto> tasks;

                public ProjectDto(java.util.Map<String, TaskDto> tasks) {
                  this.tasks = tasks;
                }

                public java.util.Map<String, TaskDto> getTasks() {
                  return tasks;
                }
            """);

    Compilation compilation =
        ProcessorTestUtils.createCompiler()
            .withOptions(compilerOption)
            .compile(taskDto, projectDto);
    String generatedCode = loadGeneratedSource(compilation, "ProjectDtoBuilder");
    assertGenerationSucceeded(compilation, "ProjectDtoBuilder", generatedCode);

    ProcessorAsserts.assertContaining(
        generatedCode, "public ProjectDtoBuilder addToTasks(String key, TaskDto value)");
    ProcessorAsserts.assertNotContaining(generatedCode, "addToTasks(String key, Consumer<");
  }

  @Test
  void addToBuilderConsumer_notGeneratedWithoutValueBuilder() {
    JavaFileObject dto =
        ProcessorTestUtils.simpleBuilderClass(
            "test",
            "ProjectDto",
            """
                private final java.util.Map<String, String> metadata;

                public ProjectDto(java.util.Map<String, String> metadata) {
                  this.metadata = metadata;
                }

                public java.util.Map<String, String> getMetadata() {
                  return metadata;
                }
            """);

    Compilation compilation = compile(dto);
    String generatedCode = loadGeneratedSource(compilation, "ProjectDtoBuilder");
    assertGenerationSucceeded(compilation, "ProjectDtoBuilder", generatedCode);

    ProcessorAsserts.assertContaining(
        generatedCode, "public ProjectDtoBuilder addToMetadata(String key, String value)");
    ProcessorAsserts.assertNotContaining(generatedCode, "addToMetadata(String key, Consumer<");
  }

  @Test
  void addToBuilderConsumer_notGeneratedForFunctionalValueType() {
    JavaFileObject operation =
        ProcessorTestUtils.forSource(
            """
                package test;

                @FunctionalInterface
                public interface TaskOperation {
                  void execute();
                }
            """);
    JavaFileObject operationBuilder =
        ProcessorTestUtils.forSource(
            """
                package test;

                public class TaskOperationBuilder implements org.javahelpers.simple.builders.core.interfaces.IBuilderBase<TaskOperation> {
                  public static TaskOperationBuilder create() {
                    return new TaskOperationBuilder();
                  }

                  @Override
                  public TaskOperation build() {
                    return () -> {};
                  }
                }
            """);
    JavaFileObject dto =
        ProcessorTestUtils.simpleBuilderClass(
            "test",
            "ProjectDto",
            """
                private final java.util.Map<String, TaskOperation> operations;

                public ProjectDto(java.util.Map<String, TaskOperation> operations) {
                  this.operations = operations;
                }

                public java.util.Map<String, TaskOperation> getOperations() {
                  return operations;
                }
            """);

    Compilation compilation = compile(operation, operationBuilder, dto);
    String generatedCode = loadGeneratedSource(compilation, "ProjectDtoBuilder");
    assertGenerationSucceeded(compilation, "ProjectDtoBuilder", generatedCode);

    ProcessorAsserts.assertContaining(
        generatedCode, "public ProjectDtoBuilder addToOperations(String key, TaskOperation value)");
    ProcessorAsserts.assertNotContaining(generatedCode, "addToOperations(String key, Consumer<");
  }

  @Test
  void addToMethod_notGeneratedForRawOrWildcardMap() {
    JavaFileObject rawDto =
        ProcessorTestUtils.simpleBuilderClass(
            "test",
            "RawDto",
            """
                private final java.util.Map values;

                public RawDto(java.util.Map values) {
                  this.values = values;
                }

                public java.util.Map getValues() {
                  return values;
                }
            """);
    JavaFileObject wildcardDto =
        ProcessorTestUtils.simpleBuilderClass(
            "test",
            "WildcardDto",
            """
                private final java.util.Map<String, ?> values;

                public WildcardDto(java.util.Map<String, ?> values) {
                  this.values = values;
                }

                public java.util.Map<String, ?> getValues() {
                  return values;
                }
            """);

    Compilation compilation = compile(rawDto, wildcardDto);
    String rawGeneratedCode = loadGeneratedSource(compilation, "RawDtoBuilder");
    String wildcardGeneratedCode = loadGeneratedSource(compilation, "WildcardDtoBuilder");
    assertGenerationSucceeded(compilation, "RawDtoBuilder", rawGeneratedCode);
    assertGenerationSucceeded(compilation, "WildcardDtoBuilder", wildcardGeneratedCode);

    ProcessorAsserts.assertNotContaining(rawGeneratedCode, "addToValues(");
    ProcessorAsserts.assertNotContaining(wildcardGeneratedCode, "addToValues(");
  }

  @Test
  void addToMethod_notGeneratedForMapWithoutEmptyConstructor() {
    JavaFileObject dto =
        ProcessorTestUtils.simpleBuilderClass(
            "test",
            "ProjectDto",
            """
                public enum Key {
                  A
                }

                private final java.util.EnumMap<Key, String> values;

                public ProjectDto(java.util.EnumMap<Key, String> values) {
                  this.values = values;
                }

                public java.util.EnumMap<Key, String> getValues() {
                  return values;
                }
            """);

    Compilation compilation = compile(dto);
    String generatedCode = loadGeneratedSource(compilation, "ProjectDtoBuilder");
    assertGenerationSucceeded(compilation, "ProjectDtoBuilder", generatedCode);

    ProcessorAsserts.assertNotContaining(generatedCode, "addToValues(");
  }

  @Test
  void addToMethod_usesConcreteMapImplementation() {
    JavaFileObject dto =
        ProcessorTestUtils.simpleBuilderClass(
            "test",
            "ProjectDto",
            """
                private final java.util.HashMap<String, Integer> ratings;

                public ProjectDto(java.util.HashMap<String, Integer> ratings) {
                  this.ratings = ratings;
                }

                public java.util.HashMap<String, Integer> getRatings() {
                  return ratings;
                }
            """);

    Compilation compilation = compile(dto);
    String generatedCode = loadGeneratedSource(compilation, "ProjectDtoBuilder");
    assertGenerationSucceeded(compilation, "ProjectDtoBuilder", generatedCode);

    ProcessorAsserts.assertContaining(
        generatedCode,
        """
        public ProjectDtoBuilder addToRatings(String key, Integer value) {
          HashMap<String, Integer> newMap = new HashMap<>();
          if (this.ratings.isSet()) {
            newMap.putAll(this.ratings.value());
          }
          newMap.put(key, value);
          this.ratings = changedValue(newMap);
          return this;
        }
        """);
  }

  @Test
  void addToMethod_independentOfCollectionHelpers() {
    JavaFileObject dto =
        ProcessorTestUtils.simpleBuilderClass(
            "test",
            "ProjectDto",
            """
                private final java.util.Map<String, Integer> ratings;

                public ProjectDto(java.util.Map<String, Integer> ratings) {
                  this.ratings = ratings;
                }

                public java.util.Map<String, Integer> getRatings() {
                  return ratings;
                }
            """);

    Compilation compilation =
        ProcessorTestUtils.createCompiler()
            .withOptions("-Asimplebuilder.generateAddToCollectionHelpers=DISABLED")
            .compile(dto);
    String generatedCode = loadGeneratedSource(compilation, "ProjectDtoBuilder");
    assertGenerationSucceeded(compilation, "ProjectDtoBuilder", generatedCode);

    ProcessorAsserts.assertContaining(
        generatedCode, "public ProjectDtoBuilder addToRatings(String key, Integer value)");
  }

  @Test
  void addToMethod_notGeneratedWhenDisabled() {
    JavaFileObject dto =
        ProcessorTestUtils.simpleBuilderClass(
            "test",
            "ProjectDto",
            """
                private final java.util.Map<String, Integer> ratings;

                public ProjectDto(java.util.Map<String, Integer> ratings) {
                  this.ratings = ratings;
                }

                public java.util.Map<String, Integer> getRatings() {
                  return ratings;
                }
            """);

    Compilation compilation =
        ProcessorTestUtils.createCompiler()
            .withOptions("-Asimplebuilder.generateAddToMapHelpers=DISABLED")
            .compile(dto);
    String generatedCode = loadGeneratedSource(compilation, "ProjectDtoBuilder");
    assertGenerationSucceeded(compilation, "ProjectDtoBuilder", generatedCode);

    ProcessorAsserts.assertNotContaining(generatedCode, "addToRatings(");
  }

  @Test
  void customStringKeyDoesNotGetStringOnlyVarargsExample() {
    var key =
        ProcessorTestUtils.forSource(
            """
        package lib;
        public class String {}
        """);
    var dto =
        ProcessorTestUtils.forSource(
            """
        package test;
        @org.javahelpers.simple.builders.core.annotations.SimpleBuilder
        public class Dto {
          private java.util.Map<lib.String, Integer> values;
          public java.util.Map<lib.String, Integer> getValues() { return values; }
          public void setValues(java.util.Map<lib.String, Integer> values) { this.values = values; }
        }
        """);
    Compilation compilation = compile(dto, key);
    String generated = loadGeneratedSource(compilation, "DtoBuilder");
    assertGenerationSucceeded(compilation, "DtoBuilder", generated);
    ProcessorAsserts.assertNotContaining(generated, "Map.entry(\"key\"");
  }
}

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
import static org.javahelpers.simple.builders.processor.testing.ProcessorTestUtils.compile;
import static org.javahelpers.simple.builders.processor.testing.ProcessorTestUtils.loadGeneratedSource;

import com.google.testing.compile.Compilation;
import java.util.stream.Stream;
import javax.tools.JavaFileObject;
import org.javahelpers.codegen.testing.ProcessorAsserts;
import org.javahelpers.simple.builders.processor.testing.ProcessorTestUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** Explicit property mapping via {@code @BuilderProperty}. */
class BuilderPropertyTest {

  /** An annotated getter can use a different method name than the constructor property. */
  @Test
  void explicitGetterMappingIsCopied() {
    JavaFileObject source =
        ProcessorTestUtils.forSource(
            """
            package test;
            import org.javahelpers.simple.builders.core.annotations.BuilderProperty;
            import org.javahelpers.simple.builders.core.annotations.SimpleBuilder;
            @SimpleBuilder
            public class MappedDto {
              private final String parameterTypeName;
              public MappedDto(String parameterTypeName) { this.parameterTypeName = parameterTypeName; }
              @BuilderProperty("parameterTypeName")
              public String getParameterType() { return parameterTypeName; }
            }
            """);

    Compilation compilation = compile(source);

    assertThat(compilation).succeededWithoutWarnings();
    ProcessorAsserts.assertContaining(
        loadGeneratedSource(compilation, "MappedDtoBuilder"),
        """
        this.parameterTypeName = initialValue(instance.getParameterType());""");
  }

  /** An annotated setter may use a non-JavaBeans method name. */
  @Test
  void explicitSetterMappingCreatesProperty() {
    Compilation compilation =
        compile(
            ProcessorTestUtils.simpleBuilderClass(
                "test",
                "ExplicitSetterDto",
                """
                    private String value;
                    public String getValue() { return value; }
                    @org.javahelpers.simple.builders.core.annotations.BuilderProperty("value")
                    public void value(String value) { this.value = value; }
                """));

    assertThat(compilation).succeededWithoutWarnings();
    ProcessorAsserts.assertContaining(
        loadGeneratedSource(compilation, "ExplicitSetterDtoBuilder"),
        """
        public ExplicitSetterDtoBuilder value(String value)""");
  }

  /** A mapped getter with an incompatible shape is a compile error. */
  @Test
  void invalidExplicitGetterIsError() {
    Compilation compilation =
        compile(
            ProcessorTestUtils.simpleBuilderClass(
                "test",
                "InvalidMappedDto",
                """
                    private String value;
                    public String getValue() { return value; }
                    public void setValue(String value) { this.value = value; }
                    @org.javahelpers.simple.builders.core.annotations.BuilderProperty("value")
                    public int wrongValue() { return 1; }
                """));

    assertThat(compilation).failed();
    assertThat(compilation)
        .hadErrorContaining("Getter mapped to builder property 'value' returns int");
  }

  /** An explicit setter colliding with a conventional setter of the same property is an error. */
  @Test
  void explicitSetterCollidingWithConventionalSetterIsError() {
    Compilation compilation =
        compile(
            ProcessorTestUtils.simpleBuilderClass(
                "test",
                "CollidingSetterDto",
                """
                    private String name;
                    public void setName(String name) { this.name = name; }
                    @org.javahelpers.simple.builders.core.annotations.BuilderProperty("name")
                    public void write(String name) { this.name = name; }
                """));

    assertThat(compilation).failed();
    assertThat(compilation)
        .hadErrorContaining("Multiple setters are mapped to builder property 'name'");
  }

  /** A mapped getter without writable state produces a warning. */
  @Test
  void unmatchedExplicitGetterWarns() {
    Compilation compilation =
        compile(
            ProcessorTestUtils.simpleBuilderClass(
                "test",
                "UnmatchedMappedDto",
                """
                    @org.javahelpers.simple.builders.core.annotations.BuilderProperty("missing")
                    public String getMissing() { return ""; }
                """));

    assertThat(compilation).succeeded();
    assertThat(compilation).hadWarningContaining("no writable property with that name exists");
  }

  /** Explicitly bound setter and getter form the annotated property, and the copy uses the mapped getter. */
  @Test
  void boundSetterAndGetterFormAnnotatedPropertyCopiedViaMappedGetter() {
    JavaFileObject source =
        ProcessorTestUtils.forSource(
            """
            package test;
            import org.javahelpers.simple.builders.core.annotations.BuilderProperty;
            import org.javahelpers.simple.builders.core.annotations.SimpleBuilder;
            @SimpleBuilder
            public class BoundAccessorsDto {
              private String complexName;
              public String getComplexName() { return complexName; }
              @BuilderProperty("name")
              public void setComplexName(String complexName) { this.complexName = complexName; }
              @BuilderProperty("name")
              public String readName() { return complexName; }
            }
            """);

    Compilation compilation = compile(source);

    assertThat(compilation).succeeded();
    // the remapped setter leaves complexName getter-only from the processor's property view:
    // it cannot prove getComplexName and readName share the backing field, so the existing
    // uncopyable-property warning correctly fires for the leftover shape
    assertThat(compilation).hadWarningContaining("cannot copy 1 property: complexName");
    String generated = loadGeneratedSource(compilation, "BoundAccessorsDtoBuilder");
    // the builder property is the annotated name, not the setter-derived one
    ProcessorAsserts.assertContaining(
        generated,
        """
        public BoundAccessorsDtoBuilder name(String name)""",
        // the copy constructor initializes the property through the explicitly mapped getter
        """
        this.name = initialValue(instance.readName());""");
    ProcessorAsserts.assertNotContaining(
        generated,
        """
        public BoundAccessorsDtoBuilder complexName(String complexName)""");
  }

  /** Duplicate explicit setters for one property are a compile error. */
  @Test
  void duplicateExplicitSettersAreError() {
    Compilation compilation =
        compile(
            ProcessorTestUtils.simpleBuilderClass(
                "test",
                "DuplicateSetterDto",
                """
                    private String value;
                    @org.javahelpers.simple.builders.core.annotations.BuilderProperty("value")
                    public void first(String value) { this.value = value; }
                    @org.javahelpers.simple.builders.core.annotations.BuilderProperty("value")
                    public void second(String value) { this.value = value; }
                """));

    assertThat(compilation).failed();
    assertThat(compilation)
        .hadErrorContaining("Multiple setters are mapped to builder property 'value'");
  }

  /** An explicit setter for a constructor property warns because the constructor wins. */
  @Test
  void constructorPropertyWinsWithWarning() {
    JavaFileObject source =
        ProcessorTestUtils.forSource(
            """
            package test;
            import org.javahelpers.simple.builders.core.annotations.BuilderProperty;
            import org.javahelpers.simple.builders.core.annotations.SimpleBuilder;
            @SimpleBuilder
            public class ConstructorConflictDto {
              private final String value;
              public ConstructorConflictDto(String value) { this.value = value; }
              public String getValue() { return value; }
              @BuilderProperty("value")
              public void setValue(String value) { }
            }
            """);

    Compilation compilation = compile(source);

    assertThat(compilation).succeeded();
    assertThat(compilation).hadWarningContaining("the constructor parameter wins");
  }

  /** An annotated constructor parameter determines the builder-property name. */
  @Test
  void explicitConstructorParameterMapping() {
    JavaFileObject source =
        ProcessorTestUtils.forSource(
            """
            package test;
            import org.javahelpers.simple.builders.core.annotations.BuilderProperty;
            import org.javahelpers.simple.builders.core.annotations.SimpleBuilder;
            @SimpleBuilder
            public class MappedConstructorDto {
              private final String internal;
              public MappedConstructorDto(@BuilderProperty("value") String internal) { this.internal = internal; }
              @BuilderProperty("value")
              public String getInternal() { return internal; }
            }
            """);

    Compilation compilation = compile(source);

    assertThat(compilation).succeededWithoutWarnings();
    String generated = loadGeneratedSource(compilation, "MappedConstructorDtoBuilder");
    ProcessorAsserts.assertContaining(
        generated,
        """
        public MappedConstructorDtoBuilder value(String value)""",
        """
        this.value = initialValue(instance.getInternal());""",
        """
        new MappedConstructorDto(this.value.value())""");
  }

  /** A private explicit getter mapping is rejected: inaccessible from the builder package. */
  @Test
  void privateExplicitGetterMappingIsRejected() {
    Compilation compilation =
        compile(
            ProcessorTestUtils.forSource(
                """
                package test;
                import org.javahelpers.simple.builders.core.annotations.BuilderProperty;
                import org.javahelpers.simple.builders.core.annotations.SimpleBuilder;
                @SimpleBuilder
                public class PrivateGetterDto {
                  private final String value;
                  public PrivateGetterDto(String value) { this.value = value; }
                  @BuilderProperty("value")
                  private String getValue() { return value; }
                  public void setValue(String value) { }
                }
                """));

    assertThat(compilation).failed();
    assertThat(compilation).hadErrorContaining("not accessible from the builder package");
  }

  /** A protected explicit getter in another package is rejected as inaccessible. */
  @Test
  void crossPackageProtectedGetterMappingIsRejected() {
    Compilation compilation =
        compile(
            ProcessorTestUtils.forSource(
                """
                package base;
                import org.javahelpers.simple.builders.core.annotations.BuilderProperty;
                public class ProtectedBase {
                  @BuilderProperty("value")
                  protected String getValue() { return "x"; }
                }
                """),
            ProcessorTestUtils.forSource(
                """
                package test;
                import org.javahelpers.simple.builders.core.annotations.SimpleBuilder;
                @SimpleBuilder
                public class CrossPackageDto extends base.ProtectedBase {
                  private String value;
                  public void setValue(String value) { this.value = value; }
                }
                """));

    assertThat(compilation).failed();
    assertThat(compilation).hadErrorContaining("not accessible from the builder package");
  }

  @Test
  void constructorMappingTakesPriorityOverConventionalSetterMetadata() {
    Compilation compilation =
        compile(
            ProcessorTestUtils.forSource(
                """
        package test;
        import org.javahelpers.simple.builders.core.annotations.BuilderProperty;
        import org.javahelpers.simple.builders.core.annotations.SimpleBuilder;
        @SimpleBuilder
        public class RemappedConstructorDto {
          private final String value;
          public RemappedConstructorDto(String value) { this.value = value; }
          public String getValue() { return value; }
          @Deprecated @BuilderProperty("other") public void setValue(String other) {}
        }
        """));
    // the explicitly mapped write-only property 'other' cannot be copied and warns by design
    assertThat(compilation).succeeded();
    ProcessorAsserts.assertNotContaining(
        loadGeneratedSource(compilation, "RemappedConstructorDtoBuilder"),
        """
        @Deprecated
        public RemappedConstructorDtoBuilder value(String value)""");
  }

  @ParameterizedTest
  @MethodSource("blankMappings")
  void blankMappingFallsBackToAutomaticName(String mapping) {
    Compilation compilation =
        compile(
            ProcessorTestUtils.forSource(
                """
        package test;
        import org.javahelpers.simple.builders.core.annotations.BuilderProperty;
        import org.javahelpers.simple.builders.core.annotations.SimpleBuilder;
        @SimpleBuilder
        public class BlankMappingDto {
          public BlankMappingDto(@BuilderProperty("%s") String value) {}
          public String getValue() { return ""; }
        }
        """
                    .formatted(mapping)));
    assertThat(compilation).succeededWithoutWarnings();
    ProcessorAsserts.assertContaining(
        loadGeneratedSource(compilation, "BlankMappingDtoBuilder"),
        """
        public BlankMappingDtoBuilder value(String value)""");
  }

  private static Stream<String> blankMappings() {
    return Stream.of("", "   ");
  }
}

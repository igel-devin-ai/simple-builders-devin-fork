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

/** Property mapping defined by {@code @BuilderProperty} annotations. */
class BuilderPropertyTest {

  /** An annotated getter can use a different method name than the constructor property. */
  @Test
  void annotationDefinedGetterMappingIsCopied() {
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
        "this.parameterTypeName = initialValue(instance.getParameterType());");
  }

  /** An annotated setter may use a non-JavaBeans method name. */
  @Test
  void annotationDefinedSetterMappingCreatesProperty() {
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
        "public ExplicitSetterDtoBuilder value(String value)");
  }

  /** A getter defined by property annotation with an incompatible type is a compile error. */
  @Test
  void incompatibleTypeOfAnnotationDefinedGetterIsError() {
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

  /**
   * An annotation-defined setter colliding with a conventional setter of the same property is an
   * error.
   */
  @Test
  void annotationDefinedSetterCollidingWithConventionalSetterIsError() {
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

  /**
   * A conventional setter excluded with {@code @IgnoreInBuilder} leaves the annotation-defined
   * setter unambiguous, so the property is created without error.
   */
  @Test
  void ignoredConventionalSetterMakesAnnotationDefinedSetterUnambiguous() {
    Compilation compilation =
        compile(
            ProcessorTestUtils.simpleBuilderClass(
                "test",
                "IgnoredCollisionDto",
                """
                    private String name;
                    public String getName() { return name; }
                    @org.javahelpers.simple.builders.core.annotations.IgnoreInBuilder
                    public void setName(String name) { this.name = name; }
                    @org.javahelpers.simple.builders.core.annotations.BuilderProperty("name")
                    public void write(String name) { this.name = name; }
                """));

    assertThat(compilation).succeededWithoutWarnings();
    ProcessorAsserts.assertContaining(
        loadGeneratedSource(compilation, "IgnoredCollisionDtoBuilder"),
        "public IgnoredCollisionDtoBuilder name(String name)");
  }

  /** A getter defined by property annotation without writable state produces warnings. */
  @Test
  void unmatchedAnnotationDefinedGetterWarns() {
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
    // the mapping warning reports the unmatched annotation in full detail
    assertThat(compilation)
        .hadWarningContaining(
            "Getter is mapped to builder property 'missing', but no writable property with that"
                + " name exists");
    // the getter is also unmatched for copying, so the uncopyable warning fires as well
    assertThat(compilation).hadWarningContaining("cannot copy 1 property: missing");
  }

  /**
   * Annotation-bound setter and getter form the annotated property, and the copy uses the mapped
   * getter.
   */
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

    // no warning: the setter was remapped by annotation, so the getter-only leftover shape is
    // intentional accessor reorganization and does not raise the uncopyable warning
    assertThat(compilation).succeededWithoutWarnings();
    String generated = loadGeneratedSource(compilation, "BoundAccessorsDtoBuilder");
    // the builder property is the annotated name, not the setter-derived one
    ProcessorAsserts.assertContaining(
        generated,
        """
        public BoundAccessorsDtoBuilder name(String name) {
          this.name = changedValue(name);
          return this;
        }""",
        // the copy constructor initializes the property through the annotation-mapped getter
        """
        public BoundAccessorsDtoBuilder(BoundAccessorsDto instance) {
          this.name = initialValue(instance.readName());
        }""");
    ProcessorAsserts.assertNotContaining(
        generated, "public BoundAccessorsDtoBuilder complexName(String complexName)");
  }

  /** Duplicate annotation-defined getters for one property are a compile error. */
  @Test
  void duplicateAnnotationDefinedGettersAreError() {
    Compilation compilation =
        compile(
            ProcessorTestUtils.simpleBuilderClass(
                "test",
                "DuplicateGetterDto",
                """
                    private String value;
                    public String getValue() { return value; }
                    public void setValue(String value) { this.value = value; }
                    @org.javahelpers.simple.builders.core.annotations.BuilderProperty("value")
                    public String readValue() { return value; }
                    @org.javahelpers.simple.builders.core.annotations.BuilderProperty("value")
                    public String fetchValue() { return value; }
                """));

    assertThat(compilation).failed();
    assertThat(compilation)
        .hadErrorContaining("Multiple getters are mapped to builder property 'value'");
  }

  /** A misshaped annotation-defined method (neither setter nor getter shape) is a compile error. */
  @Test
  void misshapedAnnotationDefinedMethodIsError() {
    Compilation compilation =
        compile(
            ProcessorTestUtils.simpleBuilderClass(
                "test",
                "MisshapedDto",
                """
                    private String value;
                    public String getValue() { return value; }
                    public void setValue(String value) { this.value = value; }
                    @org.javahelpers.simple.builders.core.annotations.BuilderProperty("value")
                    public void writeValue(String value, int index) { this.value = value; }
                """));

    assertThat(compilation).failed();
    assertThat(compilation)
        .hadErrorContaining(
            "@BuilderProperty methods must be one-argument void setters or parameterless getters");
  }

  /** Duplicate annotation-defined setters for one property are a compile error. */
  @Test
  void duplicateAnnotationDefinedSettersAreError() {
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

  /** An annotation-defined setter for a constructor property warns because the constructor wins. */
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
    assertThat(compilation)
        .hadWarningContaining(
            "Setter is mapped to constructor property 'value'; the constructor parameter wins."
                + " Constructor selection can be modified with @SimpleBuilderConstructor or"
                + " @IgnoreInBuilder");
  }

  /** An annotated constructor parameter determines the builder-property name. */
  @Test
  void annotationDefinedConstructorParameterMapping() {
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
        public MappedConstructorDtoBuilder value(String value) {
          this.value = changedValue(value);
          return this;
        }""",
        """
        public MappedConstructorDtoBuilder(MappedConstructorDto instance) {
          this.value = initialValue(instance.getInternal());
        }""",
        """
        public MappedConstructorDto build() {
          MappedConstructorDto result = new MappedConstructorDto(this.value.value());
          return result;
        }""");
  }

  /**
   * A private getter mapping defined by annotation is rejected: inaccessible from the builder
   * package.
   */
  @Test
  void privateAnnotationDefinedGetterMappingIsRejected() {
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

  /** A protected annotation-defined getter in another package is rejected as inaccessible. */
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
    // the annotation-mapped write-only property 'other' cannot be copied and warns by design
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
        "public BlankMappingDtoBuilder value(String value)");
  }

  private static Stream<String> blankMappings() {
    return Stream.of("", "   ");
  }
}

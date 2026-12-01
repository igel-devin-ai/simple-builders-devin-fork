package org.javahelpers.simple.builders.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.simple.builders.processor.model.method.BuilderMethodDto;
import org.javahelpers.simple.builders.processor.model.method.BuilderMethodDtoBuilder;
import org.javahelpers.simple.builders.processor.model.type.BuilderNestedTypeDto;
import org.javahelpers.simple.builders.processor.model.type.BuilderNestedTypeDtoBuilder;
import org.junit.jupiter.api.Test;

/**
 * Tests for the generic-parameter helper variants added to {@link BuilderNestedTypeDtoBuilder} and
 * {@link BuilderMethodDtoBuilder}.
 */
class GenericParameterBuilderHelpersTest {

  @Test
  void nestedTypeBuilderSingularAndConsumerVariants() {
    BuilderNestedTypeDto result =
        BuilderNestedTypeDtoBuilder.create()
            .typeName("With")
            .genericParameter(g -> g.name("T"))
            .genericParameter("U")
            .build();
    assertEquals(2, result.getGenericParameters().size());
    assertEquals("T", result.getGenericParameters().get(0).getName());
    assertEquals("U", result.getGenericParameters().get(1).getName());
  }

  @Test
  void nestedTypeBuilderVarargsVariants() {
    BuilderNestedTypeDto result =
        BuilderNestedTypeDtoBuilder.create()
            .typeName("With")
            .genericParameters(g -> g.name("T"), g -> g.name("U"))
            .build();
    assertEquals(2, result.getGenericParameters().size());
  }

  @Test
  void nestedTypeBuilderFlattenedShortcuts() {
    BuilderNestedTypeDto result =
        BuilderNestedTypeDtoBuilder.create()
            .typeName("With")
            .genericParameter("T", TypeName.of(Number.class))
            .genericParameterWithUpperBound("U", Number.class)
            .build();
    assertEquals(2, result.getGenericParameters().size());
    assertEquals(1, result.getGenericParameters().get(0).getUpperBounds().size());
    assertEquals(1, result.getGenericParameters().get(1).getUpperBounds().size());
    assertTrue(
        result
            .getGenericParameters()
            .get(0)
            .getUpperBounds()
            .get(0)
            .getFullQualifiedName()
            .endsWith("Number"));
  }

  @Test
  void methodBuilderFlattenedShortcuts() {
    BuilderMethodDto result =
        BuilderMethodDtoBuilder.create()
            .methodName("create")
            .genericParameter("T")
            .genericParameter("U", TypeName.of(Number.class))
            .genericParameterWithUpperBound("V", Number.class)
            .build();
    assertEquals(3, result.getGenericParameters().size());
    assertTrue(result.getGenericParameters().get(0).getUpperBounds().isEmpty());
    assertEquals(1, result.getGenericParameters().get(1).getUpperBounds().size());
    assertEquals(1, result.getGenericParameters().get(2).getUpperBounds().size());
  }
}

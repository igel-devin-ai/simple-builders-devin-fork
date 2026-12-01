package org.javahelpers.codegen.model.type;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests for the generic-parameter helpers of {@link NestedTypeDtoBuilder}. */
class NestedTypeDtoBuilderTest {

  @Test
  void genericParameterSingularAddsElement() {
    GenericParameterDto param = GenericParameterDtoBuilder.create().name("T").build();
    NestedTypeDto result =
        NestedTypeDtoBuilder.create().typeName("With").genericParameter(param).build();
    assertEquals(1, result.getGenericParameters().size());
    assertEquals("T", result.getGenericParameters().get(0).getName());
  }

  @Test
  void genericParameterConsumerAddsElement() {
    NestedTypeDto result =
        NestedTypeDtoBuilder.create().typeName("With").genericParameter(g -> g.name("T")).build();
    assertEquals(1, result.getGenericParameters().size());
    assertEquals("T", result.getGenericParameters().get(0).getName());
  }

  @Test
  void genericParametersVarargsConsumerAddsAll() {
    NestedTypeDto result =
        NestedTypeDtoBuilder.create()
            .typeName("With")
            .genericParameters(g -> g.name("T"), g -> g.name("U"))
            .build();
    assertEquals(2, result.getGenericParameters().size());
  }

  @Test
  void genericParameterVarargsElementsAddsAll() {
    NestedTypeDto result =
        NestedTypeDtoBuilder.create()
            .typeName("With")
            .genericParameter(
                GenericParameterDtoBuilder.create().name("T").build(),
                GenericParameterDtoBuilder.create().name("U").build())
            .build();
    assertEquals(2, result.getGenericParameters().size());
  }

  @Test
  void genericParameterByNameAddsElement() {
    NestedTypeDto result =
        NestedTypeDtoBuilder.create().typeName("With").genericParameter("T").build();
    assertEquals("T", result.getGenericParameters().get(0).getName());
    assertTrue(result.getGenericParameters().get(0).getUpperBounds().isEmpty());
  }

  @Test
  void genericParameterByNameWithTypeNameBounds() {
    NestedTypeDto result =
        NestedTypeDtoBuilder.create()
            .typeName("With")
            .genericParameter("T", TypeName.of(Number.class))
            .build();
    assertEquals(1, result.getGenericParameters().get(0).getUpperBounds().size());
  }

  @Test
  void genericParameterWithUpperBoundClasses() {
    NestedTypeDto result =
        NestedTypeDtoBuilder.create()
            .typeName("With")
            .genericParameterWithUpperBound("T", Number.class)
            .build();
    assertEquals(1, result.getGenericParameters().get(0).getUpperBounds().size());
    assertEquals(
        "java.lang.Number",
        result.getGenericParameters().get(0).getUpperBounds().get(0).getFullQualifiedName());
  }

  @Test
  void genericParametersWholesaleListReplaces() {
    NestedTypeDto result =
        NestedTypeDtoBuilder.create()
            .typeName("With")
            .genericParameters(List.of(GenericParameterDtoBuilder.create().name("T").build()))
            .build();
    assertEquals(1, result.getGenericParameters().size());
  }

  @Test
  void genericParametersSupplierReplaces() {
    NestedTypeDto result =
        NestedTypeDtoBuilder.create()
            .typeName("With")
            .genericParameters(() -> List.of(GenericParameterDtoBuilder.create().name("T").build()))
            .build();
    assertEquals(1, result.getGenericParameters().size());
  }

  @Test
  void copyConstructorPreservesGenericParameters() {
    NestedTypeDto original =
        NestedTypeDtoBuilder.create().typeName("With").genericParameter("T").build();
    NestedTypeDto copy = new NestedTypeDtoBuilder(original).build();
    assertEquals(1, copy.getGenericParameters().size());
  }
}

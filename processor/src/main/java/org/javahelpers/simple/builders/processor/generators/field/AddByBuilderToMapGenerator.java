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

package org.javahelpers.simple.builders.processor.generators.field;

import static org.javahelpers.simple.builders.processor.generators.util.MapGeneratorUtil.KEY_PARAMETER_NAME;
import static org.javahelpers.simple.builders.processor.generators.util.MapGeneratorUtil.canInstantiateMap;
import static org.javahelpers.simple.builders.processor.generators.util.MapGeneratorUtil.getMapKeyExample;
import static org.javahelpers.simple.builders.processor.generators.util.MethodGeneratorUtil.getMethodAccessModifier;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.apache.commons.lang3.StringUtils;
import org.javahelpers.codegen.analysis.JavaLangAnalyser;
import org.javahelpers.codegen.model.javadoc.JavadocDtoBuilder;
import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.codegen.model.type.TypeNameGeneric;
import org.javahelpers.codegen.model.type.TypeNameMap;
import org.javahelpers.simple.builders.processor.generators.MethodGenerator;
import org.javahelpers.simple.builders.processor.generators.util.BuilderJavadocConstants;
import org.javahelpers.simple.builders.processor.model.core.BuilderFieldDto;
import org.javahelpers.simple.builders.processor.model.method.BuilderMethodDto;
import org.javahelpers.simple.builders.processor.model.method.BuilderMethodDtoBuilder;
import org.javahelpers.simple.builders.processor.model.type.ResolvedBuilder;
import org.javahelpers.simple.builders.processor.processing.BuilderProcessingContext;

/**
 * Generates addToFieldName overloads accepting consumers of value builders for Map fields.
 *
 * <p>The generated overload creates an empty value builder, passes it to the consumer, builds the
 * value, and delegates to the direct {@code addToFieldName(key, value)} helper. It is therefore
 * only generated when both {@code generateAddToMapHelpers} and {@code
 * generateAddByBuilderToMapHelpers} are enabled.
 *
 * <p>The overload is omitted when the value type has no usable builder or is itself a functional
 * interface, where a lambda would otherwise be ambiguous with the direct value overload.
 *
 * <h3>Example to demonstrate the generated method</h3>
 *
 * <pre>{@code
 * var result = SponsorRegistryDtoBuilder.builder()
 *     .addToSponsors("main", sponsor -> sponsor.name("ACME"))
 *     .build();
 * }</pre>
 */
public class AddByBuilderToMapGenerator implements MethodGenerator {

  private static final int PRIORITY = 30;

  @Override
  public int getPriority() {
    return PRIORITY;
  }

  @Override
  public boolean appliesTo(
      BuilderFieldDto field, TypeName dtoType, BuilderProcessingContext context) {
    // Key and value types become method parameter types, and wildcards are not legal parameter
    // types; adding to a ? extends / ? producer would not compile anyway.
    if (field.getFieldType().hasWildcardArguments()) {
      return false;
    }

    if (!context.getConfiguration().shouldGenerateAddToMapHelpers()
        || !context.getConfiguration().shouldGenerateAddByBuilderToMapHelpers()) {
      return false;
    }

    TypeName fieldType = field.getFieldType();
    return fieldType instanceof TypeNameMap mapType
        && mapType.isParameterized()
        && canInstantiateMap(mapType, context);
  }

  @Override
  public List<BuilderMethodDto> generateMethods(
      BuilderFieldDto field, TypeName builderType, BuilderProcessingContext context) {
    if (!(field.getFieldType() instanceof TypeNameMap mapType && mapType.isParameterized())) {
      return List.of();
    }

    String methodName = "addTo" + StringUtils.capitalize(field.getOriginalFieldName());
    return createAddToMapBuilderConsumerMethod(
            methodName, field.getOriginalFieldName(), mapType, builderType, context)
        .map(List::of)
        .orElseGet(List::of);
  }

  private Optional<BuilderMethodDto> createAddToMapBuilderConsumerMethod(
      String methodName,
      String originalFieldName,
      TypeNameMap mapType,
      TypeName builderType,
      BuilderProcessingContext context) {
    TypeName valueType = mapType.getValueType();
    if (JavaLangAnalyser.isFunctionalInterface(context.getTypeElement(valueType))) {
      return Optional.empty();
    }

    Optional<ResolvedBuilder> valueBuilder = context.resolveBuilderType(valueType);
    if (valueBuilder.isEmpty()) {
      return Optional.empty();
    }

    ResolvedBuilder resolvedBuilder = valueBuilder.get();
    TypeName valueBuilderType = resolvedBuilder.typeName();
    TypeName consumerType = new TypeNameGeneric(TypeName.of(Consumer.class), valueBuilderType);
    String parameterName = "valueBuilderConsumer";

    BuilderMethodDto methodDto =
        BuilderMethodDtoBuilder.create()
            .methodName(methodName)
            .returnType(builderType)
            .parameter(
                el -> el.parameterName(KEY_PARAMETER_NAME).parameterTypeName(mapType.getKeyType()))
            .parameter(el -> el.parameterName(parameterName).parameterTypeName(consumerType))
            .modifier(getMethodAccessModifier(context))
            .build();

    String emptyBuilder =
        resolvedBuilder.funcForEmptyBuilder().instantiationCode("$valueBuilderType:T", "");
    methodDto.setCode(
        """
        $valueBuilderType:T valueBuilder = %s;
        valueBuilderConsumer.accept(valueBuilder);
        return $methodName:N(key, valueBuilder.$buildMethod:N());
        """
            .formatted(emptyBuilder));
    methodDto.addArgument("valueBuilderType", valueBuilderType);
    methodDto.addArgument("methodName", methodName);
    methodDto.addArgument("buildMethod", resolvedBuilder.buildMethodName());
    methodDto.setPriority(BuilderMethodDto.PRIORITY_MEDIUM);

    methodDto.setJavadoc(
        JavadocDtoBuilder.create()
            .description(
                "Adds a single entry to <code>%s</code>, built by the provided value builder consumer.",
                originalFieldName)
            .param(KEY_PARAMETER_NAME, "the key with which the built value is associated")
            .param(parameterName, "consumer configuring the value builder")
            .returns(BuilderJavadocConstants.RETURN_BUILDER_INSTANCE)
            .build());

    addMapConsumerExampleChainFragment(methodDto, mapType, originalFieldName, context);
    return Optional.of(methodDto);
  }

  private void addMapConsumerExampleChainFragment(
      BuilderMethodDto methodDto,
      TypeNameMap mapType,
      String originalFieldName,
      BuilderProcessingContext context) {
    getMapKeyExample(mapType, originalFieldName, context, methodDto.getExampleTemplate())
        .ifPresent(
            keyExample ->
                methodDto.setExampleChainFragment(
                    "%s(%s, value -> value)".formatted(methodDto.getMethodName(), keyExample)));
  }
}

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

import static org.javahelpers.codegen.analysis.TypeNameAnalyser.isString;
import static org.javahelpers.simple.builders.processor.generators.util.MethodGeneratorUtil.*;

import java.util.List;
import org.javahelpers.codegen.model.javadoc.JavadocDtoBuilder;
import org.javahelpers.codegen.model.method.MethodParameterDto;
import org.javahelpers.codegen.model.method.MethodParameterDtoBuilder;
import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.codegen.model.type.TypeNameArray;
import org.javahelpers.codegen.model.type.TypeNameList;
import org.javahelpers.codegen.model.type.TypeNameSet;
import org.javahelpers.simple.builders.processor.generators.MethodGenerator;
import org.javahelpers.simple.builders.processor.generators.util.BuilderJavadocConstants;
import org.javahelpers.simple.builders.processor.model.core.BuilderFieldDto;
import org.javahelpers.simple.builders.processor.model.method.BuilderMethodDto;
import org.javahelpers.simple.builders.processor.model.method.BuilderMethodDtoBuilder;
import org.javahelpers.simple.builders.processor.processing.BuilderProcessingContext;

/**
 * Generates the format-based add helper {@code addToX(String format, Object... args)} for
 * collection, set and array properties with {@code String} elements, delegating to the plain
 * element add with {@code String.format(format, args)} - the same pattern as the format-based
 * setter helpers of {@link StringFormatHelperGenerator} for simple String properties.
 *
 * <p>This generator is enabled by default and can be deactivated by setting the configuration flag
 * {@code generateStringFormatHelpers} to {@code DISABLED}. Since the generated method delegates to
 * the plain element add helper, it is additionally gated by {@code generateAddToCollectionHelpers}
 * and shares the wildcard exclusion of the plain add helpers.
 */
public class StringFormatAddHelperGenerator implements MethodGenerator {

  // Runs right after AddToCollectionGenerator (30) so the format-add fragment directly follows
  // the plain element-add fragment in the class-level example chain, consistent with the method
  // positioning in the generated class.
  private static final int PRIORITY = 29;

  @Override
  public int getPriority() {
    return PRIORITY;
  }

  @Override
  public boolean appliesTo(
      BuilderFieldDto field, TypeName dtoType, BuilderProcessingContext context) {
    if (!context.getConfiguration().shouldGenerateStringFormatHelpers()) {
      return false;
    }
    // the format-based add helper delegates to the plain element add, so it is gated by the
    // add-to-collection setting like the plain add helpers and shares their wildcard exclusion
    // (a wildcard element type is not a legal parameter type)
    return context.getConfiguration().shouldGenerateAddToCollectionHelpers()
        && !field.getFieldType().hasWildcardArguments()
        && isStringElementCollectionOrArray(field.getFieldType());
  }

  private static boolean isStringElementCollectionOrArray(TypeName fieldType) {
    if (fieldType instanceof TypeNameList listType && listType.isParameterized()) {
      return isString(listType.getElementType());
    }
    if (fieldType instanceof TypeNameSet setType && setType.isParameterized()) {
      return isString(setType.getElementType());
    }
    if (fieldType instanceof TypeNameArray arrayType) {
      return isString(arrayType.getTypeOfArray());
    }
    return false;
  }

  @Override
  public List<BuilderMethodDto> generateMethods(
      BuilderFieldDto field, TypeName builderType, BuilderProcessingContext context) {
    return List.of(createAddToFormatMethod(field.getOriginalFieldName(), builderType, context));
  }

  /**
   * Creates the format-based add helper for String element collections, sets and arrays: {@code
   * addToX(String format, Object... args)} delegating to the plain element add with {@code
   * String.format(format, args)}.
   *
   * @param originalFieldName the original field name
   * @param builderType the builder type for the return type
   * @param context processing context
   * @return the method DTO for the format-based add helper
   */
  private BuilderMethodDto createAddToFormatMethod(
      String originalFieldName, TypeName builderType, BuilderProcessingContext context) {
    String methodName = AddToCollectionGenerator.addToMethodName(originalFieldName);
    MethodParameterDto formatParam =
        MethodParameterDtoBuilder.create()
            .parameterName("format")
            .parameterTypeName(String.class)
            .build();
    MethodParameterDto argsParam =
        MethodParameterDtoBuilder.create()
            .parameterName("args")
            .parameterTypeName(TypeNameArray.of(Object.class))
            .build();

    BuilderMethodDto methodDto =
        BuilderMethodDtoBuilder.create()
            .methodName(methodName)
            .returnType(builderType)
            .modifier(getMethodAccessModifier(context))
            .build();
    methodDto.addParameter(formatParam);
    methodDto.addParameter(argsParam);
    methodDto.setCode("return $methodName:N(String.format(format, args));");
    methodDto.addArgument("methodName", methodName);
    methodDto.setPriority(BuilderMethodDto.PRIORITY_MEDIUM);
    methodDto.setJavadoc(
        JavadocDtoBuilder.create()
            .description(
                "Adds a single element to <code>%s</code>, formatted by String.format(format, args).\nSee {@link String#format(String, Object...)} for details.",
                originalFieldName)
            .param(formatParam.getParameterName(), "A format string")
            .param(
                argsParam.getParameterName(),
                "Arguments referenced by the format specifiers in the format string.")
            .returns(BuilderJavadocConstants.RETURN_BUILDER_INSTANCE)
            .build());
    addExampleChainFragmentTemplate(methodDto, "#{methodName}(\"Hello %s\", \"World\")");
    return methodDto;
  }
}

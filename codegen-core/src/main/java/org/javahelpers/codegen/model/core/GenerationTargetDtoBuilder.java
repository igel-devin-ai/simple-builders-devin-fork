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

package org.javahelpers.codegen.model.core;

import static org.javahelpers.codegen.builders.TrackedValue.changedValue;
import static org.javahelpers.codegen.builders.TrackedValue.initialValue;
import static org.javahelpers.codegen.builders.TrackedValue.unsetValue;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.javahelpers.codegen.builders.IBuilderBase;
import org.javahelpers.codegen.builders.TrackedValue;
import org.javahelpers.codegen.enums.FormattingMode;
import org.javahelpers.codegen.model.declaration.AnnotationTypeDeclarationDtoBuilder;
import org.javahelpers.codegen.model.declaration.ClassDeclarationDtoBuilder;
import org.javahelpers.codegen.model.declaration.EnumDeclarationDtoBuilder;
import org.javahelpers.codegen.model.declaration.InterfaceDeclarationDtoBuilder;
import org.javahelpers.codegen.model.declaration.RecordDeclarationDtoBuilder;
import org.javahelpers.codegen.model.declaration.TypeDeclarationDto;
import org.javahelpers.codegen.model.imports.ImportStatement;
import org.javahelpers.codegen.model.imports.StaticImport;
import org.javahelpers.codegen.model.type.TypeName;

/** Builder for a Java compilation unit. */
public final class GenerationTargetDtoBuilder implements IBuilderBase<GenerationTargetDto> {
  private TrackedValue<String> packageName = unsetValue();
  private TrackedValue<Set<ImportStatement>> imports = unsetValue();
  private TrackedValue<TypeDeclarationDto> declaration = unsetValue();
  private TrackedValue<FormattingMode> formattingMode = unsetValue();

  public GenerationTargetDtoBuilder() {}

  public GenerationTargetDtoBuilder(GenerationTargetDto instance) {
    packageName = initialValue(instance.getPackageName());
    imports = initialValue(new LinkedHashSet<>(instance.getImports()));
    declaration = initialValue(instance.getDeclaration());
    formattingMode = initialValue(instance.getFormattingMode());
  }

  public static GenerationTargetDtoBuilder create() {
    return new GenerationTargetDtoBuilder();
  }

  public GenerationTargetDtoBuilder packageName(String value) {
    packageName = changedValue(Objects.requireNonNull(value));
    return this;
  }

  public GenerationTargetDtoBuilder imports(Set<ImportStatement> values) {
    imports = changedValue(new LinkedHashSet<>(Objects.requireNonNull(values)));
    return this;
  }

  public GenerationTargetDtoBuilder importStatement(ImportStatement value) {
    Set<ImportStatement> values = new LinkedHashSet<>(imports.valueOr(Set.of()));
    values.add(value);
    imports = changedValue(values);
    return this;
  }

  public GenerationTargetDtoBuilder imports(Supplier<Set<ImportStatement>> values) {
    return imports(values.get());
  }

  public GenerationTargetDtoBuilder importType(TypeName value) {
    Set<ImportStatement> values = new LinkedHashSet<>(imports.valueOr(Set.of()));
    values.addAll(ImportStatement.forType(value));
    imports = changedValue(values);
    return this;
  }

  public GenerationTargetDtoBuilder importType(Class<?> value) {
    return importType(TypeName.of(value));
  }

  public GenerationTargetDtoBuilder importStatic(TypeName type, String member) {
    return importStatement(new StaticImport(type, member));
  }

  public GenerationTargetDtoBuilder declaration(TypeDeclarationDto value) {
    declaration = changedValue(Objects.requireNonNull(value));
    return this;
  }

  public GenerationTargetDtoBuilder formattingMode(FormattingMode value) {
    formattingMode = changedValue(value);
    return this;
  }

  public GenerationTargetDtoBuilder classDeclaration(
      Consumer<ClassDeclarationDtoBuilder> consumer) {
    ClassDeclarationDtoBuilder builder = ClassDeclarationDtoBuilder.create();
    consumer.accept(builder);
    return declaration(builder.build());
  }

  public GenerationTargetDtoBuilder interfaceDeclaration(
      Consumer<InterfaceDeclarationDtoBuilder> consumer) {
    InterfaceDeclarationDtoBuilder builder = InterfaceDeclarationDtoBuilder.create();
    consumer.accept(builder);
    return declaration(builder.build());
  }

  public GenerationTargetDtoBuilder enumDeclaration(Consumer<EnumDeclarationDtoBuilder> consumer) {
    EnumDeclarationDtoBuilder builder = EnumDeclarationDtoBuilder.create();
    consumer.accept(builder);
    return declaration(builder.build());
  }

  public GenerationTargetDtoBuilder recordDeclaration(
      Consumer<RecordDeclarationDtoBuilder> consumer) {
    RecordDeclarationDtoBuilder builder = RecordDeclarationDtoBuilder.create();
    consumer.accept(builder);
    return declaration(builder.build());
  }

  public GenerationTargetDtoBuilder annotationTypeDeclaration(
      Consumer<AnnotationTypeDeclarationDtoBuilder> consumer) {
    AnnotationTypeDeclarationDtoBuilder builder = AnnotationTypeDeclarationDtoBuilder.create();
    consumer.accept(builder);
    return declaration(builder.build());
  }

  @Override
  public GenerationTargetDto build() {
    if (!declaration.isSet())
      throw new IllegalStateException(
          "Required field 'declaration' must be set before calling build()");
    GenerationTargetDto result = new GenerationTargetDto();
    packageName.ifSet(result::setPackageName);
    imports.ifSet(values -> result.getImports().addAll(values));
    declaration.ifSet(result::setDeclaration);
    formattingMode.ifSet(result::setFormattingMode);
    return result;
  }

  public interface With {
    default GenerationTargetDtoBuilder with() {
      return new GenerationTargetDtoBuilder((GenerationTargetDto) this);
    }

    default GenerationTargetDto with(Consumer<GenerationTargetDtoBuilder> consumer) {
      GenerationTargetDtoBuilder builder = with();
      consumer.accept(builder);
      return builder.build();
    }
  }
}

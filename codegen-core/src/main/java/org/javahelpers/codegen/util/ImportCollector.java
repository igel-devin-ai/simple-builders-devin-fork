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

package org.javahelpers.codegen.util;

import static java.util.Objects.requireNonNull;

import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.javahelpers.codegen.logging.ProcessingLogger;
import org.javahelpers.codegen.model.annotation.AnnotationDto;
import org.javahelpers.codegen.model.annotation.InterfaceName;
import org.javahelpers.codegen.model.core.ClassFieldDto;
import org.javahelpers.codegen.model.core.GenerationTargetDto;
import org.javahelpers.codegen.model.declaration.ClassDeclarationDto;
import org.javahelpers.codegen.model.declaration.EnumDeclarationDto;
import org.javahelpers.codegen.model.declaration.TypeDeclarationDto;
import org.javahelpers.codegen.model.expression.ValueExpression;
import org.javahelpers.codegen.model.imports.ImportStatement;
import org.javahelpers.codegen.model.imports.RegularImport;
import org.javahelpers.codegen.model.imports.StaticImport;
import org.javahelpers.codegen.model.javadoc.JavadocDto;
import org.javahelpers.codegen.model.method.AnnotationElementDto;
import org.javahelpers.codegen.model.method.CodeTemplateDto;
import org.javahelpers.codegen.model.method.ConstructorDto;
import org.javahelpers.codegen.model.method.MethodCodeTypePlaceholder;
import org.javahelpers.codegen.model.method.MethodDto;
import org.javahelpers.codegen.model.method.MethodParameterDto;
import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.codegen.model.type.TypeNameArray;
import org.javahelpers.codegen.model.type.TypeNameGeneric;
import org.javahelpers.codegen.model.type.TypeNameNested;
import org.javahelpers.codegen.model.type.TypeNamePrimitive;
import org.javahelpers.codegen.model.type.TypeNameVariable;
import org.javahelpers.codegen.model.type.TypeNameWildcard;

/**
 * Collects the imports of one generated compilation unit and resolves how references must render
 * against them.
 *
 * <p>The collector works in two stages, reflected in the structure of this class:
 *
 * <ol>
 *   <li><b>Collection</b> — walking declarations and code ({@link #collectImports} and the {@code
 *       add*} methods), with one shared traversal collecting import candidates from types,
 *       annotations and annotation member values.
 *   <li><b>Resolution</b> — the terminal collision analysis ({@link #generateImportResolution}):
 *       winner selection, dropping of losing exact static imports and computation of the {@link
 *       ImportResolution} backends render against.
 * </ol>
 */
public class ImportCollector {

  private final Set<ImportStatement> imports = new LinkedHashSet<>();

  private final TypeName currentType;

  private final ProcessingLogger logger;

  private ImportResolution resolution;

  /**
   * Creates a new ImportCollector for the specified type with debug diagnostics.
   *
   * @param currentType the type of the class being generated
   * @param logger logger receiving debug output for dropped or ineffective imports (not null)
   */
  public ImportCollector(TypeName currentType, ProcessingLogger logger) {
    this.currentType = requireNonNull(currentType, "currentType cannot be null");
    this.logger = requireNonNull(logger, "logger cannot be null");
  }

  // ===== stage 1: collection — declarations, code and types to import candidates =====

  /** Collects imports recursively from the compilation unit and its declarations. */
  public ImportCollector collectImports(GenerationTargetDto target) {
    target.getImports().forEach(this::addImport);
    collectDeclarationImports(
        target.getDeclaration(), Collections.newSetFromMap(new IdentityHashMap<>()));
    return this;
  }

  private void collectDeclarationImports(
      TypeDeclarationDto declaration, Set<TypeDeclarationDto> visited) {
    if (!visited.add(declaration)) {
      return;
    }
    addJavadocImports(declaration.getJavadoc());
    JavaSignatures.generics(declaration)
        .forEach(generic -> generic.getUpperBounds().forEach(this::addTypeImports));
    JavaSignatures.interfaces(declaration).forEach(this::addInterfaceImports);
    declaration.getAnnotations().forEach(this::addAnnotationImports);
    if (declaration instanceof ClassDeclarationDto clazz) {
      addTypeImports(clazz.getSuperType());
    } else if (declaration instanceof EnumDeclarationDto enumeration) {
      enumeration.getConstants().stream()
          .flatMap(constant -> constant.getArguments().stream())
          .forEach(this::addExpressionImports);
    }

    JavaSignatures.fields(declaration).forEach(this::addFieldImports);
    JavaSignatures.constructors(declaration).forEach(this::addConstructorImports);
    declaration.getMethods().forEach(this::addMethodImports);
    declaration.getNestedTypes().forEach(child -> collectDeclarationImports(child, visited));
  }

  /**
   * Adds imports for a type.
   *
   * @param type the type to add imports for
   */
  public ImportCollector addTypeImports(TypeName type) {
    collectTypeImports(type, this::addImport);
    return this;
  }

  /**
   * Adds imports for an annotation.
   *
   * @param annotation the annotation to add imports for
   */
  public ImportCollector addAnnotationImports(AnnotationDto annotation) {
    collectAnnotationImports(annotation, this::addImport);
    return this;
  }

  /**
   * Adds imports for a method parameter.
   *
   * @param parameter the parameter to add imports for
   */
  public ImportCollector addParameterImports(MethodParameterDto parameter) {
    addTypeImports(parameter.getParameterType());
    parameter.getAnnotations().forEach(this::addAnnotationImports);
    return this;
  }

  /**
   * Adds imports for an interface.
   *
   * @param interfaceName the interface to add imports for
   */
  public ImportCollector addInterfaceImports(InterfaceName interfaceName) {
    TypeName interfaceType =
        new TypeName(interfaceName.getPackageName(), interfaceName.getSimpleName());
    addTypeImports(interfaceType);
    interfaceName.getAnnotations().forEach(this::addAnnotationImports);
    interfaceName.getTypeParameters().forEach(this::addTypeImports);
    return this;
  }

  /**
   * Adds imports for a method's body and components.
   *
   * @param method the method to add imports for
   */
  public ImportCollector addMethodImports(MethodDto method) {
    addJavadocImports(method.getJavadoc());
    if (method.getReturnType() != null) {
      addTypeImports(method.getReturnType());
    }
    method
        .getGenericParameters()
        .forEach(generic -> generic.getUpperBounds().forEach(this::addTypeImports));
    method.getAnnotations().forEach(this::addAnnotationImports);
    method.getParameters().forEach(this::addParameterImports);
    if (method instanceof AnnotationElementDto element) {
      addExpressionImports(element.getDefaultValue());
    }
    addCodeImports(method.getMethodCodeDto());
    return this;
  }

  /**
   * Adds imports required by a field: its type, additional type imports and initializer expression.
   *
   * @param field the field to analyze
   */
  private void addFieldImports(ClassFieldDto field) {
    addJavadocImports(field.getJavadoc());
    field.getAnnotations().forEach(this::addAnnotationImports);
    addTypeImports(field.getFieldType());
    field.getFieldTypeImports().forEach(this::addImport);
    addExpressionImports(field.getLiteralInitializer());
  }

  /**
   * Adds imports required by a constructor: parameters, annotations and method code.
   *
   * @param constructor the constructor to analyze
   */
  private void addConstructorImports(ConstructorDto constructor) {
    addJavadocImports(constructor.getJavadoc());
    constructor.getParameters().forEach(this::addParameterImports);
    constructor.getAnnotations().forEach(this::addAnnotationImports);
    addCodeImports(constructor.getMethodCodeDto());
  }

  /**
   * Adds imports carried by a code template: its explicit code block imports and the types of its
   * typed code arguments. Method bodies, constructor bodies and template initializer expressions
   * all share this shape through {@link CodeTemplateDto}.
   *
   * @param code the code template to analyze, may be null
   */
  private void addCodeImports(CodeTemplateDto code) {
    collectCodeImports(code, this::addImport);
  }

  private static void collectCodeImports(CodeTemplateDto code, Consumer<ImportStatement> collect) {
    if (code == null) {
      return;
    }
    code.getCodeBlockImports().forEach(collect);
    code.getCodeArguments().stream()
        .filter(MethodCodeTypePlaceholder.class::isInstance)
        .map(MethodCodeTypePlaceholder.class::cast)
        .forEach(placeholder -> collectTypeImports(placeholder.getValue(), collect));
  }

  private void addJavadocImports(JavadocDto javadoc) {
    if (javadoc == null) {
      return;
    }
    addTemplateImports(javadoc.getExampleUsageCodeBlock());
  }

  private void addTemplateImports(CodeTemplateDto template) {
    if (template == null) {
      return;
    }
    template.getCodeBlockImports().forEach(this::addImport);
    template.getCodeArguments().stream()
        .filter(MethodCodeTypePlaceholder.class::isInstance)
        .map(MethodCodeTypePlaceholder.class::cast)
        .forEach(type -> addTypeImports(type.getValue()));
  }

  private void addExpressionImports(ValueExpression expression) {
    collectExpressionImports(expression, this::addImport);
  }

  private static void collectExpressionImports(
      ValueExpression expression, Consumer<ImportStatement> collect) {
    if (expression == null) {
      return;
    }
    collectTypeImports(expression.getReferencedType(), collect);
    if (expression.getAnnotation() != null) {
      collectAnnotationImports(expression.getAnnotation(), collect);
    }
    collectCodeImports(expression.getTemplate(), collect);
  }

  private static void collectAnnotationImports(
      AnnotationDto annotation, Consumer<ImportStatement> collect) {
    collectTypeImports(annotation.getAnnotationType(), collect);
    annotation.getMembers().values().forEach(member -> collectExpressionImports(member, collect));
  }

  /**
   * Collects import candidates from a type's structure, annotations and annotation member values.
   * The same traversal handles declared types, code arguments and fallback owners; filtering and
   * collision analysis happen only during resolution.
   *
   * @param type the type to visit, may be null
   * @param collect receives each candidate import, including imports required by annotation values
   */
  private static void collectTypeImports(TypeName type, Consumer<ImportStatement> collect) {
    if (type == null) {
      return;
    }
    type.getAnnotations().forEach(annotation -> collectAnnotationImports(annotation, collect));
    if (type instanceof TypeNamePrimitive || type instanceof TypeNameVariable) {
      return;
    } else if (type instanceof TypeNameWildcard wildcard) {
      wildcard.getBound().ifPresent(bound -> collectTypeImports(bound, collect));
    } else if (type instanceof TypeNameArray arrayType) {
      collectTypeImports(arrayType.getTypeOfArray(), collect);
    } else if (type instanceof TypeNameGeneric genericType) {
      collectTypeImports(genericType.getRawType(), collect);
      genericType
          .getInnerTypeArguments()
          .forEach(argument -> collectTypeImports(argument, collect));
    } else if (type instanceof TypeNameNested nestedType) {
      collectEnclosingTypeArguments(nestedType.getEnclosingType(), collect);
      collect.accept(new RegularImport(rawNestedType(nestedType)));
    } else {
      collect.accept(new RegularImport(type));
    }
  }

  /**
   * Collects imports for type arguments on the enclosing type chain of a nested type: {@code
   * Outer<File>.Inner} imports {@code File} even though only the raw nested type is imported
   * itself.
   */
  private static void collectEnclosingTypeArguments(
      TypeName type, Consumer<ImportStatement> collect) {
    if (type instanceof TypeNameGeneric genericType) {
      genericType
          .getInnerTypeArguments()
          .forEach(argument -> collectTypeImports(argument, collect));
      collectEnclosingTypeArguments(genericType.getRawType(), collect);
    } else if (type instanceof TypeNameNested nestedType) {
      collectEnclosingTypeArguments(nestedType.getEnclosingType(), collect);
    }
  }

  private static TypeNameNested rawNestedType(TypeNameNested type) {
    return new TypeNameNested(rawOwnerType(type.getEnclosingType()), type.getSimpleName());
  }

  private static TypeName rawOwnerType(TypeName type) {
    if (type instanceof TypeNameGeneric genericType) {
      return rawOwnerType(genericType.getRawType());
    } else if (type instanceof TypeNameNested nestedType) {
      return rawNestedType(nestedType);
    } else {
      return type;
    }
  }

  /**
   * Keeps candidates, including same-package and java.lang usages needed for collision analysis.
   */
  private void addImport(ImportStatement importStatement) {
    if (importStatement != null) {
      imports.add(importStatement);
    }
  }

  /**
   * Determines if a regular import is unnecessary in the generated type's package.
   *
   * @param importStatement the import to check
   * @return true if the import should be skipped
   */
  private boolean shouldSkipImport(RegularImport importStatement) {
    String fqn = importStatement.getFullyQualifiedName();

    if (StringUtils.isBlank(fqn)) {
      return true;
    }

    // For regular imports, skip if in exact same package or java.lang (per Java rules).
    // Nested types still need an import when their innermost simple name is used.
    if (!importStatement.getType().isNestedType()) {
      // Skip if it's in the exact same package (but not sub-packages) - Java doesn't require
      // imports for same-package classes
      if (Strings.CI.equals(importStatement.getPackageName(), currentType.getPackageName())) {
        return true;
      }

      // Skip java.lang package (auto-imported), but NOT subpackages like java.lang.annotation
      if (Strings.CI.equals(importStatement.getPackageName(), "java.lang")) {
        return true;
      }
    }

    return false;
  }

  // ===== stage 2: resolution — collision analysis and rendering decisions =====

  /**
   * Returns the explicit rendering resolution for the collected compilation unit.
   *
   * <p>This is the terminal operation of the collector: the resolution is computed once from the
   * collected state and memoized, so collection must be finished before the first call.
   *
   * @return import binding and rendering resolution
   */
  public ImportResolution generateImportResolution() {
    if (resolution == null) {
      resolution = resolveImports();
    }
    return resolution;
  }

  /**
   * Computes the resolution as a linear pipeline over the collected state: winner selection for
   * exact static imports, fallback owner imports for the losers and collision computation for type
   * simple names.
   */
  private ImportResolution resolveImports() {
    ImportCandidates candidates = splitImports(imports);

    // 1. Keep one exact owner per member so unqualified calls have a deterministic binding.
    Map<String, String> exactOwners = selectExactStaticWinners(candidates.exactStaticImports());
    Set<StaticImport> droppedStaticImports =
        dropLosingExactStaticImports(candidates.exactStaticImports(), exactOwners);

    // 2. On-demand owners may supply unqualified members only when no exact import binds them.
    Set<String> wildcardOwners = collectWildcardStaticOwners(candidates.onDemandStaticImports());

    // 3. Losing static references need owner imports when their owner names remain unambiguous.
    Map<TypeName, Set<RegularImport>> fallbackImports =
        collectFallbackOwnerImports(droppedStaticImports);

    // 4. Count all fallback owners first so competing owners cannot each appear unique.
    Map<String, Set<String>> typesBySimpleName =
        collectTypeUsages(candidates.regularImports(), fallbackImports);
    addImportableFallbackOwners(candidates.regularImports(), fallbackImports, typesBySimpleName);

    // 5. Only eligible exact type imports can win a name; losing types must use full qualification.
    Set<RegularImport> effectiveTypeImports = filterEligibleImports(candidates.regularImports());
    CollidingSimpleNames collisions =
        computeCollidingSimpleNames(typesBySimpleName, effectiveTypeImports);
    Set<RegularImport> droppedTypeImports =
        dropCollidingTypeImports(effectiveTypeImports, collisions);

    // 6. Log after all decisions so diagnostics name the actual replacement rendering.
    Set<ImportStatement> effectiveImports = new LinkedHashSet<>(candidates.exactStaticImports());
    effectiveImports.addAll(candidates.onDemandStaticImports());
    effectiveImports.addAll(effectiveTypeImports);
    ImportResolution result =
        new ImportResolution(effectiveImports, collisions, exactOwners, wildcardOwners);
    logDroppedImports(droppedStaticImports, droppedTypeImports, result);
    return result;
  }

  private record ImportCandidates(
      Set<StaticImport> exactStaticImports,
      Set<StaticImport> onDemandStaticImports,
      Set<RegularImport> regularImports) {}

  private static ImportCandidates splitImports(Set<ImportStatement> imports) {
    ImportCandidates candidates =
        new ImportCandidates(new LinkedHashSet<>(), new LinkedHashSet<>(), new LinkedHashSet<>());
    for (ImportStatement candidate : sortImports(imports)) {
      if (candidate instanceof StaticImport staticImport) {
        if (staticImport.isExact()) {
          candidates.exactStaticImports().add(staticImport);
        } else {
          candidates.onDemandStaticImports().add(staticImport);
        }
      } else if (candidate instanceof RegularImport regularImport) {
        candidates.regularImports().add(regularImport);
      }
    }
    return candidates;
  }

  private static Map<String, String> selectExactStaticWinners(Set<StaticImport> exactImports) {
    Map<String, String> exactOwners = new LinkedHashMap<>();
    for (StaticImport staticImport : exactImports) {
      exactOwners.putIfAbsent(
          staticImport.getMemberName(), staticImport.getType().getRawQualifiedName());
    }
    return exactOwners;
  }

  private static Set<StaticImport> dropLosingExactStaticImports(
      Set<StaticImport> exactImports, Map<String, String> exactOwners) {
    Set<StaticImport> droppedStaticImports = new LinkedHashSet<>();
    for (StaticImport staticImport : exactImports) {
      if (!staticImport
          .getType()
          .getRawQualifiedName()
          .equals(exactOwners.get(staticImport.getMemberName()))) {
        droppedStaticImports.add(staticImport);
      }
    }
    exactImports.removeAll(droppedStaticImports);
    return droppedStaticImports;
  }

  private static Map<TypeName, Set<RegularImport>> collectFallbackOwnerImports(
      Set<StaticImport> droppedStaticImports) {
    Map<TypeName, Set<RegularImport>> fallbackImports = new LinkedHashMap<>();
    for (StaticImport dropped : droppedStaticImports) {
      fallbackImports.computeIfAbsent(
          dropped.getType(),
          owner -> {
            Set<RegularImport> ownerImports = new LinkedHashSet<>();
            collectTypeImports(
                owner,
                candidate -> {
                  if (candidate instanceof RegularImport regularImport) {
                    ownerImports.add(regularImport);
                  }
                });
            return ownerImports;
          });
    }
    return fallbackImports;
  }

  private static Map<String, Set<String>> collectTypeUsages(
      Set<RegularImport> candidates, Map<TypeName, Set<RegularImport>> fallbackImports) {
    Set<RegularImport> usages = new LinkedHashSet<>(candidates);
    fallbackImports.values().forEach(usages::addAll);
    return indexTypeUsages(usages);
  }

  private static void addImportableFallbackOwners(
      Set<RegularImport> candidates,
      Map<TypeName, Set<RegularImport>> fallbackImports,
      Map<String, Set<String>> typesBySimpleName) {
    fallbackImports.forEach(
        (owner, ownerImports) -> {
          if (typesBySimpleName.get(innermostSimpleName(owner)).size() == 1) {
            candidates.addAll(ownerImports);
          }
        });
  }

  private Set<RegularImport> filterEligibleImports(Set<RegularImport> candidates) {
    return candidates.stream()
        .filter(candidate -> !shouldSkipImport(candidate))
        .collect(Collectors.toCollection(LinkedHashSet::new));
  }

  private static Set<RegularImport> dropCollidingTypeImports(
      Set<RegularImport> effectiveImports, CollidingSimpleNames collisions) {
    Set<RegularImport> droppedTypeImports = new LinkedHashSet<>();
    for (RegularImport regularImport : effectiveImports) {
      if (collisions.isFullyQualified(regularImport.getType())) {
        droppedTypeImports.add(regularImport);
      }
    }
    effectiveImports.removeAll(droppedTypeImports);
    return droppedTypeImports;
  }

  /**
   * Explains the final rendering after both static-member and owner-type collisions are resolved.
   */
  private void logDroppedImports(
      Set<StaticImport> staticImports, Set<RegularImport> typeImports, ImportResolution result) {
    for (StaticImport dropped : staticImports) {
      TypeName owner = dropped.getType();
      boolean fullyQualified = result.isFullyQualified(owner);
      String ownerName = fullyQualified ? owner.getRawQualifiedName() : innermostSimpleName(owner);
      logger.debug(
          "Dropping import static %s: another exact owner wins member '%s' in sorted order;"
              + " rendering %s as %s.%s()",
          dropped.getFullyQualifiedName(),
          dropped.getMemberName(),
          fullyQualified ? "fully qualified" : "owner-qualified",
          ownerName,
          dropped.getMemberName());
    }
    for (RegularImport dropped : typeImports) {
      logger.debug(
          "Dropping import %s: another type wins simple name '%s' in sorted order; rendering fully"
              + " qualified as %s",
          dropped.getFullyQualifiedName(),
          innermostSimpleName(dropped.getType()),
          dropped.getFullyQualifiedName());
    }
  }

  /**
   * Computes the simple type names used with more than one distinct qualified name, together with
   * the winner metadata: the first single-type import in sorted order wins each colliding simple
   * name and may remain unqualified; other usages must be fully qualified.
   */
  private static CollidingSimpleNames computeCollidingSimpleNames(
      Map<String, Set<String>> typesBySimpleName, Set<RegularImport> imports) {
    CollidingSimpleNames result = new CollidingSimpleNames();
    List<RegularImport> sortedImports =
        imports.stream()
            .sorted(Comparator.comparing(RegularImport::getFullyQualifiedName))
            .toList();
    typesBySimpleName.forEach(
        (simpleName, qualifiedNames) -> {
          if (qualifiedNames.size() > 1) {
            result.addCollision(simpleName);
            findRegularImportBySimpleName(sortedImports, simpleName)
                .map(ImportStatement::getFullyQualifiedName)
                .ifPresent(winner -> result.addWinner(simpleName, winner));
          }
        });
    return result;
  }

  /**
   * Finds the first regular import whose innermost simple type name matches, in sorted import order
   * — the deterministic winner of a simple-name collision.
   *
   * @param imports import candidates, sorted
   * @param simpleName innermost simple type name to look up
   * @return the matching regular import, or empty if no regular import carries that simple name
   */
  private static Optional<RegularImport> findRegularImportBySimpleName(
      List<RegularImport> imports, String simpleName) {
    return imports.stream()
        .filter(value -> innermostSimpleName(value.getType()).equals(simpleName))
        .findFirst();
  }

  private static Map<String, Set<String>> indexTypeUsages(Set<RegularImport> imports) {
    Map<String, Set<String>> result = new LinkedHashMap<>();
    for (RegularImport regularImport : imports) {
      // On-demand imports name a scope, not a type called '*'; scope lookup belongs to #553.
      if (!regularImport.getFullyQualifiedName().endsWith(".*")) {
        result
            .computeIfAbsent(
                innermostSimpleName(regularImport.getType()), key -> new LinkedHashSet<>())
            .add(regularImport.getType().getRawQualifiedName());
      }
    }
    return result;
  }

  /**
   * Collects the owners of static-imports-on-demand: the binding metadata the resolution needs to
   * decide whether a member can only come from one owner.
   *
   * @param imports on-demand static imports of the compilation unit
   * @return owner qualified names of static-imports-on-demand
   */
  private static Set<String> collectWildcardStaticOwners(Set<StaticImport> imports) {
    Set<String> result = new LinkedHashSet<>();
    for (StaticImport staticImport : imports) {
      result.add(staticImport.getType().getRawQualifiedName());
    }
    return result;
  }

  // ===== shared helpers =====

  static Set<ImportStatement> sortImports(Set<ImportStatement> values) {
    Comparator<ImportStatement> staticFirstComparator =
        Comparator.comparing(ImportStatement::isStatic).reversed();
    Comparator<ImportStatement> alphabeticalComparator =
        Comparator.comparing(ImportStatement::getFullyQualifiedName);

    return values.stream()
        .sorted(staticFirstComparator.thenComparing(alphabeticalComparator))
        .collect(Collectors.toCollection(LinkedHashSet::new));
  }

  private static String innermostSimpleName(TypeName type) {
    String simpleName = type.getSimpleName();
    return StringUtils.defaultIfEmpty(StringUtils.substringAfterLast(simpleName, "."), simpleName);
  }

  /**
   * Simple-name collisions with metadata about the one type that may keep using the simple name. At
   * most one type can win the imported simple name; all other colliding types must be rendered
   * fully qualified. The lexicographically first single-type import is the deterministic winner;
   * without an eligible import, there is no winner.
   */
  static final class CollidingSimpleNames {
    private final Set<String> simpleNames = new LinkedHashSet<>();
    private final Map<String, String> winningTypes = new LinkedHashMap<>();

    /** Creates an empty collision result. */
    private CollidingSimpleNames() {}

    /**
     * Creates a copy of the given collision result, carrying the same simple names and winner
     * metadata.
     *
     * @param source the collision result to copy
     */
    CollidingSimpleNames(CollidingSimpleNames source) {
      simpleNames.addAll(source.simpleNames);
      winningTypes.putAll(source.winningTypes);
    }

    private void addWinner(String simpleName, String qualifiedName) {
      winningTypes.put(simpleName, qualifiedName);
    }

    /** Records a colliding simple name without assigning an imported winner. */
    private void addCollision(String simpleName) {
      simpleNames.add(simpleName);
    }

    /**
     * Whether the given type must be referenced by its full qualified name because its simple name
     * collides and the type does not win the collision.
     *
     * @param type type to check
     * @return true when full qualification is required
     */
    boolean isFullyQualified(TypeName type) {
      return simpleNames.contains(innermostSimpleName(type)) && !canUseSimpleName(type);
    }

    /**
     * Returns whether the type may use its simple name despite the collision.
     *
     * @param type type to check
     * @return true for the collision winner
     */
    private boolean canUseSimpleName(TypeName type) {
      String winner = winningTypes.get(innermostSimpleName(type));
      return Objects.equals(winner, type.getRawQualifiedName());
    }
  }
}

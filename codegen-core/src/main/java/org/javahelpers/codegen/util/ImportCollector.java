/*
 * MIT License
 *
 * Copyright (c) 2025-2026 Andreas Igel
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of the Software and associated documentation files (the "Software"), to deal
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

import java.util.AbstractSet;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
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
 * <p>The collector works in three stages, reflected in the structure of this class:
 *
 * <ol>
 *   <li><b>Collection</b> — walking the model ({@link #collectImports} and the {@code add*}
 *       methods) and funneling every import statement and every used type into the collector.
 *   <li><b>Expansion</b> — the pure structural translation of a type into the regular imports it
 *       requires ({@link #expandTypeImports}): raw types of generics, enclosing type arguments of
 *       nested types and array element types.
 *   <li><b>Resolution</b> — the terminal collision analysis ({@link #generateImportResolution}):
 *       winner selection, dropping of losing exact static imports and computation of the {@link
 *       ImportResolution} backends render against.
 * </ol>
 */
public class ImportCollector {

  private final Set<ImportStatement> imports = new LinkedHashSet<>();

  private final Map<String, Set<String>> typeUsageBySimpleName = new LinkedHashMap<>();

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

  // ===== stage 1: collection — walking the model =====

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
    JavaSignatures.generics(declaration)
        .forEach(generic -> generic.getUpperBounds().forEach(this::addTypeImports));
    JavaSignatures.interfaces(declaration).forEach(this::addInterfaceImports);
    declaration.getAnnotations().forEach(this::addAnnotationImports);
    if (declaration instanceof ClassDeclarationDto clazz) {
      addTypeImports(clazz.getSuperType());
    }
    if (declaration instanceof EnumDeclarationDto enumeration) {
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
    if (type == null || type instanceof TypeNamePrimitive || type instanceof TypeNameVariable) {
      return this;
    }
    type.getAnnotations().forEach(this::addAnnotationImports);
    expandTypeImports(type).forEach(this::addImport);
    return this;
  }

  /**
   * Adds imports for an annotation.
   *
   * @param annotation the annotation to add imports for
   */
  public ImportCollector addAnnotationImports(AnnotationDto annotation) {
    if (annotation.getAnnotationType() != null) {
      addTypeImports(annotation.getAnnotationType());
    }
    for (ValueExpression member : annotation.getMembers().values()) {
      addExpressionImports(member);
    }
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
    if (code == null) {
      return;
    }
    code.getCodeBlockImports().forEach(this::addImport);
    code.getCodeArguments().stream()
        .filter(MethodCodeTypePlaceholder.class::isInstance)
        .map(MethodCodeTypePlaceholder.class::cast)
        .forEach(placeholder -> addTypeImports(placeholder.getValue()));
  }

  private void addExpressionImports(ValueExpression expression) {
    if (expression == null) {
      return;
    }
    addTypeImports(expression.getReferencedType());
    if (expression.getAnnotation() != null) {
      addAnnotationImports(expression.getAnnotation());
    }
    addCodeImports(expression.getTemplate());
  }

  // ===== stage 2: expansion — type structure to candidate imports =====

  /**
   * Expands a type into the regular imports it requires — raw types of generics, enclosing type
   * arguments of nested types and array element types. Pure structural translation: neither
   * filtering nor usage tracking happens here, both are the funnel's job ({@link #addImport}), so
   * the resolution stage can reuse expansion for fallback owner types without any collector state.
   *
   * @param type the type to expand, may be null
   * @return candidate imports in expansion order, never null
   */
  private static Set<RegularImport> expandTypeImports(TypeName type) {
    Set<RegularImport> result = new LinkedHashSet<>();
    expandTypeImports(type, result);
    return result;
  }

  private static void expandTypeImports(TypeName type, Set<RegularImport> result) {
    if (type == null) {
      return;
    }

    if (type instanceof TypeNameWildcard wildcard) {
      wildcard.getBound().ifPresent(bound -> expandAnnotatedTypeImports(bound, result));
      return;
    }

    if (type instanceof TypeNameArray arrayType) {
      expandTypeImports(arrayType.getTypeOfArray(), result);
      return;
    }

    if (type instanceof TypeNameGeneric genericType) {
      expandTypeImports(genericType.getRawType(), result);
      genericType
          .getInnerTypeArguments()
          .forEach(argument -> expandAnnotatedTypeImports(argument, result));
      return;
    }

    if (type instanceof TypeNameNested nestedType) {
      expandEnclosingTypeArgumentImports(nestedType.getEnclosingType(), result);
      result.add(new RegularImport(rawNestedType(nestedType)));
      return;
    }

    result.add(new RegularImport(type));
  }

  /**
   * Expands a type together with the types of its type-use annotations, as every type argument or
   * wildcard bound position requires. Only the annotation types are expanded — full member
   * treatment of annotations is the collection stage's job for the positions it walks directly.
   */
  private static void expandAnnotatedTypeImports(TypeName type, Set<RegularImport> result) {
    if (type != null) {
      type.getAnnotations()
          .forEach(
              annotation -> expandAnnotatedTypeImports(annotation.getAnnotationType(), result));
    }
    expandTypeImports(type, result);
  }

  /**
   * Expands the type arguments appearing on the enclosing type chain of a nested type: {@code
   * Outer<File>.Inner} imports {@code File} even though only the raw nested type is imported
   * itself.
   */
  private static void expandEnclosingTypeArgumentImports(TypeName type, Set<RegularImport> result) {
    if (type instanceof TypeNameGeneric genericType) {
      genericType
          .getInnerTypeArguments()
          .forEach(argument -> expandAnnotatedTypeImports(argument, result));
      expandEnclosingTypeArgumentImports(genericType.getRawType(), result);
    } else if (type instanceof TypeNameNested nestedType) {
      expandEnclosingTypeArgumentImports(nestedType.getEnclosingType(), result);
    }
  }

  private static TypeNameNested rawNestedType(TypeNameNested type) {
    return new TypeNameNested(rawOwnerType(type.getEnclosingType()), type.getSimpleName());
  }

  private static TypeName rawOwnerType(TypeName type) {
    if (type instanceof TypeNameGeneric genericType) {
      return rawOwnerType(genericType.getRawType());
    }
    if (type instanceof TypeNameNested nestedType) {
      return rawNestedType(nestedType);
    }
    return type;
  }

  // ===== the funnel — one place for usage tracking and filtering =====

  /**
   * Funnels one import statement into the collector: tracks the type usage of regular imports and
   * applies the skip rules.
   *
   * <p>Every concrete type usage is tracked by its simple name so the resolution stage can detect
   * collisions between types of different packages (e.g. java.util.Date vs java.sql.Date). Tracking
   * happens before the import filter: same-package and java.lang types resolve by simple name
   * without an import and still participate in name binding.
   *
   * @param importStatement the import statement to add
   */
  private void addImport(ImportStatement importStatement) {
    if (importStatement == null) {
      return;
    }
    if (importStatement instanceof RegularImport regularImport) {
      TypeName usedType = regularImport.getType();
      typeUsageBySimpleName
          .computeIfAbsent(innermostSimpleName(usedType), key -> new LinkedHashSet<>())
          .add(usedType.getRawQualifiedName());
    }
    if (!shouldSkipImport(importStatement)) {
      imports.add(importStatement);
    }
  }

  /**
   * Determines if an import should be skipped (business logic).
   *
   * @param importStatement the import to check
   * @return true if the import should be skipped
   */
  private boolean shouldSkipImport(ImportStatement importStatement) {
    String fqn = importStatement.getFullyQualifiedName();

    if (StringUtils.isBlank(fqn)) {
      return true;
    }

    // For regular imports, skip if in exact same package or java.lang (per Java rules).
    // Nested types still need an import when their innermost simple name is used.
    boolean nestedTypeImport =
        importStatement instanceof RegularImport regularImport
            && regularImport.getType().isNestedType();
    if (!importStatement.isStatic() && !nestedTypeImport) {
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

    // Static imports are never skipped based on package
    // (they're always needed to use the static member without qualification)
    return false;
  }

  // ===== stage 3: resolution — collision analysis and rendering decisions =====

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
    // Phase 1: winner semantics for exact static imports. Like a colliding type import, the
    // deterministic first exact static import in sorted order survives and keeps binding the
    // simple member name; losing imports are dropped because an unqualified usage cannot bind
    // to them anymore. Their references render owner-qualified or fully qualified instead.
    Set<StaticImport> droppedStaticImports = dropLosingExactStaticImports();
    imports.removeAll(droppedStaticImports);

    // Phase 2: the owners of dropped imports become type usages, because references to their
    // members now render through the owner type — owner-qualified or fully qualified.
    Set<TypeName> fallbackOwners =
        droppedStaticImports.stream()
            .map(StaticImport::getType)
            .collect(Collectors.toCollection(LinkedHashSet::new));
    fallbackOwners.forEach(this::trackTypeUsage);

    // Phase 3: owners whose simple name is free of collisions are imported, enabling the
    // owner-qualified fallback rendering. Colliding owners are deliberately not imported: the
    // user never asked for a type import of them, and their references render fully qualified.
    CollidingSimpleNames collisionsBeforeFallback = computeCollidingSimpleNames();
    fallbackOwners.stream()
        .filter(owner -> !collisionsBeforeFallback.contains(innermostSimpleName(owner)))
        .forEach(owner -> expandTypeImports(owner).forEach(this::addImport));

    // Phase 4: final collision computation. Expanding the fallback owners may have added type
    // usages (type arguments of generic owners), so the outcome can differ from phase 3.
    return new ImportResolution(
        imports,
        computeCollidingSimpleNames(),
        indexExactStaticOwnersByMember(imports),
        indexWildcardStaticOwners(imports));
  }

  /**
   * Drops the losing exact static imports of every ambiguous member name and logs each drop.
   *
   * @return the dropped losing imports, empty when every member name is unambiguous
   */
  private Set<StaticImport> dropLosingExactStaticImports() {
    Map<String, Set<StaticImport>> importsByMemberName = new LinkedHashMap<>();
    for (ImportStatement importStatement : imports) {
      if (importStatement instanceof StaticImport staticImport && staticImport.isExact()) {
        importsByMemberName
            .computeIfAbsent(staticImport.getMemberName(), key -> new LinkedHashSet<>())
            .add(staticImport);
      }
    }
    Set<StaticImport> droppedStaticImports = new LinkedHashSet<>();
    for (Entry<String, Set<StaticImport>> memberImports : importsByMemberName.entrySet()) {
      droppedStaticImports.addAll(
          dropLosersOfAmbiguousMember(memberImports.getKey(), memberImports.getValue()));
    }
    return droppedStaticImports;
  }

  /**
   * Drops the losing exact static imports of one member name when it is ambiguous: the
   * deterministic first in sorted order survives, every other import of the same member name is
   * dropped and logged.
   *
   * @param memberName the shared member name
   * @param memberImports the exact static imports binding that member name
   * @return the losing imports, empty when the member name is unambiguous
   */
  private Set<StaticImport> dropLosersOfAmbiguousMember(
      String memberName, Set<StaticImport> memberImports) {
    if (memberImports.size() <= 1) {
      return Set.of();
    }
    List<StaticImport> sorted =
        memberImports.stream()
            .sorted(Comparator.comparing(ImportStatement::getFullyQualifiedName))
            .toList();
    StaticImport survivor = sorted.get(0);
    List<StaticImport> losers = sorted.subList(1, sorted.size());
    losers.forEach(
        loser ->
            logger.debug(
                "Dropping import static %s: member '%s' is already imported from '%s', which"
                    + " takes precedence in sorted order; references to '%s' render"
                    + " owner-qualified or fully qualified",
                loser.getFullyQualifiedName(),
                memberName,
                survivor.getType().getRawQualifiedName(),
                loser.getType().getRawQualifiedName()));
    return new LinkedHashSet<>(losers);
  }

  /**
   * Computes the simple type names used with more than one distinct qualified name, together with
   * the winner metadata: the first single-type import in sorted order wins each colliding simple
   * name and may remain unqualified; other usages must be fully qualified.
   */
  private CollidingSimpleNames computeCollidingSimpleNames() {
    CollidingSimpleNames result = new CollidingSimpleNames();
    Set<ImportStatement> sortedImports = sortImports(imports);
    typeUsageBySimpleName.forEach(
        (simpleName, qualifiedNames) -> {
          if (qualifiedNames.size() > 1) {
            result.add(simpleName);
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
      Set<ImportStatement> imports, String simpleName) {
    return imports.stream()
        .filter(RegularImport.class::isInstance)
        .map(RegularImport.class::cast)
        .filter(value -> innermostSimpleName(value.getType()).equals(simpleName))
        .findFirst();
  }

  private void trackTypeUsage(TypeName type) {
    if (type == null || type instanceof TypeNamePrimitive || type instanceof TypeNameVariable) {
      return;
    }
    if (type instanceof TypeNameWildcard wildcard) {
      wildcard.getBound().ifPresent(this::trackTypeUsage);
    } else if (type instanceof TypeNameArray arrayType) {
      trackTypeUsage(arrayType.getTypeOfArray());
    } else if (type instanceof TypeNameGeneric genericType) {
      trackTypeUsage(genericType.getRawType());
      genericType.getInnerTypeArguments().forEach(this::trackTypeUsage);
    } else {
      typeUsageBySimpleName
          .computeIfAbsent(innermostSimpleName(type), key -> new LinkedHashSet<>())
          .add(type.getRawQualifiedName());
    }
  }

  /**
   * Indexes the exact static import owners by member name: the binding metadata the resolution
   * needs to decide whether a simple member name binds to the intended owner.
   *
   * @param imports effective imports of the compilation unit
   * @return owner qualified names indexed by exact-imported member name
   */
  private static Map<String, Set<String>> indexExactStaticOwnersByMember(
      Set<ImportStatement> imports) {
    Map<String, Set<String>> result = new LinkedHashMap<>();
    for (ImportStatement importStatement : imports) {
      if (importStatement instanceof StaticImport staticImport && staticImport.isExact()) {
        result
            .computeIfAbsent(staticImport.getMemberName(), key -> new LinkedHashSet<>())
            .add(staticImport.getType().getRawQualifiedName());
      }
    }
    return result;
  }

  /**
   * Indexes the owners of static-imports-on-demand: the binding metadata the resolution needs to
   * decide whether a member can only come from one owner.
   *
   * @param imports effective imports of the compilation unit
   * @return owner qualified names of static-imports-on-demand
   */
  private static Set<String> indexWildcardStaticOwners(Set<ImportStatement> imports) {
    Set<String> result = new LinkedHashSet<>();
    for (ImportStatement importStatement : imports) {
      if (importStatement instanceof StaticImport staticImport && staticImport.isWildcard()) {
        result.add(staticImport.getType().getRawQualifiedName());
      }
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
  public static final class CollidingSimpleNames extends AbstractSet<String> {
    private final Set<String> simpleNames = new LinkedHashSet<>();
    private final Map<String, String> winningTypes = new HashMap<>();

    /** Creates an empty collision result. */
    public CollidingSimpleNames() {
      // stateless construction — collisions are collected through add/addWinner
    }

    /**
     * Creates a copy of the given collision result, carrying the same simple names and winner
     * metadata.
     *
     * @param source the collision result to copy
     */
    public CollidingSimpleNames(CollidingSimpleNames source) {
      simpleNames.addAll(source.simpleNames);
      winningTypes.putAll(source.winningTypes);
    }

    private void addWinner(String simpleName, String qualifiedName) {
      winningTypes.put(simpleName, qualifiedName);
    }

    @Override
    public boolean add(String simpleName) {
      return simpleNames.add(simpleName);
    }

    @Override
    public Iterator<String> iterator() {
      return simpleNames.iterator();
    }

    @Override
    public int size() {
      return simpleNames.size();
    }

    /**
     * Whether the given type must be referenced by its full qualified name because its simple name
     * collides and the type does not win the collision.
     *
     * @param type type to check
     * @return true when full qualification is required
     */
    public boolean useFullQualifiedName(TypeName type) {
      return contains(innermostSimpleName(type)) && !canUseSimpleName(type);
    }

    /**
     * Returns whether the type may use its simple name despite the collision.
     *
     * @param type type to check
     * @return true for the collision winner
     */
    public boolean canUseSimpleName(TypeName type) {
      String winner = winningTypes.get(innermostSimpleName(type));
      return Objects.equals(winner, type.getRawQualifiedName());
    }

    @Override
    public boolean equals(Object other) {
      // Set-contract equality on the collision names; the winner metadata is derived state
      return simpleNames.equals(other);
    }

    @Override
    public int hashCode() {
      return simpleNames.hashCode();
    }
  }
}

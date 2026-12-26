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

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.javahelpers.codegen.ImportMemberLookup;
import org.javahelpers.codegen.logging.ProcessingLogger;
import org.javahelpers.codegen.model.imports.ImportStatement;
import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.codegen.util.ImportCollector.CollidingSimpleNames;

/**
 * Explicit rendering resolution for the imports of one generated compilation unit.
 *
 * <p>Import emission and reference rendering are consequences of the binding decisions captured
 * here, so a backend never infers correctness from the physical import list alone. The resolution
 * answers for every structured static-method reference whether it must be rendered unqualified
 * ({@code of()}), owner-qualified ({@code Factory.of()}) or fully qualified ({@code
 * alpha.Factory.of()}), and for every type reference whether it may use the simple name or must be
 * fully qualified.
 */
public final class ImportResolution {

  /** Rendering decision for one type reference. */
  public enum TypeRendering {
    /** The simple type name is unambiguous or won its collision: render {@code Factory}. */
    UNQUALIFIED,
    /** The simple type name collides and another type won it: render {@code alpha.Factory}. */
    FULLY_QUALIFIED
  }

  /** Rendering decision for one static-method reference. */
  public enum StaticMethodRendering {
    /** The simple member name is bound to the intended owner: render {@code of()}. */
    UNQUALIFIED,
    /** The owner simple name is unambiguous: render {@code Factory.of()}. */
    OWNER_QUALIFIED,
    /** Even the owner simple name collides: render {@code alpha.Factory.of()}. */
    FULLY_QUALIFIED
  }

  private final Set<ImportStatement> imports;
  private final CollidingSimpleNames collisions;
  private final Map<String, Set<String>> exactStaticOwnersByMember;
  private final Set<String> wildcardStaticOwners;
  private final ImportMemberLookup memberLookup;
  private final String usagePackageName;
  private final ProcessingLogger logger;
  private final Set<DeclaredMemberCollisionAnalyzer.DeclaredMethod> declaredMethods;
  private final Set<String> loggedDecisions = new LinkedHashSet<>();

  /**
   * Creates a resolution from the effective imports and the binding metadata computed by {@link
   * ImportCollector}. The resolution is a pure result record: all computation happens in the
   * collector, this type only carries the outcome and answers rendering questions from it.
   *
   * @param imports effective imports of the compilation unit after collision filtering
   * @param collisions colliding simple type names with winner metadata
   * @param exactStaticOwnersByMember owners of exact static imports indexed by member name
   * @param wildcardStaticOwners owners of static-imports-on-demand
   */
  public ImportResolution(
      Set<ImportStatement> imports,
      CollidingSimpleNames collisions,
      Map<String, Set<String>> exactStaticOwnersByMember,
      Set<String> wildcardStaticOwners) {
    this(
        imports,
        collisions,
        exactStaticOwnersByMember,
        wildcardStaticOwners,
        ImportMemberLookup.unavailable(),
        "",
        null);
  }

  /**
   * Creates a resolution with host-backed member lookup for wildcard binding decisions.
   *
   * @param imports effective imports of the compilation unit after collision filtering
   * @param collisions colliding simple type names with winner metadata
   * @param exactStaticOwnersByMember owners of exact static imports indexed by member name
   * @param wildcardStaticOwners owners of static-imports-on-demand
   * @param memberLookup host lookup for static members exposed through wildcard imports
   * @param usagePackageName package of the generated type using the imports
   * @param logger logger receiving debug output for fallback rendering decisions, may be null
   */
  public ImportResolution(
      Set<ImportStatement> imports,
      CollidingSimpleNames collisions,
      Map<String, Set<String>> exactStaticOwnersByMember,
      Set<String> wildcardStaticOwners,
      ImportMemberLookup memberLookup,
      String usagePackageName,
      ProcessingLogger logger) {
    this(
        imports,
        collisions,
        exactStaticOwnersByMember,
        wildcardStaticOwners,
        memberLookup,
        usagePackageName,
        logger,
        Set.of());
  }

  /**
   * Creates a resolution with host-backed lookup, debug diagnostics and declared-member hiding.
   *
   * @param imports effective imports of the compilation unit after collision filtering
   * @param collisions colliding simple type names with winner metadata
   * @param exactStaticOwnersByMember owners of exact static imports indexed by member name
   * @param wildcardStaticOwners owners of static-imports-on-demand
   * @param memberLookup host lookup for static members exposed through wildcard imports
   * @param usagePackageName package of the generated type using the imports
   * @param logger logger receiving debug output for fallback rendering decisions, may be null
   * @param declaredMethods methods declared in the generated compilation unit with lexical type
   *     paths, hiding same-named static imports in their scopes
   */
  public ImportResolution(
      Set<ImportStatement> imports,
      CollidingSimpleNames collisions,
      Map<String, Set<String>> exactStaticOwnersByMember,
      Set<String> wildcardStaticOwners,
      ImportMemberLookup memberLookup,
      String usagePackageName,
      ProcessingLogger logger,
      Set<DeclaredMemberCollisionAnalyzer.DeclaredMethod> declaredMethods) {
    this.imports = ImportCollector.sortImports(imports);
    this.collisions = new CollidingSimpleNames(collisions);
    this.exactStaticOwnersByMember = new LinkedHashMap<>(exactStaticOwnersByMember);
    this.wildcardStaticOwners = new LinkedHashSet<>(wildcardStaticOwners);
    this.memberLookup = memberLookup;
    this.usagePackageName = usagePackageName;
    this.logger = logger;
    this.declaredMethods = declaredMethods;
  }

  /**
   * Returns the effective imports of the compilation unit.
   *
   * @return effective imports, sorted static-first and alphabetically
   */
  public Set<ImportStatement> getImports() {
    return new LinkedHashSet<>(imports);
  }

  /**
   * Returns the colliding simple type names with winner metadata.
   *
   * @return type simple-name collisions
   */
  public CollidingSimpleNames getCollisions() {
    return new CollidingSimpleNames(collisions);
  }

  /**
   * Resolves how a structured static-method reference must be rendered.
   *
   * <p>The simple member name binds to the intended owner only when exactly one exact static import
   * for that member exists in the compilation unit and it points at the reference owner — exact
   * imports win over any static-import-on-demand per Java precedence. Multiple exact owners make
   * the unqualified member unusable, so the reference falls back to owner qualification or, when
   * the owner simple name itself collides, full qualification.
   *
   * @param owner type declaring the static method
   * @param memberName simple name of the static method
   * @return rendering decision for the reference
   */
  public StaticMethodRendering resolveStaticMethod(TypeName owner, String memberName) {
    return resolveStaticMethod(owner, memberName, List.of());
  }

  /**
   * Resolves how a structured static-method reference must be rendered at a usage site inside the
   * given lexical type path. A method declared in the generated compilation unit hides the
   * static-imported simple name in its own scope and lexically nested scopes, so the reference
   * falls back to owner-qualified or fully qualified rendering there.
   *
   * @param owner type declaring the static method
   * @param memberName simple name of the static method
   * @param usageTypePath lexical type path of the usage site, outermost type first
   * @return rendering decision for the reference
   */
  public StaticMethodRendering resolveStaticMethod(
      TypeName owner, String memberName, List<String> usageTypePath) {
    boolean hidden =
        declaredMethods.stream()
            .anyMatch(method -> method.name().equals(memberName) && method.hidesIn(usageTypePath));
    if (hidden) {
      StaticMethodRendering fallback =
          collisions.useFullQualifiedName(owner)
              ? StaticMethodRendering.FULLY_QUALIFIED
              : StaticMethodRendering.OWNER_QUALIFIED;
      debugFallback(owner, memberName, fallback);
      return fallback;
    }
    String ownerName = owner.getRawQualifiedName();
    Set<String> exactOwners = exactStaticOwnersByMember.getOrDefault(memberName, Set.of());
    if (exactOwners.size() == 1) {
      // A unique exact import binds the simple name even when wildcard imports expose the same
      // member, because exact static imports win over static-import-on-demand in Java precedence.
      if (exactOwners.contains(ownerName)) {
        return StaticMethodRendering.UNQUALIFIED;
      }
    } else if (exactOwners.isEmpty()) {
      Set<String> providers = wildcardProviders(memberName);
      if (providers.size() == 1 && providers.contains(ownerName)) {
        // Exactly one wildcard owner can provide the member, so unqualified usage cannot become
        // ambiguous through imports. Host lookup filters members that are inaccessible or absent;
        // unresolvable owners stay potential providers, matching the conservative behavior
        // without host information.
        return StaticMethodRendering.UNQUALIFIED;
      }
    }
    StaticMethodRendering fallback =
        collisions.useFullQualifiedName(owner)
            ? StaticMethodRendering.FULLY_QUALIFIED
            : StaticMethodRendering.OWNER_QUALIFIED;
    debugFallback(owner, memberName, fallback);
    return fallback;
  }

  private void debugFallback(TypeName owner, String memberName, StaticMethodRendering rendering) {
    if (logger == null) {
      return;
    }
    String key = owner.getRawQualifiedName() + "." + memberName;
    if (loggedDecisions.add(key)) {
      logger.debug(
          "Static method reference %s renders %s: no unambiguous simple-name binding exists",
          key, rendering);
    }
  }

  private Set<String> wildcardProviders(String memberName) {
    Set<String> providers = new LinkedHashSet<>();
    for (String wildcardOwner : wildcardStaticOwners) {
      Optional<Set<String>> methods =
          memberLookup.findImportableStaticMethods(wildcardOwner, usagePackageName);
      if (methods.isEmpty() || methods.get().contains(memberName)) {
        providers.add(wildcardOwner);
      }
    }
    return providers;
  }

  /**
   * Resolves how a type reference must be rendered. Unlike static-method references there is no
   * owner-qualified middle tier: a type either keeps its simple name or must be fully qualified,
   * because types are not members of an owner.
   *
   * @param type referenced type
   * @return rendering decision for the type reference
   */
  public TypeRendering resolveType(TypeName type) {
    return collisions.useFullQualifiedName(type)
        ? TypeRendering.FULLY_QUALIFIED
        : TypeRendering.UNQUALIFIED;
  }
}

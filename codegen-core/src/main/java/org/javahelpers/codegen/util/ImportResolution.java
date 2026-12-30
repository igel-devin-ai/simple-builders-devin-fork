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

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import org.apache.commons.lang3.Strings;
import org.javahelpers.codegen.model.annotation.InterfaceName;
import org.javahelpers.codegen.model.imports.ImportStatement;
import org.javahelpers.codegen.model.type.TypeName;
import org.javahelpers.codegen.model.type.TypeNameNested;
import org.javahelpers.codegen.model.type.TypeNamePrimitive;
import org.javahelpers.codegen.model.type.TypeNameVariable;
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
 *
 * <p>Static-method rendering additionally depends on the lexical position of the usage, because a
 * method declared in the generated compilation unit hides a static-imported member of the same
 * simple name in its own scope and lexically nested scopes. The same reference can therefore render
 * differently in two methods of one unit:
 *
 * <pre>{@code
 * import static alpha.Factory.of;
 *
 * class Dto {
 *   void outer() {
 *     Object value = of();            // binds the import — nothing hides it here
 *   }
 *   class Nested {
 *     String of() { return "x"; }     // hides the import in Nested's scope
 *     void inner() {
 *       Object value = Factory.of();  // must render qualified HERE
 *     }
 *   }
 * }
 * }</pre>
 *
 * <p>The usage type path passed to {@link #renderStaticMethodReference(TypeName, String,
 * java.util.List)} is the minimal encoding of that position — the chain of type names from the root
 * type to the usage scope, outermost first — matched structurally against the hiding declaration's
 * position.
 */
public final class ImportResolution {

  /** Rendering decision for one static-method reference. */
  enum StaticMethodRendering {
    /** The simple member name is bound to the intended owner: render {@code of()}. */
    UNQUALIFIED,
    /** The owner simple name is unambiguous: render {@code Factory.of()}. */
    OWNER_QUALIFIED,
    /** Even the owner simple name collides: render {@code alpha.Factory.of()}. */
    FULLY_QUALIFIED
  }

  private final Set<ImportStatement> imports;
  private final CollidingSimpleNames collisions;
  private final Set<DeclaredMemberCollisionAnalyzer.DeclaredMethod> declaredMethods;
  private final ImportFacts facts;

  /**
   * Creates a resolution from the effective imports and the unit facts computed by {@link
   * ImportCollector}. The resolution is a pure result record: all computation happens in the
   * collector, this type only carries the outcome and answers rendering questions from it. Every
   * lookup index is derived from the final import set once, in {@link ImportFacts}.
   *
   * @param imports effective imports of the compilation unit after collision filtering
   * @param collisions colliding simple type names with winner metadata
   * @param declaredMembers members declared in the generated compilation unit: the unit package,
   *     methods for hiding analysis and types for in-unit referenceability
   * @param categories the effective imports split by binding kind, split once by the collector
   */
  ImportResolution(
      Set<ImportStatement> imports,
      CollidingSimpleNames collisions,
      DeclaredMemberCollisionAnalyzer.DeclaredMembers declaredMembers,
      ImportCategories categories) {
    this.imports = ImportCollector.sortImports(imports);
    this.collisions = new CollidingSimpleNames(collisions);
    this.declaredMethods = declaredMembers.methods();
    this.facts =
        ImportFacts.of(
            categories,
            declaredMembers.packageName(),
            declaredMembers.typesBySimpleName().values());
  }

  /**
   * Everything the resolution answers questions from, indexed once: the lookup structures derived
   * from the final import set plus the java simple-name visibility facts beyond it. A type renders
   * by simple name only when referenceable — through an exact import of it, a wildcard import of
   * its package, its presence in the compilation unit's own package or {@code java.lang}, or its
   * declaration inside the unit itself. The static-member indexes mirror the surviving static
   * imports: losing exact candidates are dropped before resolution construction, so the surviving
   * exact static import per member is the binding winner.
   *
   * @param unitPackage package of the generated compilation unit
   * @param declaredUnitTypes types declared inside the generated compilation unit
   * @param exactImportedTypeNames qualified names of exact type imports
   * @param wildcardImportedPackages packages of wildcard type imports
   * @param exactStaticOwnersByMember surviving exact static owner indexed by member name
   * @param wildcardStaticOwners owners of star static imports
   */
  record ImportFacts(
      String unitPackage,
      Collection<TypeName> declaredUnitTypes,
      Set<String> exactImportedTypeNames,
      Set<String> wildcardImportedPackages,
      Map<String, String> exactStaticOwnersByMember,
      Set<String> wildcardStaticOwners) {

    static ImportFacts of(
        ImportCategories categories, String unitPackage, Collection<TypeName> declaredUnitTypes) {
      Set<String> exactTypes = new LinkedHashSet<>();
      categories
          .exactRegularImports()
          .forEach(regularImport -> exactTypes.add(regularImport.getFullyQualifiedName()));
      Set<String> wildcardPackages = new LinkedHashSet<>();
      categories
          .starRegularImports()
          .forEach(regularImport -> wildcardPackages.add(regularImport.getPackageName()));
      Map<String, String> exactStaticOwners = new LinkedHashMap<>();
      categories
          .exactStaticImports()
          .forEach(
              staticImport ->
                  exactStaticOwners.putIfAbsent(
                      staticImport.getMemberName(), staticImport.getType().getRawQualifiedName()));
      Set<String> wildcardStaticOwners = new LinkedHashSet<>();
      categories
          .starStaticImports()
          .forEach(
              staticImport ->
                  wildcardStaticOwners.add(staticImport.getType().getRawQualifiedName()));
      return new ImportFacts(
          unitPackage,
          declaredUnitTypes,
          exactTypes,
          wildcardPackages,
          exactStaticOwners,
          wildcardStaticOwners);
    }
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
   * Resolves how a structured static-method reference must be rendered.
   *
   * <p>The collector has already dropped losing exact imports. The winning owner may use the
   * unqualified member, taking precedence over star static imports. References to losing owners use
   * owner qualification, or full qualification when the owner simple name collides. Without an
   * exact import, a single wildcard owner may supply the unqualified member.
   *
   * @param owner type declaring the static method
   * @param memberName simple name of the static method
   * @return rendering decision for the reference
   */
  StaticMethodRendering resolveStaticMethod(TypeName owner, String memberName) {
    return resolveStaticMethod(owner, memberName, TypePath.empty());
  }

  /**
   * Resolves how a structured static-method reference at a usage site must be rendered. A method
   * declared in the generated compilation unit hides the static-imported member in its own scope
   * and lexically nested scopes, so a usage inside such a scope can never bind the unqualified
   * member even when its import wins or a wildcard covers it.
   *
   * @param owner type declaring the static method
   * @param memberName simple name of the static method
   * @param usageTypePath lexical position of the usage site
   * @return rendering decision for the reference
   */
  StaticMethodRendering resolveStaticMethod(
      TypeName owner, String memberName, TypePath usageTypePath) {
    boolean hidden =
        declaredMethods.stream()
            .anyMatch(method -> method.name().equals(memberName) && method.hidesIn(usageTypePath));
    if (hidden) {
      return isFullyQualified(owner)
          ? StaticMethodRendering.FULLY_QUALIFIED
          : StaticMethodRendering.OWNER_QUALIFIED;
    }
    String ownerName = owner.getRawQualifiedName();
    String exactOwner = facts.exactStaticOwnersByMember().get(memberName);
    if (ownerName.equals(exactOwner)) {
      return StaticMethodRendering.UNQUALIFIED;
    }
    if (exactOwner == null && facts.wildcardStaticOwners().contains(ownerName)) {
      // A star static import of this exact owner makes the member legally referenceable
      // unqualified. Whether another wildcard owner also provides the member is not decidable
      // without host knowledge; the exact-import layer or an explicit user import resolves such
      // pathological ambiguity, matching how hand-written code uses star imports.
      return StaticMethodRendering.UNQUALIFIED;
    }
    if (!isFullyQualified(owner)) {
      return StaticMethodRendering.OWNER_QUALIFIED;
    }
    return StaticMethodRendering.FULLY_QUALIFIED;
  }

  /**
   * Renders a structured static-method reference using the resolved import bindings.
   *
   * @param owner type declaring the static method
   * @param memberName simple name of the static method
   * @return source representation without owner type arguments
   */
  public String renderStaticMethodReference(TypeName owner, String memberName) {
    return renderStaticMethodReference(owner, memberName, TypePath.empty());
  }

  /**
   * Renders a structured static-method reference at a usage site using the resolved import
   * bindings.
   *
   * @param owner type declaring the static method
   * @param memberName simple name of the static method
   * @param usageTypePath lexical position of the usage site
   * @return source representation without owner type arguments
   */
  public String renderStaticMethodReference(
      TypeName owner, String memberName, TypePath usageTypePath) {
    return switch (resolveStaticMethod(owner, memberName, usageTypePath)) {
      case UNQUALIFIED -> memberName;
      case OWNER_QUALIFIED -> owner.getSimpleName() + "." + memberName;
      case FULLY_QUALIFIED -> owner.getRawQualifiedName() + "." + memberName;
    };
  }

  /**
   * Rewrites an owner-qualified reference string like {@code "Collections.emptyList()"} when the
   * owner type collides and must be fully qualified, otherwise returns it unchanged. Used for the
   * legacy form of static references that is stored as a plain string and does not participate in
   * static imports.
   *
   * @param owner type declaring the static member
   * @param ownerQualifiedAccess reference string starting with the owner's simple name
   * @return the reference, fully qualified on owner collision
   */
  public String qualifyStaticAccessIfColliding(TypeName owner, String ownerQualifiedAccess) {
    String simplePrefix = owner.getSimpleName() + ".";
    if (!ownerQualifiedAccess.startsWith(simplePrefix) || !isFullyQualified(owner)) {
      return ownerQualifiedAccess;
    }
    return owner.getRawQualifiedName()
        + "."
        + ownerQualifiedAccess.substring(simplePrefix.length());
  }

  /**
   * Whether a type reference must be fully qualified instead of using its imported simple name.
   *
   * @param type referenced type
   * @return true when another type wins the simple name or no import can disambiguate it
   */
  public boolean isFullyQualified(TypeName type) {
    if (type instanceof TypeNamePrimitive || type instanceof TypeNameVariable) {
      // primitives and type variables are no reference types: never imported, never qualified
      return false;
    } else if (collisions.isFullyQualified(type)) {
      return true;
    }
    return !isSimpleNameReferenceable(type);
  }

  // Java simple-name visibility, independent of the autoImports mode: a type renders by simple
  // name only when something makes it referenceable — an exact import of it, a wildcard import of
  // its package, the unit's own package, java.lang, or its declaration inside the unit itself.
  // The modes differ only in what the collector emits as imports: with automatic import creation
  // every used winner type becomes referenceable through its import, without it only user-declared
  // imports count. Nested types inherit the referenceability of their enclosing type, since the
  // import always names the outermost type.
  private boolean isSimpleNameReferenceable(TypeName type) {
    for (TypeName current = type; current != null; current = enclosingTypeOf(current)) {
      if (isSimpleNameReferenceable(current.getPackageName(), current.getRawQualifiedName())) {
        return true;
      }
    }
    return false;
  }

  private static TypeName enclosingTypeOf(TypeName type) {
    return type instanceof TypeNameNested nested ? nested.getEnclosingType() : null;
  }

  private boolean isSimpleNameReferenceable(String packageName, String qualifiedName) {
    if (Strings.CI.equals(packageName, "java.lang")
        || Strings.CI.equals(packageName, facts.unitPackage())) {
      return true;
    }
    for (TypeName declared : facts.declaredUnitTypes()) {
      if (declared.getRawQualifiedName().equals(qualifiedName)) {
        return true;
      }
    }
    return facts.exactImportedTypeNames().contains(qualifiedName)
        || facts.wildcardImportedPackages().contains(packageName);
  }

  Set<String> getCollidingSimpleNames() {
    return collisions.getSimpleNames();
  }

  /**
   * Whether an interface reference must use its qualified name.
   *
   * @param type interface reference
   * @return true when its simple name does not win the collision
   */
  public boolean isFullyQualified(InterfaceName type) {
    if (collisions.isFullyQualified(type.getSimpleName(), type.getRawQualifiedName())) {
      return true;
    }
    return !isSimpleNameReferenceable(type.getPackageName(), type.getRawQualifiedName());
  }
}

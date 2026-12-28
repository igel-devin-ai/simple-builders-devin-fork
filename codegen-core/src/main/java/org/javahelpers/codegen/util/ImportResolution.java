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
import java.util.Map;
import java.util.Set;
import org.javahelpers.codegen.model.annotation.InterfaceName;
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
  private final Map<String, String> exactStaticOwnersByMember;
  private final Set<String> wildcardStaticOwners;

  /**
   * Creates a resolution from the effective imports and the binding metadata computed by {@link
   * ImportCollector}. The resolution is a pure result record: all computation happens in the
   * collector, this type only carries the outcome and answers rendering questions from it.
   *
   * @param imports effective imports of the compilation unit after collision filtering
   * @param collisions colliding simple type names with winner metadata
   * @param exactStaticOwnersByMember winning exact static owner indexed by member name
   * @param wildcardStaticOwners owners of static-imports-on-demand
   */
  ImportResolution(
      Set<ImportStatement> imports,
      CollidingSimpleNames collisions,
      Map<String, String> exactStaticOwnersByMember,
      Set<String> wildcardStaticOwners) {
    this.imports = ImportCollector.sortImports(imports);
    this.collisions = new CollidingSimpleNames(collisions);
    this.exactStaticOwnersByMember = new LinkedHashMap<>(exactStaticOwnersByMember);
    this.wildcardStaticOwners = new LinkedHashSet<>(wildcardStaticOwners);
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
   * unqualified member, taking precedence over static-imports-on-demand. References to losing
   * owners use owner qualification, or full qualification when the owner simple name collides.
   * Without an exact import, a single wildcard owner may supply the unqualified member.
   *
   * @param owner type declaring the static method
   * @param memberName simple name of the static method
   * @return rendering decision for the reference
   */
  public StaticMethodRendering resolveStaticMethod(TypeName owner, String memberName) {
    String ownerName = owner.getRawQualifiedName();
    String exactOwner = exactStaticOwnersByMember.get(memberName);
    if (ownerName.equals(exactOwner)) {
      return StaticMethodRendering.UNQUALIFIED;
    }
    if (exactOwner == null
        && wildcardStaticOwners.size() == 1
        && wildcardStaticOwners.contains(ownerName)) {
      // Without any exact import, a single wildcard owner is the only possible provider of the
      // simple name, so unqualified usage cannot become ambiguous through imports. Whether the
      // member exists and is accessible is verified by host member lookup in later stages; an
      // absent member fails compilation in qualified rendering just as it would unqualified.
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
    return switch (resolveStaticMethod(owner, memberName)) {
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
    return collisions.isFullyQualified(type);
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
    return collisions.isFullyQualified(type.getSimpleName(), type.getRawQualifiedName());
  }
}

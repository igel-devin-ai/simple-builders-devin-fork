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
package org.javahelpers.simple.builders.processor;

import static com.google.testing.compile.CompilationSubject.assertThat;
import static org.javahelpers.simple.builders.processor.testing.ProcessorTestUtils.compile;
import static org.javahelpers.simple.builders.processor.testing.ProcessorTestUtils.loadGeneratedSource;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.testing.compile.Compilation;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.tools.JavaFileObject;
import org.javahelpers.codegen.testing.CodegenTestUtils;
import org.javahelpers.codegen.testing.ProcessorAsserts;
import org.javahelpers.simple.builders.processor.testing.ProcessorTestUtils;
import org.junit.jupiter.api.Test;

/**
 * Comprehensive integration test that verifies ALL builder features are generated correctly.
 *
 * <p>This test uses a DTO with every possible feature combination and verifies that the generated
 * builder contains all expected methods. This test MUST FAIL when new features are added but not
 * included in the verification.
 *
 * <p>Features tested:
 *
 * <ul>
 *   <li>Basic field setters
 *   <li>Field suppliers ({@code Supplier<T>})
 *   <li>Field consumers ({@code Consumer<T>})
 *   <li>Builder consumers ({@code Consumer<Builder<T>>})
 *   <li>VarArgs helpers for collections
 *   <li>String format helpers
 *   <li>Add to collection helpers (addToFieldName)
 *   <li>Unboxed optional helpers
 *   <li>ArrayList/HashSet/HashMap builders
 *   <li>Nested DTO builders
 *   <li>Update helpers ({@code UnaryOperator<T>})
 *   <li>Conditional helpers
 *   <li>With interface
 * </ul>
 */
class ComprehensiveFeatureIntegrationTest {

  @Test
  void allFeatures_generatedCorrectly() {
    Compilation compilation = compile(addressDto(), personDto());
    assertThat(compilation).succeeded();

    String generatedCode = loadGeneratedSource(compilation, "PersonDtoBuilder");

    // After intentional generation changes, update the expectation resource by temporarily
    // uncommenting this line and running the test once:
    // CodegenTestUtils.writeResourceAsString(
    //     ComprehensiveFeatureIntegrationTest.class, "PersonDtoBuilder.java.expected",
    // generatedCode);

    // This test uses full code comparison to ensure ALL features are generated.
    // When a new feature is added, the expectation resource MUST be updated or the test will fail.
    // This will catch when new features like addToFieldName are added but not included here.
    // The expectation lives in a resource file so the whole generated file can be compared
    // without hitting the javac limit of 64 KB for string constants in inline text blocks.
    String expectedCode =
        CodegenTestUtils.loadResourceAsString(
            ComprehensiveFeatureIntegrationTest.class, "PersonDtoBuilder.java.expected");

    ProcessorAsserts.assertNormalizedEquals(
        expectedCode,
        generatedCode,
        "Generated code does not match expected. This comprehensive test ensures all features "
            + "are correctly generated. If this fails after adding a new feature, the expectation "
            + "resource MUST be updated to include the new feature!");
  }

  /**
   * Verifies that the direct setter is the last overload of its property name for every field.
   * Consumers that resolve overloaded builder methods last-wins (e.g. MapStruct's builder
   * detection) rely on this order to bind the plain setter.
   */
  @Test
  void directSetters_emittedAfterHelperOverloads() {
    Compilation compilation = compile(addressDto(), personDto());
    assertThat(compilation).succeeded();

    String generatedCode = loadGeneratedSource(compilation, "PersonDtoBuilder");

    assertDirectSetterEmittedLast(generatedCode, "name", "String ");
    assertDirectSetterEmittedLast(generatedCode, "age", "int ");
    assertDirectSetterEmittedLast(generatedCode, "email", "Optional<String> ");
    assertDirectSetterEmittedLast(generatedCode, "nicknames", "List<String> ");
    assertDirectSetterEmittedLast(generatedCode, "tags", "Set<String> ");
    assertDirectSetterEmittedLast(generatedCode, "metadata", "Map<String, AddressDto> ");
    assertDirectSetterEmittedLast(generatedCode, "address", "AddressDto ");
    assertDirectSetterEmittedLast(generatedCode, "previousAddresses", "List<AddressDto> ");
    assertDirectSetterEmittedLast(generatedCode, "phoneNumbers", "LinkedList<String> ");
  }

  private static void assertDirectSetterEmittedLast(
      String generatedCode, String property, String expectedParameterPrefix) {
    Pattern overloadPattern =
        Pattern.compile("public PersonDtoBuilder " + property + "\\(([^)]*)\\)");
    Matcher matcher = overloadPattern.matcher(generatedCode);
    int overloadCount = 0;
    String lastParameters = "";
    while (matcher.find()) {
      overloadCount++;
      lastParameters = matcher.group(1);
    }
    assertTrue(
        overloadCount > 1,
        "expected multiple '" + property + "' overloads, found " + overloadCount);
    assertTrue(
        lastParameters.startsWith(expectedParameterPrefix),
        "expected last '"
            + property
            + "' overload to be the direct setter ("
            + expectedParameterPrefix
            + "...), but was ("
            + lastParameters
            + ")");
  }

  private static JavaFileObject addressDto() {
    return ProcessorTestUtils.forSource(
        """
        package test;
        @org.javahelpers.simple.builders.core.annotations.SimpleBuilder
        public class AddressDto {
          private final String street;
          private final String city;
          public AddressDto(String street, String city) {
            this.street = street;
            this.city = city;
          }
          public String getStreet() { return street; }
          public String getCity() { return city; }
        }
        """);
  }

  private static JavaFileObject personDto() {
    return ProcessorTestUtils.forSource(
        """
        package test;
        import java.util.LinkedList;
        import java.util.List;
        import java.util.Set;
        import java.util.Map;
        import java.util.Optional;
        import org.javahelpers.simple.builders.core.annotations.SimpleBuilder;
        import org.javahelpers.simple.builders.core.annotations.Default;

        @SimpleBuilder
        public class PersonDto {
          private final String name;
          private final int age;
          private final Optional<String> email;
          private final List<String> nicknames;
          private final Set<String> tags;
          private final Map<String, AddressDto> metadata;
          private final AddressDto address;
          private final List<AddressDto> previousAddresses;
          private final LinkedList<String> phoneNumbers;

          public PersonDto(String name, int age,
                           @Default("Optional.empty()") Optional<String> email,
                           List<String> nicknames, Set<String> tags,
                           Map<String, AddressDto> metadata, AddressDto address,
                           List<AddressDto> previousAddresses,
                           LinkedList<String> phoneNumbers) {
            this.name = name;
            this.age = age;
            this.email = email;
            this.nicknames = nicknames;
            this.tags = tags;
            this.metadata = metadata;
            this.address = address;
            this.previousAddresses = previousAddresses;
            this.phoneNumbers = phoneNumbers;
          }

          public String getName() { return name; }
          public int getAge() { return age; }
          public Optional<String> getEmail() { return email; }
          public List<String> getNicknames() { return nicknames; }
          public Set<String> getTags() { return tags; }
          public Map<String, AddressDto> getMetadata() { return metadata; }
          public AddressDto getAddress() { return address; }
          public List<AddressDto> getPreviousAddresses() { return previousAddresses; }
          public LinkedList<String> getPhoneNumbers() { return phoneNumbers; }
        }
        """);
  }
}

---
applyTo: "**/src/test/java/**/*.java"
---

# JUnit 5 Test Instructions

- The shared sample project is `sample-repo/` (Java 21, Maven, JUnit Jupiter 5.11.4 via `junit-jupiter` in `sample-repo/pom.xml`). Run tests with `cd sample-repo && mvn -q test`.
- Place test classes under `sample-repo/src/test/java/` in the same package as the class under test, for example `com.example.expensetracker`, and name them `<ClassName>Test`.
- Use JUnit Jupiter APIs from `org.junit.jupiter.api` for tests.
- Import assertion methods statically from `org.junit.jupiter.api.Assertions`.
- Use `@Test` for test methods and `@BeforeEach` or `@AfterEach` for per-test setup and cleanup.
- Keep test classes and test methods package-private unless public visibility is required.
- Use descriptive methods named after the behavior under test, such as `methodReturnsExpectedValue`.
- Use a clear arrange-act-assert structure with local variables for expected and actual values.
- Prefer focused assertions; use `assertThrows` for expected exceptions and `assertAll` only when grouped checks belong to the same scenario.
- Use `@ParameterizedTest` and `@MethodSource`, `@CsvSource`, or `@ValueSource` for concise data-driven cases.
- Do not use JUnit 4 APIs such as `org.junit.Test`, `@Before`, `@After`, or `Assert`.
- Keep tests independent and deterministic. Do not rely on shared mutable state or external services.

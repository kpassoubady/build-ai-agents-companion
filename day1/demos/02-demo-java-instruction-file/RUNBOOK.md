# Demo 2.2 - A Java 21 Instruction File Walkthrough

Session 2: Agent-Ready Repositories with Copilot Instructions

## Goal

See how generic Java guidance and a Spring Boot starter example become a short, checkable Java 21 and Maven instruction file. Then prove that every command and name in the file exists in the repository.

## What You Need

- JDK 21, Maven, Git. No API key and no Copilot call, so this demo runs fully offline.
- A terminal opened at the root of the companion repository (`build-ai-agents-companion`). All commands below run from there. Example: `cd /Users/kangs/code/github/build-ai-agents-companion`.

Files this demo uses, relative to the repository root:

- `day1/demos/02-demo-java-instruction-file/copilot-instructions.java21-maven.md`: the effective instruction file, 23 lines, written for this course.
- `day1/demos/02-demo-java-instruction-file/verify-instruction-file.sh`: runs each `mvn` command in the file and checks each backticked name against the sample.
- `day1/demos/02-demo-instruction-effect/sample/`: the sample repository the script checks against. The script finds it by default.
- `day1/demos/02-demo-instruction-effect/instructions/weak-copilot-instructions.md`: a generic Java style guide, used as a weak source in Step 1.

Background: the course outline asks you to start from the Java starter in the `github-copilot-helper` repository and adapt it to plain Java 21 where it assumes Spring Boot. That starter is Example 3 ("Java Spring Boot Microservice") in `templates/instructions-starter.md` in `github-copilot-helper` ([github.com/kpassoubady/github-copilot-helper](https://github.com/kpassoubady/github-copilot-helper)). It is a separate repository, not part of this companion repository. The template has three worked examples (React and TypeScript, Python FastAPI, Java Spring Boot). Example 3 assumes Java 17, Spring Boot 3, PostgreSQL with Flyway, Lombok, Mockito, Testcontainers, and a 90% coverage rule. The generic Java style guide is `rules/java.md` in the same repository; the companion keeps an unmodified copy at the path above. This demo adapts Example 3 to plain Java 21 and Maven, and uses the style guide as the second weak source. The effective file is the result of that adaptation.

## Step 1: Read the Weak Sources

Do:

1. Open `day1/demos/02-demo-instruction-effect/sample/pom.xml`. Note what it lists: JUnit 5 only.
2. Compare it with Example 3 in `templates/instructions-starter.md` (in [`github-copilot-helper`](https://github.com/kpassoubady/github-copilot-helper), on GitHub or in a clone). Mark each line the sample cannot support: Java 17, Spring Boot 3, PostgreSQL with Flyway, Lombok, Mockito, Testcontainers, Spring Data JPA, and the 90% coverage rule. If you do not have that repository, use the list above.
3. Open `day1/demos/02-demo-instruction-effect/instructions/weak-copilot-instructions.md`.

Expect:

- Each unsupported line in Example 3 would send Copilot toward code and dependencies that do not exist. Adapting the starter means deleting or replacing every one of them. What survives is the section structure and the line "Use records for immutable data".
- The style guide covers naming, small methods, `Optional`, and exceptions. It has no test framework, no test naming, no build command, and no layout.
- Look at `Use @NonNull/@Nullable annotations`. Those annotations need an annotation library, and the sample `pom.xml` lists only JUnit 5. Following that line means adding a dependency, which the effective file forbids. That is a contradiction waiting to happen, so the line must go.

## Step 2: Read the Effective File

Do: open `day1/demos/02-demo-java-instruction-file/copilot-instructions.java21-maven.md` and read it section by section, using the table below.

| Section | What it states | Why it is there |
| :--- | :--- | :--- |
| Header line | Plain Java 21, Maven, no Spring Boot, the package | Facts the code does not announce. Removes the framework assumption |
| Commands | `mvn -q test` and "all tests must pass" | A validated command lets the agent check its own change |
| Architecture | Logic in `ExpenseService`, repository stays `save` and `findAll`, `Expense` is a record | Local design decisions the code does not settle |
| Testing | JUnit 5 only, `shouldDoXWhenY`, service tests in `ExpenseServiceTest` | A checkable convention, visible in any diff |
| Boundaries | No new dependencies, Java 21 features only | Hard limits, stated once |

Expect: what is missing is missing on purpose. There is no directory listing, no "write clean code", no copied documentation, and no rules the compiler already enforces. The sample README already carries the layout.

## Step 3: Run the Verification

Do:

```bash
bash day1/demos/02-demo-java-instruction-file/verify-instruction-file.sh
```

Expect: the script copies the sample to a temp folder, runs `mvn -q test`, and confirms each backticked name appears in `pom.xml` or `src`. The output ends with `All checks passed.`

## Step 4: Break It on Purpose

Do: make a broken copy outside the repository and verify it.

```bash
sed 's/mvn -q test/mvn -B verifyy/; s/ExpenseService`\./OrderService`./' \
  day1/demos/02-demo-java-instruction-file/copilot-instructions.java21-maven.md > /tmp/broken-instructions.md
bash day1/demos/02-demo-java-instruction-file/verify-instruction-file.sh /tmp/broken-instructions.md
```

Expect: the script reports `FAIL  mvn -B verifyy` and `FAIL  OrderService not found`, then `2 check(s) failed.` and exits with a non-zero status. A failing command and an invented class name are both caught. Copilot would repeat a wrong command with confidence, so only validated commands belong in the file.

## Step 5: Optional Public Examples

Do this only if you have time. None of these is a Copilot-specific Maven example. Each was read from its repository on 2026-11-30.

- `quarkusio/quarkus` `AGENTS.md` (128 lines at that read): exact Maven commands and "Do NOT" rules near each other.
- `apache/maven` `AGENTS.md` (30 lines at that read): a short file that points to other documents.
- `github/awesome-copilot` `java-junit5-assertions.instructions.md`: a path-specific file with an `applyTo` glob for test classes.

Expect: real files are short, put commands first, and use code snippets instead of long prose.

## Takeaway

An effective instruction file is short and every line in it can be checked. Verify commands against the repository before Copilot repeats them for you.

## Notes

- The verification script exits with a non-zero status when any check fails. That is expected in Step 4.
- Delete `/tmp/broken-instructions.md` when you are done.

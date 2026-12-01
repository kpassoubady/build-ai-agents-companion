# Demo 2 - A Java 21 Instruction File Walkthrough

Day 1 - Session 2: Agent-Ready Repositories with Copilot Instructions

Goal: Show how the helper repository's Java Spring Boot starter example and generic Java guidance become a short, checkable Java 21 and Maven instruction file, and prove that every command and name in the file exists in the repository.

Run: `bash day1/demos/02-demo-java-instruction-file/verify-instruction-file.sh`. Time: about 7 minutes live.

Requires: JDK 21, Maven, Git. No API key and no Copilot call, so this demo is fully offline.

## Format Note

The course demo standards describe scripts that print evidence. The runnable artifact here is a shell script that reads an instruction file and tests it against the sample repository, because the mechanism being taught is "an instruction file should contain only things you can verify". It prints a final `Takeaway:` line and reads no stdin. The walkthrough itself is instructor narration over real files.

## What the Outline Means by "the Java Starter"

The outline says to walk through the Java starter in `github-copilot-helper`, "adapted to plain Java 21 where it assumes Spring Boot". That starter is Example 3 ("Java Spring Boot Microservice") in `templates/instructions-starter.md`. The template has three worked examples (React and TypeScript, Python FastAPI, Java Spring Boot), and Example 3 assumes Java 17, Spring Boot 3, PostgreSQL with Flyway, Lombok, Mockito, Testcontainers, and a 90% coverage rule. The repository also has `rules/java.md`, a generic Java style guide. This demo adapts Example 3 to plain Java 21 and Maven, and uses `rules/java.md` as the second weak source. The effective file below is the result of that adaptation, written for this course.

## What the Demo Needs

- `copilot-instructions.java21-maven.md`: the effective file, 23 lines, written for this course.
- `verify-instruction-file.sh`: runs each `mvn` command in the file and checks each backticked name against the sample.
- `../02-demo-instruction-effect/sample/`: the sample repository the script checks against. The script finds it by default.

## Step 1: Show the Weak Sources (2 Minutes)

Open Example 3 in `github-copilot-helper/templates/instructions-starter.md` beside the sample's `pom.xml`. Point at each line the sample cannot support: Java 17, Spring Boot 3, PostgreSQL with Flyway, Lombok, Mockito, Testcontainers, Spring Data JPA, and the 90% coverage rule. The sample `pom.xml` lists only JUnit 5, so each of those lines would send Copilot toward code and dependencies that do not exist. Adapting the starter means deleting or replacing every one of them. What survives is the section structure and the line "Use records for immutable data".

Then open `github-copilot-helper/rules/java.md`.

Observe: the file covers naming, small methods, `Optional`, and exceptions. It has no test framework, no test naming, no build command, and no layout. Point at `Use @NonNull/@Nullable annotations`. Those annotations need an annotation library, and the sample `pom.xml` lists only JUnit 5. Following that line means adding a dependency, which the effective file forbids. That is a contradiction waiting to happen, so it must go.

## Step 2: Walk the Effective File (2.5 Minutes)

Open `copilot-instructions.java21-maven.md` and read it section by section.

| Section | What it states | Why it is there |
| :--- | :--- | :--- |
| Header line | Plain Java 21, Maven, no Spring Boot, the package | Facts the code does not announce. Removes the framework assumption |
| Commands | `mvn -q test` and "all tests must pass" | A validated command lets the agent check its own change |
| Architecture | Logic in `ExpenseService`, repository stays `save` and `findAll`, `Expense` is a record | Local design decisions the code does not settle |
| Testing | JUnit 5 only, `shouldDoXWhenY`, service tests in `ExpenseServiceTest` | A checkable convention, visible in any diff |
| Boundaries | No new dependencies, Java 21 features only | Hard limits, stated once |

State what is missing on purpose: no directory listing, no "write clean code", no copied documentation, no rules the compiler already enforces. The sample README already carries the layout.

## Step 3: Run the Verification (1 Minute)

```bash
bash day1/demos/02-demo-java-instruction-file/verify-instruction-file.sh
```

Observe: the script copies the sample to a temp folder, runs `mvn -q test`, and confirms each backticked name appears in `pom.xml` or `src`. Expect `All checks passed.`

## Step 4: Break It on Purpose (1 Minute)

Make a broken copy outside the repository and verify it.

```bash
sed 's/mvn -q test/mvn -B verifyy/; s/ExpenseService`\./OrderService`./' \
  day1/demos/02-demo-java-instruction-file/copilot-instructions.java21-maven.md > /tmp/broken-instructions.md
bash day1/demos/02-demo-java-instruction-file/verify-instruction-file.sh /tmp/broken-instructions.md
```

Observe: a failing command and an invented class name are reported. Say that Copilot would repeat a wrong command with confidence, so only validated commands belong in the file.

## Step 5: Optional Public Examples (Only If Time Allows)

None of these is a Copilot-specific Maven example. Say so first. Each was read from its repository on 2026-11-30.

- `quarkusio/quarkus` `AGENTS.md` (128 lines at that read): exact Maven commands and "Do NOT" rules near each other.
- `apache/maven` `AGENTS.md` (30 lines at that read): a short file that points to other documents.
- `github/awesome-copilot` `java-junit5-assertions.instructions.md`: a path-specific file with an `applyTo` glob for test classes.

Observe: real files are short, put commands first, and use code snippets instead of long prose.

## Takeaway

An effective instruction file is short and every line in it can be checked. Verify commands against the repository before Copilot repeats them for you.

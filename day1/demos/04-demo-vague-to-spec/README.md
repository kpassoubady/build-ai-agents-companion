# Demo 4.1: Vague Request to Task Specification

Session 4: Prompting Patterns as Task Specifications

Goal: rewrite one vague feature request into a task specification in VS Code with Copilot agent mode, then see how a numbered criterion becomes a runnable check. This takes about 15 minutes.

## What You Need

- JDK 21 or newer and Maven (`java -version` and `mvn -version` must both report 21 or newer).
- VS Code with GitHub Copilot Chat.
- A clone of the companion repository (`build-ai-agents-companion`). Paths below that start with `day1/` or `sample-repo` are relative to its root.

## Files

| File | Use |
| :--- | :--- |
| `README.md` | This walkthrough |
| `spec-target.md` | Reference specification. Compare your own specification against it after you have written yours |
| `CriteriaAsChecks.java` | Runs the six criteria of `spec-target.md` as executable checks. It does not read the specification you write |

## Setup

1. From the companion repository root, copy the sample repository to a scratch folder so the companion repository stays clean:

   ```bash
   cp -R sample-repo /tmp/expense-demo
   ```

2. Open `/tmp/expense-demo` in VS Code.
3. In the integrated terminal, run `mvn -q test`. It must exit quietly with no failures.
4. Open Copilot Chat, switch to agent mode, and confirm the session is a Copilot harness session (the default for new sessions). Prompt files are not used in this demo.
5. Create an empty file `docs/specs/monthly-totals-spec.md` in the scratch copy. Keep `spec-target.md` closed until you have written your own specification.
6. Open a second terminal at the companion repository root and run:

   ```bash
   java day1/demos/04-demo-vague-to-spec/CriteriaAsChecks.java
   ```

   You should see six PASS lines. This confirms Java is set up for step 5.

## Steps

### 1. Read the vague request (about 2 minutes)

Do: type this into the Copilot chat input, but do not send it:

```text
Add a way to see spending by month.
```

Then write down, in your own notes, everything an agent would have to guess to carry this out.

Expect: a list of guesses. Examples: which year, what happens to months with no expenses, and what the method returns.

### 2. Ask Copilot for the open decisions (about 2 minutes)

Do: send this prompt:

```text
Do not plan and do not edit files. Read ExpenseService.java and ExpenseServiceTest.java.
List the decisions the request "Add a way to see spending by month" leaves open, as questions.
```

Expect: a list of questions. Compare it with your own list. Both should raise the year, empty months, and the return type. Copilot's list varies between runs, so merge the two lists and note which items only one side found.

What it means: the one-line request hides at least four decisions. Each one is something the agent would otherwise guess.

### 3. Write the specification (about 5 minutes)

Do: in `docs/specs/monthly-totals-spec.md`, write the specification using these sections in this order: Goal, Constraints, Acceptance criteria, Verification, Stop conditions. Turn each answer to an open decision into one numbered criterion. Write your own version first, then open `spec-target.md` and use it only as a checklist.

Expect: a file where every guess from steps 1 and 2 is now a numbered, testable sentence.

### 4. Run the verification command (about 1 minute)

Do: in the terminal at `/tmp/expense-demo`, run:

```bash
mvn -q test
```

Expect: a quiet run with no failures. This proves the project builds and today's tests pass. It cannot prove the new feature yet, because the feature has no tests. Run the verification command before you trust it.

### 5. See one criterion as a check (about 2 minutes)

Do: in the terminal at the companion repository root, run:

```bash
java day1/demos/04-demo-vague-to-spec/CriteriaAsChecks.java
```

Expect: six PASS lines, one per numbered criterion of `spec-target.md`. Pick one criterion you wrote and find the matching PASS line.

What it means: a numbered criterion is something a program can pass or fail. `CriteriaAsChecks.java` is a reference for `spec-target.md` (six checks), not a test of your specification. Your specification may have more or fewer criteria, so do not expect the counts to match. Each criterion in your file could be turned into a check the same way.

## Takeaway

A specification turns each guess into a numbered statement that one test can check. Keep your finished file: Demo 4.2 uses a version of it.

## Troubleshooting

- Copilot is slow or unavailable: write your list of open decisions yourself and use `spec-target.md` as the checklist.
- `java` reports a version error: use JDK 21 or newer, or open the file in VS Code and use the Run action.

## Notes

- Copilot output varies between runs, so your list of open decisions will differ from the examples.
- `CriteriaAsChecks.java` is a small illustration written by the course authors. It has no package declaration, so it runs with the single-file launcher (`java File.java`) on JDK 21 or newer. It does not touch the sample repository.

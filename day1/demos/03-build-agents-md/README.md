# Demo 1: Build an AGENTS.md for the Sample Repository

Day 1, Session 3 (Durable Context and Guardrails with AGENTS.md). Instructor runbook, about 8 minutes inside the 40 minute Concept and Demo block.

## Goal

Build an AGENTS.md with layout, build and test commands, boundaries, and verification steps for the Personal Expense Tracker, test its claims against the repository, and check discovery in VS Code.

## Slide and Outline Alignment

Matches the slide "Demo: Build an AGENTS.md" and the outline line "Build an AGENTS.md for the sample repository with layout, build and test commands, boundaries, and verification steps." The slides before it cover durable context, the five areas, and the verification methods.

## Files

| File | Purpose |
| :--- | :--- |
| `03-contract-check.java` | Runnable Java check. Confirms sections, confirms Layout paths exist, runs the Maven commands, flags task text. |
| `AGENTS.md.reference` | Finished file for fallback or comparison. Not shown before learners see your draft. |

## Before Class

1. Copy the sample into a scratch folder so the canonical copy stays clean: `cp -R ../build-ai-agents-companion/sample-repo ~/demo-expense-tracker`.
2. Open `~/demo-expense-tracker` as the VS Code workspace. Confirm `mvn -q test` prints nothing and exits 0.
3. Confirm Copilot is signed in and agent mode works. Use the Copilot harness, not the deprecated Local harness.
4. Confirm there is no `AGENTS.md` in the scratch folder.

## Run of Show

1. State the facts an agent cannot guess from the code: the build command, the boundaries, what done means (1 min).
2. In Copilot Chat agent mode, paste the prompt below. Read the proposal aloud before accepting it (3 min).
3. Edit live: delete any repository overview the model added, keep the five areas, keep the file near 25 lines (1 min).
4. From the primary repo root, run the check (1 min):

```bash
java day1/demos/03-build-agents-md/03-contract-check.java ~/demo-expense-tracker
```

5. Break it on purpose: add the line `Release freeze until 2026-12-04.` to the file, run the check again, show the FAIL line, delete the line (1 min). Say that a dated note rots the same way a task does.
6. Verify loading: run Chat: Open Customizations from the Command Palette and show `AGENTS.md` under Instructions. Then ask for a plan for the task below, open the response's References section, and point out whether the file is listed (1 min).

Prompt for step 2:

```text
Read pom.xml and the files under src/. Create AGENTS.md at the repository root for this plain Java 21
Maven project. Include only these sections: Layout, Commands, Conventions, Boundaries, Verification.
Use exact commands, with mvn -q test as the build and test command. Do not add a project overview
paragraph beyond one sentence, do not mention any specific issue, task, or date, and do not change any other
file. Keep it under 30 lines.
```

Request for step 6, plan only:

```text
Plan how you would add a largestExpense() method to ExpenseService with tests. Do not edit files.
List the commands you would run to verify the change.
```

## What Learners Should Observe

- Every PASS line in the check comes from the repository: real paths found on disk and a real `mvn -q test` run with its exit code and time.
- The seeded dated line makes the check FAIL, and deleting it restores the PASS.
- The Customizations editor lists the file. The References section lists it where that section is available.
- The plan names `mvn -q test`. Present this as a behavioral check. A plan that omits the command is a finding, not proof that loading failed.

## Instructor Talking Points

- Discovery and inclusion are not compliance. The docs say these checks do not show whether the agent follows the rules.
- Asking Copilot to describe its workflow is not a documented way to confirm loading, so this demo does not use it.
- Instructions guide the model but do not enforce behavior. The Maven build and review enforce.
- The Gloaguen finding that repository overviews do not help is why step 3 deletes the overview.

## Failure Recovery

| Symptom | Recovery |
| :--- | :--- |
| Copilot unavailable or slow | Copy `AGENTS.md.reference` into the scratch folder and run the check. Say that you skipped drafting. |
| Customizations editor does not list the file | Confirm the file is at the workspace root and the workspace is the scratch folder. Reload the window. |
| References section absent | The docs say it is shown where available. Rely on the Customizations editor and the behavioral check. |
| `mvn` not found | Run the check with Maven on the PATH, or show the PASS lines from a pre-run. |

## Takeaway

An AGENTS.md is a set of claims about a repository, and most of them can be tested mechanically before an agent ever reads the file.

## Adaptation From the Python-Oriented Demo Standards

The demo standards define Python and Node patterns first. This demo applies the Java pattern as a single-file source launch (`java File.java`, JDK 21), so there is no `package demos` and no Maven exec setup. File names carry the `03-` session prefix instead of `demo-`. The files live in the primary repository at the instructor's direction, so run commands are relative to the primary repo root. The core mechanism, Copilot loading AGENTS.md, runs live in VS Code and cannot be scripted offline, so the Java check covers the verifiable part and the runbook covers the Copilot part.

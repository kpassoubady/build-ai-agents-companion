# Build an AGENTS.md for the Sample Repository

Session 3: Durable Context and Guardrails with AGENTS.md. About 10 minutes.

## Goal

Build an AGENTS.md for the Personal Expense Tracker with layout, build and test commands, boundaries, and verification steps. Then test its claims against the repository and check that VS Code discovers it.

## What You Need

- JDK 21 and Maven on your PATH.
- VS Code with GitHub Copilot signed in and agent mode working. Use the Copilot harness, not the deprecated Local harness.
- A terminal opened at the root of the `build-ai-agents-companion` repository. All commands below run from there.

Files in this folder (`day1/demos/03-build-agents-md/`):

| File | Purpose |
| :--- | :--- |
| `03-contract-check.java` | Runnable Java check. Confirms sections, confirms Layout paths exist, runs the Maven commands, flags task text. |
| `AGENTS.md.reference` | A finished AGENTS.md for comparison. Try your own draft first, then compare. |

## Setup

1. Copy the sample into a scratch folder so the original stays clean:

```bash
cp -R sample-repo ~/demo-expense-tracker
```

2. Open `~/demo-expense-tracker` as the VS Code workspace.
3. In that folder, run `mvn -q test`. It should print nothing and exit 0.
4. Confirm there is no `AGENTS.md` in `~/demo-expense-tracker`.

## Steps

### 1. Decide what an agent cannot guess from the code

Before you prompt, think about what an agent cannot learn by reading the code: the build command, the boundaries, and what done means. These are what the file must carry.

### 2. Draft the file with Copilot

In Copilot Chat agent mode, paste this prompt. Read the proposal before you accept it.

```text
Read pom.xml and the files under src/. Create AGENTS.md at the repository root for this plain Java 21
Maven project. Include only these sections: Layout, Commands, Conventions, Boundaries, Verification.
Use exact commands, with mvn -q test as the build and test command. Do not add a project overview
paragraph beyond one sentence, do not mention any specific issue, task, or date, and do not change any other
file. Keep it under 30 lines.
```

Expect: an `AGENTS.md` at the workspace root with the five sections.

### 3. Trim the draft

Delete any repository overview the model added, keep the five areas, and keep the file near 25 lines. Research (the Gloaguen finding) shows that repository overviews do not help an agent, which is why you delete them.

### 4. Run the check

From the companion repository root:

```bash
java day1/demos/03-build-agents-md/03-contract-check.java ~/demo-expense-tracker
```

Expect: PASS lines for the line count, the four required sections, each Layout path, each `mvn` command (with its real exit code and time), and "no task-specific text". It ends with a takeaway line saying no claim failed.

What it means: every PASS comes from the repository itself. The paths were found on disk, and `mvn -q test` was actually run.

If a line shows FAIL, fix that claim in your AGENTS.md and run the check again.

### 5. Break it on purpose

Add this line to the end of `~/demo-expense-tracker/AGENTS.md`:

```text
Release freeze until 2026-12-04.
```

Run the check again.

Expect: a FAIL line for "no task-specific text" that shows the line you added, and a takeaway reporting one claim did not hold. Delete the line and run the check again to get the PASS back.

What it means: a dated note rots the same way a task does. It is true today and wrong later, so keep it out of a file that is always loaded.

### 6. Verify that VS Code loads the file

1. Run **Chat: Open Customizations** from the Command Palette. Expect `AGENTS.md` listed under Instructions.
2. In agent mode, send this request (plan only, no edits):

```text
Plan how you would add a largestExpense() method to ExpenseService with tests. Do not edit files.
List the commands you would run to verify the change.
```

3. Open the response's References section and look for `AGENTS.md`.

Expect: the Customizations editor lists the file, the References section lists it where that section is available, and the plan names `mvn -q test`.

### 7. Compare with the reference

Now open `day1/demos/03-build-agents-md/AGENTS.md.reference` and compare it with your draft. Note what you included that it does not, and the reverse.

## Takeaway

An AGENTS.md is a set of claims about a repository, and most of them can be tested mechanically before an agent ever reads the file.

## Troubleshooting

| Symptom | What to do |
| :--- | :--- |
| Copilot unavailable or slow | Copy `AGENTS.md.reference` into `~/demo-expense-tracker` as `AGENTS.md` and run the check. You skip the drafting practice. |
| Customizations editor does not list the file | Confirm the file is at the workspace root and the workspace is `~/demo-expense-tracker`. Reload the window. |
| References section absent | The docs say it is shown where available. Rely on the Customizations editor and the plan check. |
| `mvn` not found | Put Maven on your PATH and run the check again. |

## Notes

- Model output differs between runs. Judge your AGENTS.md by the stated conditions (five areas, exact commands, no task text, about 25 lines), not by matching the reference wording.
- Discovery and inclusion are not compliance. The docs say these checks do not show whether the agent follows the rules.
- Asking Copilot to describe its workflow is not a documented way to confirm loading, so this demo does not use it.
- The plan check is behavioral. If the plan omits `mvn -q test`, that is a finding to note, not proof that loading failed.
- Instructions guide the model but do not enforce behavior. The Maven build and code review enforce.
- The Java check covers the part that can be verified offline. It does not prove that Copilot loaded the file. Use the Customizations editor and References section for that.

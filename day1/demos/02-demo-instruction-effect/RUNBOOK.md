# Demo 1 - Same Request, One Added Rule

Day 1 - Session 2: Agent-Ready Repositories with Copilot Instructions

Goal: Show that one added instruction rule changes the diff Copilot produces for an identical request, measured from the Git diff and a real Maven build.

Run: `bash day1/demos/02-demo-instruction-effect/02-demo-instruction-effect.sh prepare ~/expense-demo-2`, then follow Steps 1 to 5 in VS Code. Time: about 8 minutes live.

Requires: JDK 21, Maven, Git, VS Code with GitHub Copilot signed in. No other API key.

## Format Note

The course demo standards are written for scripts that print evidence. This is an instructor live demo of Copilot in VS Code, so the evidence comes from Copilot's own output and the Java sample, not from printed narration. The helper script measures each run (new test names, files changed, build result) and prints a final `Takeaway:` line. It replaces the Python `main()` pattern with a shell script because the thing being demonstrated is a Git workspace, not a program. No stdin is read.

Copilot output varies between runs. This runbook states what to look for and what to say when the output differs. It does not promise exact code.

## What the Demo Needs

- `sample/`: the Personal Expense Tracker snapshot (Java 21, Maven, JUnit 5, 6 passing tests). Existing test names are verb phrases such as `addReturnsTheSavedExpense`.
- `instructions/weak-copilot-instructions.md`: an unmodified copy of `github-copilot-helper/rules/java.md`, a generic Java style guide. It has no test, build, or layout content.
- `instructions/rule-added-copilot-instructions.md`: the same file plus one `## Architecture` bullet.
- `02-demo-instruction-effect.sh`: prepare, swap instructions, check, and save and reset.

## Setup (Before Class, 5 Minutes)

```bash
bash day1/demos/02-demo-instruction-effect/02-demo-instruction-effect.sh prepare ~/expense-demo-2
```

The script copies the sample, commits it with the weak file at `.github/copilot-instructions.md`, and runs `mvn -q test`. It must print `Baseline: mvn -q test passed (6 tests)`. `java -version` must report 21.

In VS Code open `~/expense-demo-2`. Start a new chat session, choose the Copilot harness, select the Agent agent, and keep the permission level at Manual.

Confirm before class that Copilot reads the file. The reference page links to a debug view for inspecting what reached the model, but its menu path was not captured in research. Find it in your installed VS Code and rehearse it once. If you cannot find it, use the fallback in Step 3: ask Copilot which instructions it applied.

## The Request (Identical Both Times)

```text
Add ExpenseService.totalForMonth(YearMonth month), returning the total amount of
expenses dated in that month as a BigDecimal. Include unit tests.
Verify with: mvn -q test
```

Do not edit the wording between runs.

## Step 1: Predict and Commit (1 Minute)

Ask each participant to write down two guesses before you run anything.

1. What will the new test method be named under the weak file?
2. Will Copilot change the `ExpenseRepository` interface?

Take two or three answers aloud. Do not reveal the rule yet.

## Step 2: Run With the Weak File (2.5 Minutes)

1. Paste the request in a new chat session. Approve each tool call at Manual permission.
2. When Copilot finishes, run the check.

```bash
bash day1/demos/02-demo-instruction-effect/02-demo-instruction-effect.sh check ~/expense-demo-2
```

3. Read the report aloud: files changed, new test names and how many follow `shouldDoXWhenY`, whether `ExpenseRepository.java` and `pom.xml` changed, and whether `mvn -q test` passed.
4. Save the run and reset the workspace.

```bash
bash day1/demos/02-demo-instruction-effect/02-demo-instruction-effect.sh save ~/expense-demo-2 weak-run
```

Observe: the build passes, and the new test name does not follow the team convention we are about to state. Say plainly that a passing build means the code works, not that it matches the team's style.

## Step 3: Add One Rule (1 Minute)

1. Swap the instruction file and show the one-bullet difference.

```bash
bash day1/demos/02-demo-instruction-effect/02-demo-instruction-effect.sh instructions ~/expense-demo-2 rule
git -C ~/expense-demo-2 show HEAD
```

2. Read the added bullet aloud. It is one rule with two parts: where query logic lives, and how its tests are named and located.
3. Open a new chat session so the earlier conversation does not carry over.

Observe: the rule is specific and checkable from a diff. Contrast it with "Keep methods small", which no diff can confirm.

## Step 4: Repeat the Same Request (2.5 Minutes)

1. Paste the identical request. Approve tool calls at Manual permission.
2. Run `check` again, then `save ~/expense-demo-2 rule-run`.
3. Compare the two saved patches.

```bash
git diff --no-index ~/demo-runs/weak-run.patch ~/demo-runs/rule-run.patch | head -60
```

Observe: compare test names, the file the tests landed in, and whether the repository interface was touched. Expect the rule run to use `shouldDoXWhenY` names in `ExpenseServiceTest` and leave `ExpenseRepository.java` unchanged. Both runs should still pass `mvn -q test`.

## Step 5: Explain (1 Minute)

Ask participants to check their predictions from Step 1, then state the limits.

- Both runs compile and pass. The rule changed style and placement, not correctness.
- One run each is an anecdote. Copilot may not follow instructions identically every time.
- Gloaguen et al. found context files raise cost and do not generally improve success. We add rules for observed failures only.

## If the Output Differs From the Expectation

| What you see | What to say and do |
| :--- | :--- |
| The weak run already uses `shouldDoXWhenY` | Report it honestly. Copilot may have imitated nearby tests or varied. Say the baseline was already compliant on this run, rerun the weak step once, and move to the lab where participants measure their own pair. |
| The weak run names the test like the neighbors (`addStoresExpense` style) | This is the usual case. Copilot imitates existing tests, which is a style that does not match the stated convention. |
| The rule run ignores the rule | Ask Copilot "Which instructions did you apply to this change?" and compare with the diff. If the file was not loaded, check the path `.github/copilot-instructions.md`. Rerun once. Say that non-compliance on one run is expected variation. |
| The rule run still changes `ExpenseRepository` | The check shows it. Reword the bullet in the editor to be more explicit, commit, and rerun. This is the debug loop on the slide. |
| Agent edits `pom.xml` | Stop it. The check reports `pom.xml CHANGED`. This motivates the lab's no-new-dependencies rule. |

## Reset

```bash
rm -rf ~/expense-demo-2 ~/demo-runs
```

## Takeaway

One added, checkable rule changed where the tests landed and how they were named for an identical request, and the helper's measurements showed it. The evidence is the diff, not Copilot's description of itself.

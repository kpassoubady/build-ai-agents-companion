# Demo 2.1 - Same Request, One Added Rule

Session 2: Agent-Ready Repositories with Copilot Instructions

## Goal

See for yourself that one added instruction rule changes the diff Copilot produces for an identical request. You measure the change from the Git diff and a real Maven build, not from what Copilot says about itself.

## What You Need

- JDK 21, Maven, Git, and VS Code with GitHub Copilot signed in. No other API key.
- A terminal opened at the root of the companion repository (`build-ai-agents-companion`). All commands below run from there. Example: `cd /Users/kangs/code/github/build-ai-agents-companion`.

Files this demo uses, all under `day1/demos/02-demo-instruction-effect/`:

- `sample/`: the Personal Expense Tracker snapshot (Java 21, Maven, JUnit 5, 6 passing tests). Existing test names are verb phrases such as `addReturnsTheSavedExpense`.
- `instructions/weak-copilot-instructions.md`: an unmodified copy of a generic Java style guide. It has no test, build, or layout content.
- `instructions/rule-added-copilot-instructions.md`: the same file plus one `## Architecture` bullet.
- `02-demo-instruction-effect.sh`: the helper script. It has four commands: `prepare`, `instructions`, `check` and `save`.

## Setup

1. Prepare a workspace outside the repository.

```bash
bash day1/demos/02-demo-instruction-effect/02-demo-instruction-effect.sh prepare ~/expense-demo-2
```

The script copies the sample, commits it with the weak file at `.github/copilot-instructions.md`, and runs `mvn -q test`.

Expect: the output ends with `Baseline: mvn -q test passed (6 tests)`. If the script says `Refusing to use non-empty`, the folder already exists; run the Cleanup step first.

2. Check your Java version.

```bash
java -version
```

Expect: it reports 21.

3. In VS Code, open `~/expense-demo-2`. Start a new chat session, choose the Copilot harness, select the Agent agent, and keep the permission level at Manual.

4. Confirm that Copilot reads the instruction file. VS Code has a debug view for inspecting what reached the model. Find it in your installed VS Code (the menu path varies by version) and try it once. If you cannot find it, use the fallback in Step 3: ask Copilot which instructions it applied.

## The Request

You send this exact text twice, once per instruction file. Do not edit the wording between runs.

```text
Add ExpenseService.totalForMonth(YearMonth month), returning the total amount of
expenses dated in that month as a BigDecimal. Include unit tests.
Verify with: mvn -q test
```

## Step 1: Predict

Do: before you run anything, write down two guesses. Do not open `instructions/rule-added-copilot-instructions.md` yet.

1. What will the new test method be named under the weak file?
2. Will Copilot change the `ExpenseRepository` interface?

Expect: nothing runs in this step. You check your guesses in Step 5.

## Step 2: Run With the Weak File

Do:

1. Paste the request in a new chat session. Approve each tool call at Manual permission.
2. When Copilot finishes, run the check.

```bash
bash day1/demos/02-demo-instruction-effect/02-demo-instruction-effect.sh check ~/expense-demo-2
```

3. Read the report: files changed, new test names and how many follow `shouldDoXWhenY`, whether `ExpenseRepository.java` and `pom.xml` changed, and whether `mvn -q test` passed.
4. Save the run and reset the workspace.

```bash
bash day1/demos/02-demo-instruction-effect/02-demo-instruction-effect.sh save ~/expense-demo-2 weak-run
```

Expect: the build passes, and the new test name does not follow the team convention you are about to see. A passing build means the code works. It does not mean the code matches the team's style.

## Step 3: Add One Rule

Do:

1. Swap the instruction file and look at the one-bullet difference.

```bash
bash day1/demos/02-demo-instruction-effect/02-demo-instruction-effect.sh instructions ~/expense-demo-2 rule
git -C ~/expense-demo-2 show HEAD
```

2. Read the added bullet. It is one rule with two parts: where query logic lives, and how its tests are named and located.
3. Open a new chat session so the earlier conversation does not carry over.

Expect: the diff shows a single added bullet under `## Architecture`. The rule is specific and checkable from a diff. Compare it with "Keep methods small", which no diff can confirm.

## Step 4: Repeat the Same Request

Do:

1. Paste the identical request. Approve tool calls at Manual permission.
2. Run `check` again, then save the run.

```bash
bash day1/demos/02-demo-instruction-effect/02-demo-instruction-effect.sh check ~/expense-demo-2
bash day1/demos/02-demo-instruction-effect/02-demo-instruction-effect.sh save ~/expense-demo-2 rule-run
```

3. Compare the two saved patches.

```bash
git diff --no-index ~/demo-runs/weak-run.patch ~/demo-runs/rule-run.patch | head -60
```

Expect: compare test names, the file the tests landed in, and whether the repository interface was touched. The rule run should use `shouldDoXWhenY` names in `ExpenseServiceTest` and leave `ExpenseRepository.java` unchanged. Both runs should still pass `mvn -q test`.

## Step 5: Explain

Do: check your Step 1 predictions against the two reports.

Expect to conclude:

- Both runs compile and pass. The rule changed style and placement, not correctness.
- One run each is an anecdote. Copilot may not follow instructions identically every time.
- Gloaguen et al. found that context files raise cost and do not generally improve success. Add rules for observed failures only.

## Takeaway

One added, checkable rule changed where the tests landed and how they were named for an identical request, and the helper's measurements showed it. The evidence is the diff, not Copilot's description of itself.

## If the Output Differs From the Expectation

| What you see | What it means and what to do |
| :--- | :--- |
| The weak run already uses `shouldDoXWhenY` | Report it honestly. Copilot may have imitated nearby tests or varied. The baseline was already compliant on this run. Rerun the weak step once, then move on to the lab, where you measure your own pair. |
| The weak run names the test like the neighbors (`addStoresExpense` style) | This is the usual case. Copilot imitates existing tests, which is a style that does not match the stated convention. |
| The rule run ignores the rule | Ask Copilot "Which instructions did you apply to this change?" and compare the answer with the diff. If the file was not loaded, check the path `.github/copilot-instructions.md`. Rerun once. Non-compliance on one run is expected variation. |
| The rule run still changes `ExpenseRepository` | The check shows it. Reword the bullet in the editor to be more explicit, commit, and rerun. This is the debug loop. |
| Agent edits `pom.xml` | Stop it. The check reports `pom.xml CHANGED`. This is why the lab has a no-new-dependencies rule. |

## Notes

- Copilot output varies between runs. Check the stated conditions (test names, which files changed, build result), not exact wording or code.
- The helper script prints a final `Takeaway:` line at the end of `check`: compare the report before and after the rule, because the request was identical and only the instruction file differed.

## Cleanup

When you are done, remove the workspace and saved patches.

```bash
rm -rf ~/expense-demo-2 ~/demo-runs
```

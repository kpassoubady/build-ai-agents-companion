# Demo 10: One Governed Workflow Across Tools, With Two Decision Points

Session 10: Governed Cross-Tool Agentic Workflow

## Goal

Walk one small change through a Microsoft Copilot style brief, repository instructions, a plan file, VS Code agent mode, a read-only custom agent, and a CI step. You stop twice to decide where a second tool improves the result and where doing it by hand is faster and safer.

## What You Need

- JDK 21, Maven, Git, and VS Code with GitHub Copilot signed in. No API key. The Microsoft Copilot output is supplied, so you do not need a Microsoft licence.
- The companion repository, `build-ai-agents-companion`. Run the Setup commands from its root folder.
- These files, all under `day2/demos/`:

| Path | What it is |
| :--- | :--- |
| `10-governed-workflow-fixture/` | The Personal Expense Tracker baseline with `AGENTS.md`, `.github/copilot-instructions.md`, a read-only `test-reviewer` custom agent, `ci.yml`, the thread and its summary, and the demo issue |
| `10-governed-workflow-patches/agent-run.patch` | A saved agent run: the change, a weak test suite, and one stray edit to an existing test |
| `10-governed-workflow-patches/review-fix.patch` | The boundary test the reviewer asks for |
| `10-governed-workflow-patches/mutate-boundary.sh` | Flips `> 0` to `>= 0` and back, for the mutation check |
| `10-verify-demo.sh` | Offline replay of the whole sequence with real Maven results |

Model output differs between runs. This guide gives you what must be true of the result, not the exact code to expect. The Outlook-style summary is a prepared sample, not a capture from a live tenant.

## Setup

```bash
# from the companion repository root
bash day2/demos/10-verify-demo.sh                 # check your tools, expect RESULT: PASS
export PATCHES="$PWD/day2/demos/10-governed-workflow-patches"
cp -R day2/demos/10-governed-workflow-fixture ~/demo10
cd ~/demo10
git init -q && git add -A && git commit -q -m "baseline"
java -version && mvn -q test
```

`10-verify-demo.sh` replays the saved agent run offline in a temporary folder, so it needs no Copilot. It needs JDK 21, Maven, Git, and perl. If it does not print `RESULT: PASS`, fix your tools before you continue.

`mvn -q test` prints nothing when the 6 baseline tests pass. `$PATCHES` is set only in this terminal, so set it again if you open a new one.

In VS Code, open `~/demo10`, start a chat session in the Copilot harness, and keep permissions at Manual so every tool call and edit is shown to you. Run Chat: Open Customizations and confirm that `AGENTS.md`, the instructions file, and the `test-reviewer` agent appear. Run the rest of the commands in a terminal inside `~/demo10`.

## Steps

### Step 1: Treat the brief as unverified input

Do:

1. Open `brief/copilot-summary.md`. It has four numbered claims, D1 to D4, each with a citation pointing at a message.
2. Open `brief/source-thread.txt`. For each claim, find the cited message and read the sentence.

Expect: D2 and D3 are supported. D1 says "at least", but message 2 says strictly over, so the citation points at a message that contradicts the claim. D4 cites message 3, which says the flag comes later. A citation is a pointer, not proof. Write down the corrected facts: strictly over, compare by value, keep order, no flag.

### Step 2: Repository instructions carry the durable rules

Do: open `AGENTS.md` and `.github/copilot-instructions.md`. Find three rules the agent loads without being told: the `mvn -q test` command, `compareTo` for money, and the plan-file working agreement. Then look for what is not there: this ticket, and anything from the thread.

Expect: each rule lives in exactly one file. The issue holds this task, and the context files hold what stays true.

### Step 3: Plan, approve, then agent mode

Do:

1. Open `issue/large-expenses-issue.md`. It is the agent-ready issue for this demo: three criteria with commands, allowed files, and non-goals.
2. In Chat select the Plan agent and send this prompt.

```text
Read issue/large-expenses-issue.md and AGENTS.md. Do not change any source file.
Write your plan to docs/agent-plan.md with sections: Files the agent will change, Steps,
Tests to add or change, Verification, Stop conditions. End with the line STATUS: DRAFT. Then stop.
```

3. Read the plan against four questions:
   - Are all files in the allowed list?
   - Does a test come first?
   - Are the verification commands the issue's?
   - Is there a stop condition?
4. If the plan passes, change its last line to `STATUS: APPROVED by you`.
5. Switch to the Agent, tell it to follow `docs/agent-plan.md`, and approve each tool call.

If the run is slow or fails, reset the copy (see Notes), then apply the saved run instead: `git apply "$PATCHES/agent-run.patch"`. Copy `docs/agent-plan.example.md` to `docs/agent-plan.md` to see the plan shape. The saved run is built to contain two flaws that Steps 4 and 5 find, so apply it too if your live run came out too clean to show them.

Expect: the handoff between the planning step and the implementing step is a file with a path, not chat history. When the run ends, `ExpenseService.java` has a `largeExpenses` method and `LargeExpensesTest.java` exists. Run `mvn -q test`. With the saved run it is green.

### Step 4: Decision point 1, where a second tool improves the result

Do:

1. Predict first. Suppose the `>` in `largeExpenses` becomes `>=`, so an expense exactly at the threshold counts as large. Will `mvn -q test` stay green or fail? Write down your answer and one reason.
2. Run `mvn -q test` yourself. It is green. Green is not the question.
3. Run the mutation: `bash "$PATCHES/mutate-boundary.sh" on`, then `mvn -q test`. Compare the result with your prediction. Then run `bash "$PATCHES/mutate-boundary.sh" off`.
4. Select the `test-reviewer` agent and send:

```text
Review the tests for the changes in the current diff against issue/large-expenses-issue.md.
```

5. Apply the fix: `git apply "$PATCHES/review-fix.patch"` (or have the agent add the same test). Run the mutation with `on` again, then `mvn -q test`. Run the script with `off` and confirm `mvn -q test` is green.

Expect: in step 3 the suite stays green. It cannot tell "over" from "at least", and message 2 said the difference matters. The `test-reviewer` agent has `tools: ['read', 'search']`, so it cannot edit or run anything. Its table (columns Criterion, Covering test, Boundary test) should list the exact-threshold case as MISSING. In step 5 the mutated suite now fails, with `anAmountExactlyAtTheThresholdIsNotLargeEvenWithADifferentScale` expecting an empty list. After `off` it is green again.

What it means: the second tool added evidence the first run lacked, and the mutation turned its finding into a failing test. The reviewer's value came from its narrow tool list and fixed output format, not from a "do not edit" sentence. The cost was one more review step, so use it where the boundary matters.

### Step 5: Decision point 2, where manual is faster and safer

Do:

1. Run `git status --short`.
2. Run `git diff src/test/java/com/example/expensetracker/ExpenseServiceTest.java` and read the changed line.
3. Revert it yourself: `git checkout -- src/test/java/com/example/expensetracker/ExpenseServiceTest.java`. Run `mvn -q test`.

Expect: besides `ExpenseService.java` and the new test, `ExpenseServiceTest.java` is modified. The saved run weakened an existing assertion, replacing a check of the exact list with a check of its size, which the issue forbids. (`docs/agent-plan.md` also shows as untracked.) After the checkout, `ExpenseServiceTest.java` is no longer listed and `mvn -q test` is green.

What it means: one deterministic command removed an out-of-scope edit. There was nothing to re-prompt, no second run to review, and no chance the agent edited something else. Task type matters. In dotnet/runtime, merge success was 84.7% for cleanup and 54.5% for performance work, and METR could not produce a reliable estimate in 2026. A formatter, `git`, and `mvn` already do deterministic work, and security, personal data, and authentication tasks stay with people.

### Step 6: CI evidence and the packet line

Do:

1. Open `.github/workflows/ci.yml`. Find three things: no `paths:` filter, a job named `test`, and the step `mvn --batch-mode verify`.
2. Run `mvn --batch-mode verify` locally. This is the command the workflow runs.
3. Optional, if you have a remote: push a branch and look at the workflow run.
4. Write the evidence line you would put in a pull request.

Expect: step 2 ends with `BUILD SUCCESS`. The workflow adds one thing: it runs somewhere other than your machine. If a Copilot cloud agent opened the pull request instead, its workflows wait for a reviewer to click Approve and run workflows, and a required check with no result blocks the merge. Your evidence line has four parts: the tests you ran, the changed-file list from `git status --short`, the CI status, and a statement that the agent's summary is not evidence. The recommendation is advice, and the second reviewer and branch protection decide.

## Takeaway

Choose the tool by the oversight artifact it leaves behind, pass work through files, and let your own commands, not the agent's report, decide what goes into the packet.

- A Microsoft Copilot summary is input to check, and a citation points to a message without proving the claim.
- Durable rules live in one context file each, and task text lives in the issue.
- Work passes between steps through named files: the issue, the plan, the diff.
- A second tool earns its place by adding evidence, and a mutation proves the gap.
- Some fixes are one command, and doing them by hand keeps the scope tight.

## Notes

- If Copilot is unavailable, run `bash day2/demos/10-verify-demo.sh` from the companion root and read each section, or apply the patches by hand in the order above.
- If your live agent edits `pom.xml` or an existing test, that is your Decision Point 2. Revert it by hand as in Step 5.
- If the `test-reviewer` agent does not appear, use Chat with a prompt that restricts it to reading, and remember that a prompt is weaker than a tool list.
- Model output differs between runs, so check your results against the gates above, not against exact code.
- The course did not verify these points: whether the Actions run and the Approve and run workflows button behave as described on your account, and whether rulesets are available on private repositories for your plan. Treat them as things to check.
- Timing figures in the course materials are course estimates, not researched figures. Expect your first pass to take longer than a rehearsed run, especially the live agent steps.
- Reset the copy at any time, from inside `~/demo10`:

```bash
git checkout -- . && git clean -fdq
```

# Demo 10: One Governed Workflow Across Tools, With Two Decision Points

Day 2 - Session 10: Governed Cross-Tool Agentic Workflow

Goal: walk one small change through a Microsoft Copilot style brief, repository instructions, a plan file, VS Code agent mode, a read-only custom agent, and a CI step, and stop twice to show where a second tool improves the result and where doing it by hand is faster and safer.

Run: open a copy of `day2/demos/10-governed-workflow-fixture/` in VS Code (see Setup), then follow Steps 1 to 6. Time: 5 minutes on the Lean Path, about 12 minutes live for the full path if you pre-warm (course estimates, not researched figures).

Requires: JDK 21, Maven, Git, VS Code with GitHub Copilot signed in. No API key. The Microsoft Copilot output is supplied, so no Microsoft licence is needed.

## Format Note

This is an instructor live demo in VS Code. The runnable evidence is the fixture, Git, and `mvn`, and `10-verify-demo.sh` replays the saved agent run offline so you can prove the two decision points work before class. Model output differs between runs, so the runbook states what must be true of the result, not exact code. The Outlook-style summary is a prepared sample, not a capture from a live tenant.

## Files

| Path | Use |
| :--- | :--- |
| `10-governed-cross-tool-workflow.md` | This runbook |
| `10-governed-workflow-fixture/` | The Personal Expense Tracker baseline with `AGENTS.md`, `.github/copilot-instructions.md`, a read-only `test-reviewer` custom agent, `ci.yml`, the thread and its summary, and the demo issue |
| `10-governed-workflow-patches/agent-run.patch` | A saved agent run: the change, a weak test suite, and one stray edit to an existing test |
| `10-governed-workflow-patches/review-fix.patch` | The boundary test the reviewer asks for |
| `10-governed-workflow-patches/mutate-boundary.sh` | Flips `> 0` to `>= 0` and back, for the mutation check |
| `10-verify-demo.sh` | Offline dry run of the whole sequence with real Maven results |

## Lean Path (5 Minutes After the Predict, the Time the Slide Charges)

Use this path in class unless the block has about 7 spare minutes. The full path (Steps 1 to 6) is about 12 minutes. Step 0 runs on its own slide and is not counted. The lean path uses the saved run and the saved fix, not live agents, and you say so.

| Minutes | Step | Do |
| :--- | :--- | :--- |
| 0 to 1 | 1 | Read D1 and D4 of `brief/copilot-summary.md` against `brief/source-thread.txt` and say the corrected facts |
| 1 to 2 | 3 | Show the approved plan shape (`docs/agent-plan.example.md`), then `git apply "$PATCHES/agent-run.patch"` and run `mvn -q test` (green) |
| 2 to 4 | 4 | Mutation `on`, `mvn -q test` stays green, show the `test-reviewer` file's `tools: ['read', 'search']` line, `git apply "$PATCHES/review-fix.patch"`, mutation `on`, the test fails, `off` |
| 4 to 4.5 | 5 | `git status --short`, revert the stray test edit with `git checkout` |
| 4.5 to 5 | 6 | Open `ci.yml` (no `paths:`, job `test`), say it runs `mvn --batch-mode verify` elsewhere, and say the evidence line |

Skipped on this path: Step 2 (the slide covers the context files), the live Plan agent run, the live `test-reviewer` run, and the local `mvn --batch-mode verify` and push in Step 6. The reviewer's MISSING finding is then shown as the file's tool list and the mutation result, not as live output: say that. Run `bash day2/demos/10-verify-demo.sh` the day before; it replays this sequence offline. The 5-minute figure is a course estimate: time it once in the pre-class dry run and record the result here.

## Setup (Before Class, 8 Minutes)

```bash
# from the companion repository root
bash day2/demos/10-verify-demo.sh                 # dry run, expect RESULT: PASS
export PATCHES="$PWD/day2/demos/10-governed-workflow-patches"
cp -R day2/demos/10-governed-workflow-fixture ~/demo10
cd ~/demo10
git init -q && git add -A && git commit -q -m "baseline"
java -version && mvn -q test
```

`mvn -q test` prints nothing when the 6 baseline tests pass. In VS Code open `~/demo10`, start a chat session in the Copilot harness, and keep permissions at Manual. Check Chat: Open Customizations and confirm `AGENTS.md`, the instructions file, and the `test-reviewer` agent appear.

## Pre-Warm Before Class

Run the whole demo once the day before. Keep the live agent's diff as your own patch next to the saved one. Before the session, open `brief/source-thread.txt` and `brief/copilot-summary.md` side by side, open the plan prompt in Chat without sending it, and keep a terminal in `~/demo10`.

Instructor checks on the delivery account, none of which the course research verified: whether Microsoft Copilot can summarize a thread there (the demo uses the supplied summary either way), the Copilot CLI GA or preview wording on the live GitHub page if you mention the CLI row, whether the Actions run and the Approve and run workflows button behave as described, and whether rulesets are available on private repositories for your plan.

## Step 0: Predict the Mutation (1 Minute, on the Slide)

Before you start, show the slide "Predict: Green After the Mutation". Learners pick a letter and write one reason privately, then type the letter in chat on your count. Keep the answer slide hidden and leave the prediction visible. In Step 4, after you run the mutation with `on` and `mvn -q test`, ask learners to compare the result with their letter. Show "Predict: The Answer" when the demo ends.

## Step 1: Treat the Brief as Unverified Input (2 Minutes)

1. Show `brief/copilot-summary.md`. It has four numbered claims, D1 to D4, each with a citation pointing at a message.
2. Open `brief/source-thread.txt`. For each claim, find the message and read the sentence.

Observe: D2 and D3 are supported. D1 says "at least" but message 2 says strictly over, so the citation points at a message that contradicts the claim. D4 cites message 3, which says the flag is later. A citation is a pointer, not proof. Say the corrected facts aloud: strictly over, compare by value, keep order, no flag.

## Step 2: Repository Instructions Carry the Durable Rules (1 Minute)

Open `AGENTS.md` and `.github/copilot-instructions.md`. Point at three rules the agent will load without being told: the `mvn -q test` command, `compareTo` for money, and the plan-file working agreement. Point at what is not there: this ticket, and anything from the thread. Each rule is in exactly one file.

Observe: the issue holds this task, the context files hold what stays true.

## Step 3: Plan, Approve, Then Agent Mode (3 Minutes)

1. Open `issue/large-expenses-issue.md`. It is the agent-ready issue for the demo: three criteria with commands, allowed files, non-goals.
2. In Chat select the Plan agent and send this prompt.

```text
Read issue/large-expenses-issue.md and AGENTS.md. Do not change any source file.
Write your plan to docs/agent-plan.md with sections: Files the agent will change, Steps,
Tests to add or change, Verification, Stop conditions. End with the line STATUS: DRAFT. Then stop.
```

3. Read the plan against four questions. Are all files in the allowed list? Does a test come first? Are the verification commands the issue's? Is there a stop condition? Set the last line to `STATUS: APPROVED by instructor`.
4. Switch to the Agent, tell it to follow `docs/agent-plan.md`, and approve each call.

If the run is slow, stop and apply the saved run instead: `git apply "$PATCHES/agent-run.patch"`, then copy `docs/agent-plan.example.md` to `docs/agent-plan.md` to show the plan shape.

Observe: the handoff between the planning step and the implementing step is a file with a path, not chat history. The saved run is built to contain two flaws, so keep it applied if the live run came out too clean.

## Step 4: Decision Point 1, Where a Second Tool Improves the Result (3 Minutes)

1. Run `mvn -q test` yourself. It is green. Say that green is not the question.
2. Show the mutation. Run `bash "$PATCHES/mutate-boundary.sh" on`, then `mvn -q test`. It stays green. The suite cannot tell "over" from "at least", and message 2 said the difference matters. Run the script with `off`.
3. Select the `test-reviewer` agent and ask: `Review the tests for the changes in the current diff against issue/large-expenses-issue.md.` It has `tools: ['read', 'search']`, so it cannot edit or run anything. Its table should list the exact-threshold case as MISSING.
4. Apply the fix: `git apply "$PATCHES/review-fix.patch"` (or have the agent add the same test), run the mutation with `on` again, and run `mvn -q test`. It fails now. Run the script with `off` and confirm green.

Observe: the second tool added evidence the first run lacked, and the mutation turned its finding into a failing test. The reviewer's value came from its narrow tool list and fixed output format, not from a "do not edit" sentence. The cost was one more review step, so use it where the boundary matters.

## Step 5: Decision Point 2, Where Manual Is Faster and Safer (1.5 Minutes)

1. Run `git status --short`. Besides `ExpenseService.java` and the new test, `ExpenseServiceTest.java` is modified. The saved run weakened an existing assertion, which the issue forbids.
2. Run `git diff src/test/java/com/example/expensetracker/ExpenseServiceTest.java` and read the one changed line.
3. Revert it yourself: `git checkout -- src/test/java/com/example/expensetracker/ExpenseServiceTest.java`. Run `mvn -q test`.

Observe: one deterministic command removed an out-of-scope edit with nothing to re-prompt, no second run to review, and no chance the agent edits something else. Task type matters, so say the evidence aloud: in dotnet/runtime merge success was 84.7% for cleanup and 54.5% for performance work, and METR could not produce a reliable estimate in 2026. A formatter, `git`, and `mvn` already do deterministic work, and security, personal data, and authentication tasks stay with people.

## Step 6: CI Evidence and the Packet Line (1.5 Minutes)

1. Open `.github/workflows/ci.yml`. Point at three things: no `paths:` filter, a job named `test`, and `mvn --batch-mode verify`.
2. Run `mvn --batch-mode verify` locally. This is what the workflow runs. Say what the workflow adds: it runs somewhere other than your machine.
3. If you have a remote, push a branch and show the run. If a Copilot cloud agent opened the pull request instead, its workflows wait for a reviewer to click Approve and run workflows, and a required check with no result blocks the merge.
4. Say the evidence line you would write: tests run, the changed-file list from `git status --short`, CI status, and that the agent's summary is not evidence. The recommendation is advice, and the second reviewer and branch protection decide.

## What Learners Should Observe

- A Microsoft Copilot summary is input to check, and a citation points to a message without proving the claim.
- Durable rules live in one context file each, and task text lives in the issue.
- Work passes between steps through named files: the issue, the plan, the diff.
- A second tool earns its place by adding evidence, and a mutation proves the gap.
- Some fixes are one command, and doing them by hand keeps the scope tight.

## Fallbacks

If Copilot is unavailable, run `10-verify-demo.sh` live and narrate each section, or apply the patches by hand in the order above. If the live agent edits `pom.xml` or an existing test, that becomes your Decision Point 2, so use it. If the reviewer agent does not appear, use Chat with a prompt that restricts it to reading and say plainly that a prompt is weaker than a tool list.

## Reset

```bash
cd ~/demo10 && git checkout -- . && git clean -fdq
```

Takeaway: choose the tool by the oversight artifact it leaves behind, pass work through files, and let your own commands, not the agent's report, decide what goes into the packet.

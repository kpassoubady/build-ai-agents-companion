# Demo 7: Plan, Implement, Review with a Durable File

Session 7: Coordinating Custom Agents without Losing Control

## Goal

Watch three agents that share nothing except a plan file at an explicit path hand work from planning to implementation to review. At each transition, check the evidence a developer inspects and make the decision a developer makes.

## What You Need

- JDK 21 or newer (`java -version`), Maven 3.9 or newer, and a terminal.
- The companion repository, `build-ai-agents-companion`. Run every command from its root folder.
- For the live path only: VS Code with GitHub Copilot signed in. The offline path needs no Copilot and no API key.
- Network access the first time you run `mvn -q test`, so Maven can download JUnit into your local cache.

`day2/demos/07-plan-implement-review-handoff/` contains:

| Path | Use |
| :--- | :--- |
| `HandoffGate.java` | The evidence checks: plan, approval, scope, agent tools, review |
| `project/` | Personal Expense Tracker snapshot with a planner agent, a reviewer agent and a plan that passes the check |
| `project/docs/plans/month-total-plan.md` | The plan file at its explicit path |
| `project/docs/plans/month-total-review.md` | A prepared reviewer output, used if you skip the live reviewer |
| `project/.github/agents/planner.agent.md` | Tools: read, search, edit |
| `project/.github/agents/reviewer.agent.md` | Tools: read, search |
| `implementation/` | The finished implementer output, which you apply in two steps on the offline path |
| `fixtures/month-total-plan-incomplete.md` | A plan that must be rejected |
| `fixtures/reviewer-leaky.agent.md` | A reviewer whose text says read-only but whose tools grant edit and execute |
| `fixtures/month-total-review-uncited.md` | A review that must be rejected |
| `captured-live-run/CAPTURE-TEMPLATE.md` | Template for recording your own live run. No capture is committed |

## Two Paths

- **Live path.** You run the planner (Step 1), optionally the implementer (Step 5), and the reviewer (Step 10) in Copilot. The gates then check what the agents actually left behind. This is the only path where you see agents hand off through a file. Output varies between runs.
- **Offline replay.** Supplied plan, implementation and review files, checked by the same gates. It lets you check the gates without Copilot. It is not a recording of agents: `HandoffGate` never calls a model, and every file the replay uses was supplied with the demo.

You can mix the paths. Each step says what to do on each one.

## How the Gates Work

`HandoffGate.java` is an illustration written by the course authors. It reads the files the agents leave behind and checks them with the Java 21 single-file launcher (`java HandoffGate.java`), so there is no build step. It is not Copilot output, not a GitHub or VS Code feature, and not agent-hub code. Exit code 0 means every check passed, 1 means at least one failed, and 2 means bad usage.

The plan sections (Goal, Acceptance criteria, Files to change, Out of scope, Decisions, Open questions) are a course convention adapted from the agent-hub story and spec contracts. The approval log with a content hash is a course device in the spirit of agent-hub's `00-approvals.md`, not a VS Code feature. Only the Maven and JUnit 5 steps use a build tool.

The agent files use the Copilot harness format: `name`, `description`, `tools`. They omit `handoffs`, `agents`, `target` and `infer`. In the Copilot harness, the handoff is the plan file plus your action of opening the next session and naming the file.

## Setup

Make two copies of the project: `project/` is where the work happens, and `baseline/` stays untouched so the scope check has something to compare against.

```bash
DEMO=day2/demos/07-plan-implement-review-handoff
WORK=$(mktemp -d)
cp -R $DEMO/project $WORK/baseline
cp -R $DEMO/project $WORK/project
echo $WORK
```

Keep using the same terminal, because `$DEMO` and `$WORK` exist only there. In a new terminal, set `DEMO` again and set `WORK` to the folder that `echo` printed.

For the live path, open `$WORK/project` as the VS Code workspace. Check that `planner` and `reviewer` appear in the agent picker.

Optional but recommended, so Step 5 and Step 6 do not stall on a download:

```bash
(cd $WORK/project && mvn -q test)
```

This passes with no output on the unmodified project.

## Steps

### Step 1: Plan (live path)

Do:

1. Select the `planner` agent and send:

```text
Plan a change to ExpenseService: add totalForMonth(YearMonth) returning the sum of amounts in that month, zero if none.
Write the plan to docs/plans/month-total-plan.md using the sections in that file's current layout. Do not touch src/.
```

2. On the offline path, skip this step. The prepared plan is already at that path.

Expect: the planner writes the plan to the named path and leaves `src/` alone. Which plan comes out varies between runs. If the result is unusable, the supplied plan is in `$WORK/baseline/docs/plans/month-total-plan.md`. Copy it over your plan and carry on, knowing that plan is supplied, not agent output.

### Step 2: Reject a weak plan

Do:

```bash
java $DEMO/HandoffGate.java check-plan $DEMO/fixtures/month-total-plan-incomplete.md --project $DEMO/project
```

Expect: `RESULT: REJECTED, 5 finding(s)`. The findings are: no Decisions section (reported twice, as a missing section and as no written decisions), acceptance criteria without commands, a file that does not exist (`MonthlyTotals.java`), and two open questions. Decide which finding would hurt an implementer most.

### Step 3: Inspect the real plan

Do:

```bash
java $DEMO/HandoffGate.java check-plan $WORK/project/docs/plans/month-total-plan.md --project $WORK/project
```

Then read the Decisions section of the plan.

Expect: `RESULT: PASS`. Decisions is where the planner's choices made in chat must be written down. The implementer starts a fresh session and will not see that chat.

### Step 4: Approve the plan (your decision)

Do:

```bash
java $DEMO/HandoffGate.java approve $WORK/project/docs/plans/month-total-plan.md --stage plan --by "$USER" --log $WORK/project/docs/plans/approvals.md
```

Expect: one line logged to `approvals.md` with a timestamp, the stage, your name, the plan path and a SHA-256 hash of the plan. Approving a plan and approving the implementer's tool actions are separate decisions in VS Code.

### Step 5: Implement from the file

Do, on the live path:

1. Open a fresh session. The implementer has no memory of the planning step.
2. Send:

```text
Implement docs/plans/month-total-plan.md. Write the tests first, show them failing, then implement. Touch only the files the plan lists.
```

The live implementation is the longest agent step. If you ran it, skip the rest of this step and Step 6, and go to Step 7.

Do, on the offline path: copy only the test, then run it:

```bash
cp $DEMO/implementation/src/test/java/com/example/expensetracker/ExpenseServiceMonthTest.java $WORK/project/src/test/java/com/example/expensetracker/
(cd $WORK/project && mvn -q test)
```

Expect: a compilation error, `cannot find symbol` for `totalForMonth`. This is the red step, and you confirmed it yourself. An agent can report a red step it never ran.

### Step 6: Add the implementation (offline path)

Do:

```bash
cp $DEMO/implementation/src/main/java/com/example/expensetracker/ExpenseService.java $WORK/project/src/main/java/com/example/expensetracker/
(cd $WORK/project && mvn -q test)
```

Expect: no output and exit code 0. `$WORK/project/target/surefire-reports` shows 3 tests in `ExpenseServiceMonthTest` and 3 in `ExpenseServiceTest`.

### Step 7: Check that the approved plan was followed

Do:

```bash
java $DEMO/HandoffGate.java verify-approval $WORK/project/docs/plans/month-total-plan.md --log $WORK/project/docs/plans/approvals.md
java $DEMO/HandoffGate.java check-scope $WORK/project/docs/plans/month-total-plan.md --baseline $WORK/baseline --project $WORK/project
```

Expect: both print `RESULT: PASS`. `verify-approval` shows the plan you approved is the plan on disk. `check-scope` shows two changed files, both listed in the plan. The scope check compares files against the baseline, not against the implementer's report. On the live path the results depend on what the agents wrote. A gate that fails on real agent output is a finding worth reading, not something to edit away.

### Step 8: Trigger a scope violation, then undo it

Do:

```bash
echo "<!-- extra -->" >> $WORK/project/pom.xml
java $DEMO/HandoffGate.java check-scope $WORK/project/docs/plans/month-total-plan.md --baseline $WORK/baseline --project $WORK/project
cp $WORK/baseline/pom.xml $WORK/project/pom.xml
```

Expect: `FAIL  changed file is in the plan: pom.xml`. Your decision in a real change is one of two: revert the file, or amend the plan and approve again. The last command restores `pom.xml`.

### Step 9: Inspect the reviewer's tools

Do:

```bash
java $DEMO/HandoffGate.java check-agent $DEMO/project/.github/agents/reviewer.agent.md --forbid edit,execute
java $DEMO/HandoffGate.java check-agent $DEMO/fixtures/reviewer-leaky.agent.md --forbid edit,execute
```

Expect: the first prints `RESULT: PASS`. The second prints `RESULT: REJECTED, 3 finding(s)`: its text says it never edits, but its tools list grants `edit` and `execute`. An instruction is not a boundary.

### Step 10: Review (live path)

Do:

1. Open a fresh session, select `reviewer`, and send:

```text
Review the change against docs/plans/month-total-plan.md. Findings must cite AC numbers. List what the plan did not let you verify. End with accept, revise or reject.
```

2. On the offline path, or if the live reviewer is unavailable, read the supplied `project/docs/plans/month-total-review.md` instead.

Expect: findings that cite acceptance criteria as AC1, AC2 and so on, a list of what the reviewer could not verify, and an accept, revise or reject decision. The reviewer has no edit tool, so on the live path its answer appears in chat. To run Step 11 on it, save the text to a file with the sections `## Findings`, `## Could not verify` and `## Human decision`, and pass that path to `check-review`.

### Step 11: Check the review

Do:

```bash
java $DEMO/HandoffGate.java check-review $WORK/project/docs/plans/month-total-review.md --plan $WORK/project/docs/plans/month-total-plan.md
java $DEMO/HandoffGate.java check-review $DEMO/fixtures/month-total-review-uncited.md --plan $WORK/project/docs/plans/month-total-plan.md
```

Expect: `RESULT: PASS`, then `RESULT: REJECTED, 4 finding(s)` for the uncited review: two findings that cite no criterion, no stated gaps, and no decision.

### Step 12: Make the final decision

Do: the prepared review says to accept after you run the plan's commands yourself, because the reviewer cannot execute them. Run them:

```bash
(cd $WORK/project && mvn -q test -Dtest=ExpenseServiceMonthTest#sumsOnlyTheRequestedMonth && mvn -q test -Dtest=ExpenseServiceTest)
```

Expect: no output and exit code 0. The reviewer read the tests and did not see them pass. Your run is the evidence. The decision to accept, revise or reject is yours.

### Step 13: Edit the plan after approval

Do:

```bash
echo "- Extra decision added later." >> $WORK/project/docs/plans/month-total-plan.md
java $DEMO/HandoffGate.java verify-approval $WORK/project/docs/plans/month-total-plan.md --log $WORK/project/docs/plans/approvals.md
```

Expect: `FAIL  plan content matches the approved hash`. A changed plan needs a new approval.

## Takeaway

Agents pass work through a file you can read, each transition has evidence you can check, and the decision at each transition stays with you. Specifically:

- A weak plan fails for named reasons before any code exists.
- The implementer works from a file, not from the planner's chat.
- The red step is something you saw, and the scope check compares a diff, not a claim.
- A reviewer's boundary is its tools list, not its prose.
- Every transition ends in a decision that you made and logged.

## Notes

- The offline replay shows the gates, not agents handing off. Only the live steps (1, 5 and 10) show a handoff through a file. No real live run is committed with this demo. If you want to record one, `captured-live-run/CAPTURE-TEMPLATE.md` describes how.
- Whether Copilot reads `.github/agents` in your harness is not confirmed in the VS Code reference page, and neither is whether the built-in Plan agent writes a plan to a file. That is why Step 1 names the path in the prompt. Permission level names in the picker differ between harnesses.
- The supplied `implementation/` files match the supplied plan. If a live planner lists different files, `check-scope` reports the difference.
- The agent-hub chain referenced in the course slides shows the same pattern at scale. Its agents use Claude Code format and its sync script targets a legacy Copilot folder, so do not install it or run the sync script for this demo.
- `java` reports a version older than 21: install JDK 21. The tool uses switch expressions and `HexFormat`.
- Maven is not installed or the network blocks dependency download: the project needs JUnit from the local Maven cache. Run `mvn -q test` once while you have network access. If it still fails, skip Steps 5, 6 and 12, read the expected output above, and keep in mind that you did not see it run.
- `approve` was run twice: the log is append-only and `verify-approval` uses the last matching line. Start over with a fresh `$WORK`.

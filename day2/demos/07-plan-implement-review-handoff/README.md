# Demo: Plan, Implement, Review with a Durable File

Day 2, Session 7 (Coordinating Custom Agents without Losing Control). Instructor-led, 5 minutes on the Lean Path, about 10 minutes for the full run of show. Slide: "Demo: Plan, Implement, Review". Run every command from the root of the `build-ai-agents-companion` repository.

Goal: three agents that share nothing except a plan file at an explicit path hand work from planning to implementation to review, and at each transition you see the evidence a developer inspects and the decision a developer makes.

Two paths, stated plainly:

- **Primary path, live.** You run the planner (step A1) and the reviewer (step C2) in Copilot, and the implementer (B1) if time allows. The gates then check what the agents actually left behind. This is the only path that shows agents handing off through a file.
- **Fallback, offline replay.** Supplied plan, implementation and review files, checked by the same gates. It is a gate demonstration with supplied artifacts. It is not a recording of agents, and `HandoffGate` never calls a model. If you use it, say so to the room.

## Adaptation Note

`HandoffGate.java` is an illustration written by the course authors. It reads the files the agents leave behind and checks them with the Java 21 single-file launcher (`java HandoffGate.java`), so there is no build step. It is not Copilot output, not a GitHub or VS Code feature, and not agent-hub code. The plan sections (Goal, Acceptance criteria, Files to change, Out of scope, Decisions, Open questions) are a course convention adapted from the agent-hub story and spec contracts. Only the Maven and JUnit 5 steps use a build tool. The approval log with a content hash is a course device in the spirit of agent-hub's `00-approvals.md`, not a VS Code feature.

The agent files use the Copilot harness format: `name`, `description`, `tools`. They omit `handoffs`, `agents`, `target` and `infer`. In the Copilot harness the handoff is the plan file plus your action of opening the next session and naming the file.

## Files

| Path | Use |
| :--- | :--- |
| `README.md` | This runbook |
| `HandoffGate.java` | The evidence checks: plan, approval, scope, agent tools, review |
| `project/` | Personal Expense Tracker snapshot with a planner agent, a reviewer agent and a plan that passes the check |
| `project/docs/plans/month-total-plan.md` | The plan file at its explicit path |
| `project/docs/plans/month-total-review.md` | A prepared reviewer output, used if the live reviewer is unavailable |
| `project/.github/agents/planner.agent.md` | Tools: read, search, edit |
| `project/.github/agents/reviewer.agent.md` | Tools: read, search |
| `implementation/` | The finished implementer output, applied in two steps for the offline path |
| `fixtures/month-total-plan-incomplete.md` | A plan that must be rejected |
| `fixtures/reviewer-leaky.agent.md` | A reviewer whose text says read-only but whose tools grant edit and execute |
| `fixtures/month-total-review-uncited.md` | A review that must be rejected |
| `captured-live-run/CAPTURE-TEMPLATE.md` | Template for the instructor's own captured live run. No capture is committed yet |

## Lean Path (5 Minutes, the Time the Slide Charges)

Use this path in class unless the block has about 6 spare minutes. The full run of show (A to E) is about 10 to 11 minutes. The lean path is the offline replay: supplied plan, implementation and review files checked by the gates. Say so to the room. It shows the gates, not agents handing off.

| Minutes | Step | What the room sees |
| :--- | :--- | :--- |
| 0 to 0.5 | A2 | The incomplete plan is `REJECTED, 5 finding(s)` |
| 0.5 to 1.5 | A3, A4 | The prepared plan passes. You record the approval |
| 1.5 to 2.5 | B2, B3 | Red (`cannot find symbol`), then green |
| 2.5 to 3.25 | B5 | A stray `pom.xml` edit fails `check-scope` |
| 3.25 to 4 | C1 | The leaky reviewer is `REJECTED, 3 finding(s)` |
| 4 to 4.5 | D | A plan edited after approval fails `verify-approval` |
| 4.5 to 5 | | State which decisions were yours |

Skipped on this path: A1, B1 and C2 (live agents), B4 (verify-approval and check-scope before the violation), C3 and C4 (review check and the reviewer's commands), and E (the agent-hub chain, which the slide shows). Run `mvn -q test` once before class so the Maven cache is warm. The 5-minute figure is a course estimate: time it in the pre-class dry run and record the result here. The agent handoff through a file is observed only when you run the live steps, and `captured-live-run/CAPTURE-TEMPLATE.md` is still empty.

## Pre-Class Dry Run (Instructor Checklist)

Do these the day before and write down the result. The items marked unverified were not confirmed by the course research.

1. Open `project/` in VS Code on the delivery account and confirm that `planner` and `reviewer` appear in the agent picker. Which harness reads `.github/agents` is not stated on the VS Code reference page (unverified).
2. Send the planner prompt below once and see whether the agent writes the plan to the named path. Whether the built-in Plan agent produces a file is unverified, which is why this demo names the path in the prompt.
3. Check the live permission level names in the picker. They differ between harnesses.
4. Run every command in the run of show once and compare with the expected output.
5. `java -version` must report 21 or newer. Maven 3.9 or newer.

The offline replay needs no Copilot, so a service outage does not stop the demo. It does not show agents handing off. See "Captured Live Run" below for a real capture, which is a task for the instructor.

## Before Class

```bash
DEMO=day2/demos/07-plan-implement-review-handoff
WORK=$(mktemp -d)
cp -R $DEMO/project $WORK/baseline
cp -R $DEMO/project $WORK/project
echo $WORK
```

Open `$WORK/project` as the VS Code workspace. `baseline/` is the untouched snapshot used for the scope check. Learners have seen the plan file anatomy and the transition table.

## Run of Show

### A. Planner to implementer (3 minutes)

1. (Live, primary path) Select the `planner` agent and send:

   ```text
   Plan a change to ExpenseService: add totalForMonth(YearMonth) returning the sum of amounts in that month, zero if none.
   Write the plan to docs/plans/month-total-plan.md using the sections in that file's current layout. Do not touch src/.
   ```

   Output varies between runs. If the result is unusable, fall back to the prepared file already at that path and say that it is supplied.
2. Reject a weak plan first:

   ```bash
   java $DEMO/HandoffGate.java check-plan $DEMO/fixtures/month-total-plan-incomplete.md --project $DEMO/project
   ```

   Expected: `REJECTED, 5 finding(s)`: no Decisions section, criteria without commands, a file that does not exist, and two open questions. Ask the room which finding would hurt the implementer most.
3. Inspect the real plan:

   ```bash
   java $DEMO/HandoffGate.java check-plan $WORK/project/docs/plans/month-total-plan.md --project $WORK/project
   ```

   Expected: `PASS`. Read the Decisions section aloud. This is where the planner's chat choices must be written down.
4. Your decision. Record the approval:

   ```bash
   java $DEMO/HandoffGate.java approve $WORK/project/docs/plans/month-total-plan.md --stage plan --by "$USER" --log $WORK/project/docs/plans/approvals.md
   ```

   Say that approving a plan and approving the implementer's tool actions are separate decisions in VS Code.

### B. Implementer to reviewer (4 minutes)

1. Open a fresh session. The implementer has no memory of step A. (Live, primary path if time allows; the live implementation is the longest agent step) send: `Implement docs/plans/month-total-plan.md. Write the tests first, show them failing, then implement. Touch only the files the plan lists.`
2. Offline replay (fallback, supplied files), red first. Copy only the test, then run it:

   ```bash
   cp $DEMO/implementation/src/test/java/com/example/expensetracker/ExpenseServiceMonthTest.java $WORK/project/src/test/java/com/example/expensetracker/
   (cd $WORK/project && mvn -q test)
   ```

   Expected: a compilation error, `cannot find symbol` for `totalForMonth`. You confirm the failure yourself. An agent can report a red step it never ran.
3. Add the implementation and run again:

   ```bash
   cp $DEMO/implementation/src/main/java/com/example/expensetracker/ExpenseService.java $WORK/project/src/main/java/com/example/expensetracker/
   (cd $WORK/project && mvn -q test)
   ```

   Expected: no output and exit code 0. `target/surefire-reports` shows 3 tests in `ExpenseServiceMonthTest` and 3 in `ExpenseServiceTest`.
4. Evidence that the plan you approved is the plan that was followed, and that the diff stayed inside it:

   ```bash
   java $DEMO/HandoffGate.java verify-approval $WORK/project/docs/plans/month-total-plan.md --log $WORK/project/docs/plans/approvals.md
   java $DEMO/HandoffGate.java check-scope $WORK/project/docs/plans/month-total-plan.md --baseline $WORK/baseline --project $WORK/project
   ```

   Expected: both `PASS`, with two changed files, both in the plan.
5. Show a scope violation, then undo it:

   ```bash
   echo "<!-- extra -->" >> $WORK/project/pom.xml
   java $DEMO/HandoffGate.java check-scope $WORK/project/docs/plans/month-total-plan.md --baseline $WORK/baseline --project $WORK/project
   cp $WORK/baseline/pom.xml $WORK/project/pom.xml
   ```

   Expected: `FAIL changed file is in the plan: pom.xml`. The decision is yours: revert the file or amend the plan and approve again.

### C. Reviewer to your decision (3 minutes)

1. Inspect the reviewer's tools before you trust it:

   ```bash
   java $DEMO/HandoffGate.java check-agent $DEMO/project/.github/agents/reviewer.agent.md --forbid edit,execute
   java $DEMO/HandoffGate.java check-agent $DEMO/fixtures/reviewer-leaky.agent.md --forbid edit,execute
   ```

   Expected: the first prints `PASS`. The second prints `REJECTED, 3 finding(s)`: its text says it never edits, but its tools list grants `edit` and `execute`. An instruction is not a boundary.
2. (Live, primary path) Open a fresh session, select `reviewer` and send: `Review the change against docs/plans/month-total-plan.md. Findings must cite AC numbers. List what the plan did not let you verify. End with accept, revise or reject.` If the live reviewer is unavailable, read the supplied `project/docs/plans/month-total-review.md` and say that it is supplied.
3. Check the review:

   ```bash
   java $DEMO/HandoffGate.java check-review $WORK/project/docs/plans/month-total-review.md --plan $WORK/project/docs/plans/month-total-plan.md
   java $DEMO/HandoffGate.java check-review $DEMO/fixtures/month-total-review-uncited.md --plan $WORK/project/docs/plans/month-total-plan.md
   ```

   Expected: `PASS`, then `REJECTED, 4 finding(s)` for uncited findings, no stated gaps and no decision.
4. Your decision. The prepared review says to accept after you run the plan's commands yourself, because the reviewer cannot execute them:

   ```bash
   (cd $WORK/project && mvn -q test -Dtest=ExpenseServiceMonthTest#sumsOnlyTheRequestedMonth && mvn -q test -Dtest=ExpenseServiceTest)
   ```

### D. Edit after approval (30 seconds)

```bash
echo "- Extra decision added later." >> $WORK/project/docs/plans/month-total-plan.md
java $DEMO/HandoffGate.java verify-approval $WORK/project/docs/plans/month-total-plan.md --log $WORK/project/docs/plans/approvals.md
```

Expected: `FAIL plan content matches the approved hash`. A changed plan needs a new approval.

### E. The same shape at scale (instructor only, 1 minute)

Show the agent-hub chain from the slide and, if the repository is open, `agents/spec-writer.md` for its "Cite, don't restate" rule and `skills/feature-factory/SKILL.md` for the three checkpoints. The hub is shown as a pattern. Its agents use Claude Code format and its sync script targets a legacy Copilot folder, so do not install it or run the sync script.

## Captured Live Run (instructor task, not yet done)

No real live run is committed with this demo. The authors could not run Copilot when this runbook was revised, so nothing here is, or may be described as, captured live output. The offline replay above is supplied files. A real capture needs the instructor to run steps A1, B1 and C2 once in Copilot and commit the result using `captured-live-run/CAPTURE-TEMPLATE.md`. Until that file is filled in and the gates pass on it, tell learners that the offline replay shows the gates, and that the agent handoff is shown only when you run the live steps.

## What Learners Should Observe

- A weak plan fails for named reasons before any code exists.
- Which parts were live agent output and which were supplied files. The handoff through a file is observed only on the live steps.
- The implementer works from a file, not from the planner's chat.
- The red step is something you saw, and the scope check compares a diff, not a claim.
- A reviewer's boundary is its tools list, not its prose.
- Every transition ends in a decision that you made and logged.

## If Something Fails

- `java` reports a version older than 21: install the pinned JDK. The tool uses switch expressions and `HexFormat`.
- Maven is not installed or the network blocks dependency download: the project needs JUnit from the local Maven cache. Run `mvn -q test` once before class on the delivery machine. If it still fails, skip steps B2 and B3 and show the expected output from this runbook, and say that you did not run it.
- The live agent output is unusable: use the prepared plan, implementation and review files. Say that live output varies.
- `approve` was run twice: the log is append-only and `verify-approval` uses the last matching line. Start over with a fresh `$WORK`.

## Takeaway

Agents pass work through a file you can read, each transition has evidence you can check, and the decision at each transition stays with you.

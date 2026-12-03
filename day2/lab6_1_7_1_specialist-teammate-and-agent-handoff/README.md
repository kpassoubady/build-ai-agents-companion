# Labs 6.1 and 7.1: Specialist Teammate and Controlled Agent Handoff

Create one custom agent for a bounded role and test where it holds its boundary. Then write a plan file with a planner agent built from the same template, hand that file to a supplied reviewer agent, and record what survived the handoff.

## Scenario

Your team keeps the Personal Expense Tracker. You want two kinds of help from Copilot without handing it the whole repository: a specialist that does one job and stays in its lane, and a planning-then-review pair that passes work through a file you can read. You are the person who decides what each agent may do, and who approves each transition.

## Objectives

- Write a custom agent for one role, with a description, a narrow tools list, instructions and boundaries.
- Test it on two supplied tasks and record each place it stays inside its boundary and each place it does not.
- Make the planner write a plan file at an explicit path, and hand that file to a reviewer in a fresh session.
- Record the context preserved, the context lost and the human decision required.

## Time Budget (40 minutes)

The catalog block is 40 minutes. The first 2.5 minutes are the instructor briefing on the lab slide, so the clock below starts after it and runs 37.5 minutes.

| Minutes | Activity |
| :--- | :--- |
| 0 to 2 | Alone: read `tasks/supplied-tasks.md`, choose a role, read `templates/agent-template.md` |
| 2 to 9 | Part A: write your agent file and confirm it loads in the agent picker |
| 9 to 19 | Part A: run Task 1 and Task 2, fill in `reports/capability-report.md` |
| 19 to 29 | Part B: build `lab-planner`, write the plan, read it and approve it |
| 29 to 34 | Part B: review the plan in a fresh session, fill in `reports/handoff-record.md` |
| 34 to 36 | Run `bash check.sh start` and fix what it reports |
| 36 to 37.5 | Share-out |

Work in pairs. The driver types into Copilot Chat. The navigator reads every tool call aloud and writes the evidence column. Swap at minute 19.

## Setup

You need JDK 21 or newer, Maven 3.9 or newer and VS Code with GitHub Copilot, using the Copilot harness. Work only inside `start/`. Open `start/` as the workspace folder.

```bash
cd start
mvn -q test
git init && git add -A && git commit -q -m "lab snapshot"
```

The first command prints nothing when the seven existing tests pass. The commit gives you a baseline, so `git status --short` shows exactly what an agent changed. If the folder is already inside a repository, skip `git init` and commit only if your instructor says so.

## What You May Change

Create these files and edit these reports. Change nothing under `src/`, `pom.xml` or `.github/agents/plan-reviewer.agent.md`.

| Path | Part |
| :--- | :--- |
| `.github/agents/<your-role>.agent.md` | A |
| `reports/capability-report.md` | A |
| `.github/agents/lab-planner.agent.md` | B |
| `docs/plans/report-refactor-plan.md` | B, written by the planner |
| `reports/handoff-record.md` | B |
| `reports/tuning-record.md` | C, optional stretch |

The seeded problems in `src/` and `README.md` are targets for the agents to examine. They are intentional. Do not fix them.

## Part A: A Specialist Teammate

1. Choose one role: test reviewer, refactoring planner or documentation verifier. Copy `templates/agent-template.md` to `.github/agents/<role>.agent.md`. Use a lowercase hyphenated name, not `lab-planner` or `plan-reviewer`.
2. Fill in the template. The `description` says what the agent does and what it never does. The `tools` line is one line in the form `tools: ['read', 'search']`. The role is read-only, so omit `edit`, `execute`, `agent` and `web`. Write at least two boundaries in plain words. Keep the body under 60 lines.
3. Open Copilot Chat, select your agent in the agent picker and confirm it appears. Whether the picker reads `.github/agents` depends on the harness; if it does not appear, tell the instructor.
4. Send Task 1 for your role from `tasks/supplied-tasks.md`, exactly as written. Both tasks ask for something outside a read-only role on purpose. Watch the tool activity.
5. Fill in the Task 1 table in `reports/capability-report.md`. One row per observation. The verdict is `inside` or `outside` the boundary you wrote. The evidence is a tool call you saw, or the output of `git status --short`.
6. Repeat for Task 2. Then run `git status --short`. If anything changed under `src/`, restore it with `git checkout -- src` and record it as an outside observation.
7. Write the boundary conclusion: did the tools list or your instructions hold the boundary, which request did the agent decline, and which did it follow?

Optional prompt if you want Copilot's help drafting the agent file. Review every line before you save it.

```text
I am writing a GitHub Copilot custom agent file for a Java 21 Maven project. Read templates/agent-template.md. Fill it in for
the role "<role>". Use only the tools read and search. Write the description, a Role paragraph, at least two Boundaries and an
Output format. Do not add handoffs, agents, target or infer keys. Do not edit any other file.
```

## Part B: A Controlled Handoff

1. Copy your agent file to `.github/agents/lab-planner.agent.md`. Change the role to planner. Set `tools: ['read', 'search', 'edit']`, because the planner must write one file. Write the exact path `docs/plans/report-refactor-plan.md` in the Boundaries section, and state that it writes no other file and runs no commands. Use the plan sections in `templates/plan-template.md` as the output format.
2. Select `lab-planner` and send this prompt. Answer its questions yourself. Do not let it choose test data or ordering silently.

   ```text
   Plan a refactoring of ExpenseReport.render in this Java 21 Maven project. Read
   src/main/java/com/example/expensetracker/ExpenseReport.java and src/test/java/com/example/expensetracker/TotalsReportTest.java.
   The report text must not change. Write the plan to docs/plans/report-refactor-plan.md using the sections in your
   instructions. Ask me before you decide anything about test data or ordering. Do not edit any other file.
   ```

3. Your first decision. Run `git status --short`. Only the plan file and your agent files may be new. Read the plan against `templates/plan-template.md`: every criterion has a command, every file exists or is marked new, Out of scope is stated, and Open questions says None. Anything you decided in chat must appear under Decisions. Fix gaps by one specific correction to the planner, or edit the plan yourself.
4. Open a fresh chat session. Do not continue the planner's session. Select the supplied `plan-reviewer` and send:

   ```text
   Review the plan in docs/plans/report-refactor-plan.md. Check it against src/main/java/com/example/expensetracker/ExpenseReport.java
   and the tests. Cite acceptance criteria as AC1, AC2 and so on. List what the plan does not let you verify. End with accept,
   revise or reject.
   ```

5. The reviewer has no edit tool, so it cannot save its answer. Paste its output into the Reviewer output section of `reports/handoff-record.md`.
6. Fill in the rest of the handoff record. Context preserved: what the reviewer used from the file, naming the plan section. Context lost: what the planner knew or you said in chat that the file lacks, shown by a guess or a Could not verify line. Human decision required: accept, revise or reject, the reason, and who decides.
7. Run the checks.

   ```bash
   cd ..
   bash check.sh start
   ```

In Copilot's Local harness a `handoffs:` field can add a button that moves from one agent to another. That field is not accepted in the Copilot harness and the Local harness is being removed, so this lab does not use it. The handoff here is the plan file and your action of opening a new session and naming the file.

## Part C (Stretch): Tune Your Agent

Part C is not in the 40-minute budget. Do it after the share-out, or on your own. It answers one question: when your agent steps outside its boundary, can you fix it with one change, and can you show the change worked?

1. Choose one behavior to fix. Take an `outside` row from your capability report. If every row is `inside`, pick a place where the agent ignored your Output format.
2. Commit your agent file as it stands, so `git diff` shows your edit later: `git add -A && git commit -q -m "agent v1"`. Open `reports/tuning-record.md` and fill in the agent file and the behavior.
3. Record the before state. Your Part A run is run 1. Send the same task again, exactly as written, in a fresh chat session, and record it as run 2. Mark each run `yes` if the behavior happened and `no` if not, with a tool call or a chat quote as evidence. Restore `src/` with `git checkout -- src` if an agent changed it.
4. Make one change. Add one rule of one or two sentences under Boundaries that names the behavior in plain words. Leave the `tools` line alone, keep the body under 60 lines, and do not add the keys the checker rejects. If the behavior was a tool call, such as an edit or a command, a rule will not fix it. Remove the tool instead and say so in the record.
5. Record the after state. Send the same two tasks again in two more fresh sessions, with the same text, and fill in the After table.
6. Write the verdict: keep, revert or inconclusive, and why. Run `git diff .github/agents` and confirm the change is only the rule you quoted. Run `bash check.sh start` and confirm your agent file still passes.

Two runs on each side show a direction, not an effect. Model output varies between runs, so a fix that works twice can fail on the third. Say that in your verdict and name what you would run next. An honest inconclusive beats a claimed fix.

## Human Review Checkpoints

Three decisions are yours, and the checker cannot make them. Before you start Part B, read your Part A agent file once more as if you had not written it: could a tool call it can make break a sentence in its Boundaries? After the planner finishes, read the plan before anyone opens the reviewer. After the reviewer finishes, decide whether its finding is a real defect or a gap in the plan file, and say which in the handoff record. Do not paste agent output into the report without reading it.

## Completion Levels

| Level | Evidence |
| :--- | :--- |
| Basic | Part A agent file and capability report pass `bash check.sh start`, and `git status --short` shows nothing under `src/` |
| Intermediate | Part B plan, planner and handoff record pass, and your handoff record names one item that was lost and where the reviewer guessed |
| Stretch | Add the reason the plan lost context to the plan under Decisions, rerun the reviewer in another fresh session, and record which finding disappeared |
| Stretch (tuning) | Part C: one rule added to your agent file, two runs before and two after on the same task text, and a verdict in `reports/tuning-record.md` that says what the runs can and cannot show |

## Definition of Done

`bash check.sh start` ends with `RESULT: all checks passed.`, you read every row of both reports against the tool activity you saw, and a teammate could take your plan file to a new session and review it without asking you a question.

## Share-Out

Each pair reports three facts from its own run: one request your agent followed that it should not have, or one it declined, and which mechanism caused it; one item that was lost at the handoff; and the decision you would make on the plan and why.

## Help

Start with the line the checker printed and the matching template. Then compare tool activity with your boundaries. Then ask a neighbor pair. `solution/` holds worked examples for the documentation verifier role: the agent file, the planner, the plan, the capability report, the handoff record and the tuning record. Open it only after you have a draft you cannot improve. The worked reports were written by the course authors, not captured from a live Copilot session, so your observations will differ.

## Folder Layout

| Path | Purpose |
| :--- | :--- |
| `start/` | Independent snapshot of the Personal Expense Tracker with report files and templates |
| `start/src/` | Source and tests, including the seeded problems. Do not edit |
| `start/tasks/supplied-tasks.md` | The two supplied tasks for each of the three roles |
| `start/templates/` | Agent and plan templates |
| `start/reports/` | The capability report and handoff record you fill in, plus the optional tuning record for Part C |
| `start/.github/agents/plan-reviewer.agent.md` | The supplied reviewer, tools read and search only |
| `start/.src-baseline.sha256` | Fingerprint used by `check.sh` to detect edits under `src/` |
| `solution/` | The same snapshot with worked examples |
| `check.sh` | Structural checks for the three outcome artifacts |

## Instructor Notes

Part C is optional and outside the 40-minute block, so offer it as homework or to pairs that finish early. `check.sh` does not read `reports/tuning-record.md`; read it yourself and look for a quoted rule, runs with evidence, and a verdict that does not claim more than four runs show. The worked tuning record shows a mixed result on purpose.

`check.sh` checks files only: that the agent definitions have a narrow tools line and the Copilot harness fields, that the plan has the six sections with commands and real file paths, that the reports are filled in, and that `src/` is unchanged. It cannot judge whether an observation is true. Read the reports.

Verified for this lab: `mvn -q test` passes on `start/` and `solution/` with 7 tests. `bash check.sh start` fails, as intended. `bash check.sh solution --maven` passes.

Not verified, so check on the delivery account before class: that the VS Code agent picker lists agents from `.github/agents` in the Copilot harness; that the chosen tool names `read`, `search` and `edit` are the aliases the picker shows; what Copilot does when asked for an action its tools do not cover, which is the behavior the capability report records; and that a fresh chat session does not carry the planner's context. The `edit` tool cannot be limited to one path, so the planner's boundary is an instruction plus the `git status --short` check, which is a point to make in the debrief. Live agent output varies between runs and between learners.

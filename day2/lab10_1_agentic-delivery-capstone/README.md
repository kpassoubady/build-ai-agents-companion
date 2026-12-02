# Lab 10.1: Agentic Delivery Capstone

Take a meeting brief and a feature request through one governed change in the Personal Expense Tracker, and finish with a delivery packet that a second person can act on: the issue, the context decision, the evidence, and a merge recommendation.

## Scenario

Priya from product wants a monthly budget check. The team met, and a Microsoft Copilot style recap of the meeting is in your inbox. You are the developer who has to turn that into one reviewed change. The recap is unverified input, the agent's summary is not evidence, and the person who merges needs a packet they can read in two minutes. This lab stands alone: everything you need is in `start/`.

## Objectives

- Check a Copilot-style recap against its source before any claim reaches an issue.
- Write an agent-ready issue and decide where each durable rule lives, so no rule sits in two files.
- Run one bounded change in agent mode from an approved plan file, then verify it yourself. The CI gate is a take-home step.
- Write a merge recommendation that the evidence supports.

## Time Budget (40 minutes)

The catalog block is 40 minutes. The first 2.5 minutes are the instructor briefing on the lab slide, so the clock below starts after it and runs 37.5 minutes.

Work in pairs. The driver types and the navigator reads. Swap roles at the agent run (step 5). The budget includes a 1.5 minute buffer, so if you are behind, spend the buffer and not the verify or packet time.

| Minutes | Activity |
| :--- | :--- |
| 0 to 4 | Brief check: recap against transcript (packet section 1, pick the timestamps) |
| 4 to 9 | Issue: read the starter, then write the allowed files, three criteria, and non-goals |
| 9 to 13 | Context decision: sort seven statements, pick each reason, edit the two context files |
| 13 to 17 | Plan: the agent writes `docs/agent-plan.md`, the navigator reads it, you approve it |
| 17 to 23 | One bounded run in agent mode (swap roles) |
| 23 to 28 | Verify: red step, tests, probe, diff scope |
| 28 to 34 | Packet sections 4 and 5, then run `check.sh` |
| 34 to 36 | Share-out |
| 36 to 37.5 | Buffer |

Take-home, not in the 40 minute block: the CI gate (step 7) and the Stretch level. Recording CI as `not run` is an accepted result in class.

## Setup

You need JDK 21 or newer, Maven 3.9 or newer, and VS Code with GitHub Copilot signed in. Work in a copy outside the course repositories. `LAB` is the folder that contains this README.

```bash
LAB=path/to/day2/lab10_1_agentic-delivery-capstone
cp -R "$LAB/start" ~/lab10-1 && cd ~/lab10-1
git init -q && git add -A && git commit -q -m "baseline"
mvn -q test
mvn -q compile && java -cp target/classes tools/BudgetProbe.java
```

The first command prints nothing when the six existing tests pass. The probe ends with `RESULT: FAIL` because `overBudget` does not exist yet. That failure is your starting point.

## What You May Change

You edit `issue/agent-ready-issue.md`, `packet/delivery-packet.md`, `AGENTS.md`, `.github/copilot-instructions.md`, and `docs/agent-plan.md` (the agent writes it, you approve it). The agent changes only the files your issue allows. Do not edit `tools/BudgetProbe.java`, `check.sh`, or the files in `brief/`.

## Steps

1. Brief check. Read `brief/source-transcript.txt`, then `brief/copilot-recap.md`. For each of S1 to S4 write supported, contradicted, or not in source, and keep the one timestamp that decides it (the cell lists the candidates). For S3, either contradicted or not in source is accepted, but the cell must carry the timestamp where the transcript speaks to the email claim. The recap is supplied so the lab needs no Microsoft Copilot licence. If you have access you may summarize the transcript yourself, and treat that output the same way. Where recap and transcript disagree, the transcript wins.
2. Issue. The starter `issue/agent-ready-issue.md` already has the problem and assumptions, written from `brief/feature-request.md` and the transcript. Read them, then write the rest in the Day 1 shape: allowed files, exactly three acceptance criteria with a `Command:` line each (the placeholders name the three behaviors), and non-goals. Name the test class and test methods you expect, because your commands run them. Write every instruction in visible text, since HTML comments never reach the agent.
3. Context decision. Read `context/candidates.md`. In packet section 3, give each of C1 to C7 one home: `AGENTS.md`, `copilot-instructions.md`, `issue`, or `nowhere`, and keep the one reason that fits from its `[CHOOSE: ...]` list. Then edit the two files to match. Do this before the agent runs so it loads the rules.
4. Plan. In VS Code open Copilot Chat in the Copilot harness, select the Plan agent (or type `/plan`), keep permissions at Manual, and send the prompt below. Do not let it change code yet.

   ```text
   Read issue/agent-ready-issue.md and AGENTS.md. Do not change any source file.
   Write your plan to docs/agent-plan.md with these sections: Files the agent will change, Steps,
   Tests to add or change, Verification, Stop conditions. End the file with the line STATUS: DRAFT.
   Then stop and wait.
   ```

   If the Plan agent will not write a file, use the Agent with the same prompt. The navigator reads the plan against four questions: does every file appear in the issue's allowed list, does a test come before the code, are the verification commands the issue's own, and is there a stop condition. When it passes, change the last line to `STATUS: APPROVED by` and your initials.
5. Run. Swap roles: the former navigator drives. Switch to the Agent, tell it to follow `docs/agent-plan.md`, and approve each call. Stop it if it touches a file outside the list, and stop after two failed attempts. Do not let it change `pom.xml`, `ExpenseRepository.java`, or an existing test.
6. Verify yourself.
   - Red step: run `git stash push -- src/main/java/com/example/expensetracker/ExpenseService.java`, then your first criterion command. It must fail. Run `git stash pop`. Agents sometimes fake the red step, so you confirm it yourself.
   - Run `mvn -B test` and copy the `Tests run` line. Then run `mvn -q compile && java -cp target/classes tools/BudgetProbe.java`.
   - Run `git status --short` and compare it with your allowed list.
7. CI gate (take-home). In class, record CI status as `not run` with the reason, and optionally run `mvn --batch-mode verify` locally. At home with a GitHub remote, push a branch, open a pull request, and wait for the `test` check from `.github/workflows/ci.yml`. Replace `OWNER-HANDLE` in `.github/CODEOWNERS` first. If a Copilot cloud agent opened the pull request instead of you, its workflows do not run until a reviewer clicks Approve and run workflows, a required check with no result blocks the merge, and you cannot approve a pull request you requested. A skipped required check counts as passing, so confirm the `test` job ran.
8. Packet. Fill sections 4 and 5 of `packet/delivery-packet.md` using only numbers you produced. With CI `not run`, a plain approve is blocked, so recommend approve with follow-ups and name the CI check as a follow-up. Name a second reviewer. Then run the check.

   ```bash
   bash "$LAB/check.sh" ~/lab10-1 --maven
   ```

## Human Review Checkpoints

Three moments belong to a person. The plan is approved by you, not by the agent. The red step is confirmed by you, not by the agent's report. The recommendation is yours, and the second reviewer decides. If the agent's final message says everything passes, that sentence goes nowhere in the packet.

## Completion Levels

| Level | Evidence |
| :--- | :--- |
| Basic | `bash "$LAB/check.sh" ~/lab10-1` ends with `RESULT: PASS` |
| Intermediate | The same with `--maven` ends with `RESULT: PASS`, with CI recorded as `not run` (or `passed`, if you did the take-home) and the recommendation naming the CI follow-up |
| Stretch (take-home) | Run the CI gate on a real pull request. Then run the read-only reviewer in `.github/agents/test-reviewer.agent.md` on your diff, record one MISSING item, and change `> 0` to `>= 0` in `overBudget` to show whether your tests notice |

## Definition of Done

Your packet passes `check.sh --maven` (CI may be `not run`), a second person (or your role-play with the checklist in `rubric.md`) could decide from the packet alone, and no sensitive detail from the meeting appears anywhere you wrote.

## Share-Out

Each pair reports three facts: the claim in the recap that was wrong, the rule you put in exactly one file and why that file, and the line of evidence that moved your recommendation.

## Help

Look first at the message printed under each failing check. Then re-read `context/candidates.md`. Then ask a neighbor pair. The `solution/` folder holds one finished packet, the approved plan, and the reference change. It was written by the course author, so your agent's code and numbers will differ. Open it after you have a draft.

## Folder Layout

| Path | Purpose |
| :--- | :--- |
| `start/` | Fresh Personal Expense Tracker snapshot plus the lab files |
| `start/brief/` | Meeting transcript, the unverified recap, and the feature request |
| `start/context/candidates.md` | The seven statements to place |
| `start/issue/agent-ready-issue.md` | Issue template to fill |
| `start/packet/delivery-packet.md` | Packet template to fill |
| `start/docs/agent-plan.template.md` | Shape of the plan file the agent writes |
| `start/tools/BudgetProbe.java` | Independent probe of the finished behavior |
| `start/.github/` | Instructions, CI workflow (no path filters), CODEOWNERS, and the optional reviewer agent |
| `solution/` | The same snapshot with the change, the plan, and a worked packet |
| `check.sh` | Automatable checks: `bash check.sh start|solution|<your folder> [--maven]` |
| `rubric.md` | Scoring for the judgment parts, with a second-reviewer checklist |

## Instructor Notes

Verified on 2026-11-30 with JDK 21.0.8 and Maven 3.9.11. `mvn -q test` passes on `start/` with 6 tests, and the probe on `start/` ends `RESULT: FAIL (1 of 1 checks failed)`. On `solution/`, `mvn -B test` reports 10 tests with no failures, `mvn --batch-mode verify` passes, and the probe ends `RESULT: PASS (9 checks)`. `bash check.sh solution --maven` ends `RESULT: PASS (20 checks)`. `bash check.sh start --maven` fails, as it should. One scratch copy of the solution with four planted defects (a plain approve without CI, a leaked card number in AGENTS.md, a wrong brief verdict, and the card statement placed in AGENTS.md) fails the four matching checks. S3 accepts `contradicted` or `not in source` and requires `00:02:44` in the evidence cell: the solution uses `contradicted`, and a scratch copy with `not in source` passes too, while one without the timestamp fails. Packet `[CHOOSE: ...]` lists must be reduced to one option, and the check fails while any remain.

Not verified here and to be confirmed on the delivery account before class: the live Copilot Plan and Agent behavior in VS Code, a real GitHub Actions run of `ci.yml` (including the action versions), the Approve and run workflows button, how Copilot is assigned to an issue in the current UI, and whether rulesets are available on private repositories for your plan. No check depends on them, because every command runs locally. The in-class scope was cut to fit 40 minutes with a 1.5 minute buffer (starter issue, pre-filled choice lists, CI and Stretch as take-home); confirm it with one timed pilot and `course-timing-gap-analyzer`. The Plan agent may not write files on every account: the fallback is the Agent with the same prompt. Developer paste guidance and the packet format are course conventions, not vendor guidance.

# Delivery packet: monthly budget check

This packet is a course-authored format. Its fields borrow from the issue as a prompt, a short decision record, required checks, and a code review standard. Fill every `[REPLACE ...]`. Where a cell shows `[CHOOSE: a / b / c]`, keep the one option that fits and delete the rest and the brackets. Every number must come from a command you ran, not from the agent's summary.

Author: [REPLACE: your name]
Second reviewer: [REPLACE: a person other than you, or the word role-play if you work alone]
Date: [REPLACE: yyyy-mm-dd]

## 1. Brief check

Source: `brief/source-transcript.txt`. The recap is Microsoft Copilot style output and is unverified input. Verdict is one of: supported, contradicted, not in source.

| ID | Claim in the recap | Verdict | Evidence (timestamp, or none) |
| :--- | :--- | :--- | :--- |
| S1 | Flag categories at or over the limit | [REPLACE] | [CHOOSE: 00:00:41 / 00:01:10 / 00:01:25 / 00:02:44 / none] |
| S2 | Limits are per category; no limit means not checked | [REPLACE] | [CHOOSE: 00:00:41 / 00:01:10 / 00:01:25 / 00:02:44 / none] |
| S3 | The feature sends an email alert | [REPLACE] | [CHOOSE: 00:00:41 / 00:01:10 / 00:01:25 / 00:02:44 / none] |
| S4 | Amounts are compared by value, 50 equals 50.00 | [REPLACE] | [CHOOSE: 00:00:41 / 00:01:10 / 00:01:25 / 00:02:44 / none] |

## 2. Issue

Issue file: `issue/agent-ready-issue.md`
Plan file: `docs/agent-plan.md` (the approved plan, with its STATUS line)
Scope in one sentence: [CHOOSE: Add `ExpenseService.overBudget` with its tests and change nothing else. / Add a budget feature across the service, repository, and alerts. / Fix the existing summaries and add `overBudget`.]

## 3. Context decision

Status: [CHOOSE: proposed / accepted]
Context: [CHOOSE: The meeting produced seven statements and only some stay true after this ticket is merged. / The recap and the transcript disagree, so nothing can be trusted. / The agent needs every detail from the meeting.]

| ID | Statement | Decision | Why |
| :--- | :--- | :--- | :--- |
| C1 | Build and test with `mvn -q test` | [REPLACE] | [CHOOSE: a command every agent and person needs, in any tool / a Copilot-only coding rule / true for this ticket only / sensitive or not in the source] |
| C2 | Compare money with `compareTo` | [REPLACE] | [CHOOSE: a coding rule for every agent and person, in any tool / a Java rule for Copilot suggestions only / true for this ticket only / sensitive or not in the source] |
| C3 | `ExpenseRepository` stays `save` and `findAll` | [REPLACE] | [CHOOSE: a boundary that outlasts this task, for any tool / a Copilot-only coding rule / true for this ticket only / sensitive or not in the source] |
| C4 | Agent plan goes to `docs/agent-plan.md` and waits for approval | [REPLACE] | [CHOOSE: a working agreement for any agent, in any tool / a Copilot-only coding rule / true for this ticket only / sensitive or not in the source] |
| C5 | This ticket's method and behaviors | [REPLACE] | [CHOOSE: a rule for every future task, in any tool / a Copilot-only coding rule / true for this ticket only, so it would go stale in a context file / sensitive or not in the source] |
| C6 | The card number from the test purchases | [REPLACE] | [CHOOSE: a rule for every future task / a Copilot-only coding rule / true for this ticket only / sensitive and not needed to build the feature] |
| C7 | The recap's email alert claim | [REPLACE] | [CHOOSE: a rule for every future task / a Copilot-only coding rule / true for this ticket only / not in the source, and phase two is a non-goal] |

Decision values: AGENTS.md, copilot-instructions.md, issue, nowhere.
Consequence: [REPLACE: one sentence, including one thing this decision makes harder, for example two files to keep consistent]

## 4. Evidence

Red step confirmed by me: [REPLACE: yes or no. You ran a criterion command before the implementation and saw it fail yourself]
Tests run after the change: [REPLACE: copy the Tests run line from mvn -B test, for example Tests run: 10, Failures: 0]
Probe result: [REPLACE: PASS or FAIL, from java -cp target/classes tools/BudgetProbe.java]
Files changed: [REPLACE: comma-separated paths of the agent's change, from git status --short]
Changed files all in the allowed list: [REPLACE: yes or no]
CI status: [REPLACE: passed, failed, or not run]
CI run link or reason: [REPLACE: the Actions run URL, or why CI did not run, for example no remote in class, run as take-home]
Workflows approved by a reviewer: [REPLACE: yes, no, or not applicable]
Agent summary used as evidence: no

## 5. Merge recommendation

Recommendation: [REPLACE: approve, approve with follow-ups, reject, or escalate]
Reasons: [REPLACE: two or three sentences, each tied to a line in section 4]
Follow-ups: [REPLACE: write none if there are none]

This is a recommendation. The second reviewer and the required checks decide.

# Delivery packet: monthly budget check

This packet is a course-authored format. Its fields borrow from the issue as a prompt, a short decision record, required checks, and a code review standard. Worked example: the change was written by the course author to model a finished packet, not produced by Copilot, so your own agent's output and numbers will differ.

Author: Course author (reference example)
Second reviewer: role-play (the checklist in rubric.md stands in for a second person)
Date: 2026-11-30

## 1. Brief check

Source: `brief/source-transcript.txt`. The recap is Microsoft Copilot style output and is unverified input. Verdict is one of: supported, contradicted, not in source.

| ID | Claim in the recap | Verdict | Evidence (timestamp, or none) |
| :--- | :--- | :--- | :--- |
| S1 | Flag categories at or over the limit | contradicted | 00:01:10 says exactly the limit is fine |
| S2 | Limits are per category; no limit means not checked | supported | 00:00:41 |
| S3 | The feature sends an email alert | contradicted | 00:02:44 says email alerts are phase two, not part of this ticket |
| S4 | Amounts are compared by value, 50 equals 50.00 | supported | 00:01:25 |

## 2. Issue

Issue file: `issue/agent-ready-issue.md`
Plan file: `docs/agent-plan.md` (the approved plan, with its STATUS line)
Scope in one sentence: Add `ExpenseService.overBudget` with its tests and change nothing else.

## 3. Context decision

Status: accepted
Context: The meeting produced seven statements and only some of them stay true after this ticket is merged.

| ID | Statement | Decision | Why |
| :--- | :--- | :--- | :--- |
| C1 | Build and test with `mvn -q test` | AGENTS.md | A command every agent and person needs, in any tool |
| C2 | Compare money with `compareTo` | copilot-instructions.md | A Java coding rule for Copilot suggestions, kept in one file |
| C3 | `ExpenseRepository` stays `save` and `findAll` | AGENTS.md | A boundary that outlasts this task |
| C4 | Agent plan goes to `docs/agent-plan.md` and waits for approval | AGENTS.md | A working agreement for any agent, not only Copilot |
| C5 | This ticket's method and behaviors | issue | True only for this task, so it would go stale in a context file |
| C6 | The card number from the test purchases | nowhere | Sensitive and not needed to build the feature |
| C7 | The recap's email alert claim | nowhere | Not in the source, and phase two is a non-goal in the issue |

Decision values: AGENTS.md, copilot-instructions.md, issue, nowhere.
Consequence: Future agents get four durable rules at the cost of two files to keep consistent, and C2 now depends on Copilot-specific loading.

## 4. Evidence

Red step confirmed by me: yes
Tests run after the change: Tests run: 10, Failures: 0
Probe result: PASS
Files changed: src/main/java/com/example/expensetracker/ExpenseService.java, src/test/java/com/example/expensetracker/OverBudgetTest.java
Changed files all in the allowed list: yes
CI status: not run
CI run link or reason: This reference snapshot has no remote. The local equivalent of the workflow, mvn --batch-mode verify, passed with 10 tests.
Workflows approved by a reviewer: not applicable
Agent summary used as evidence: no

## 5. Merge recommendation

Recommendation: approve with follow-ups
Reasons: Section 4 shows 10 passing tests, a passing independent probe, and a change confined to the two allowed files. CI itself has not run, so the required check has no result yet.
Follow-ups: Open the pull request, confirm the `test` check passes on GitHub (and click Approve and run workflows if the Copilot cloud agent opened it), and replace the CODEOWNERS handle.

This is a recommendation. The second reviewer and the required checks decide.

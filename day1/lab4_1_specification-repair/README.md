# Lab 4.1: Specification Repair

Turn a vague request for a small Java feature into a task specification, ask Copilot agent mode for a plan, score the plan against each criterion, and repair the specification once.

## Scenario

The product owner of the Personal Expense Tracker sent one sentence: "People keep asking where their money goes. Can you add something to the expense tracker that shows their biggest expenses?" There is no ticket and nobody to ask until tomorrow. You will write down every decision the request leaves open, then check whether Copilot agent mode planned against those decisions.

## Objectives

- Write a task specification with a goal, constraints, numbered acceptance criteria, a verification command, and stop conditions.
- Score an agent plan against each numbered criterion before any code exists.
- Repair the specification, not the chat, where the plan misses a criterion.

## Time Budget (40 minutes)

| Minutes | Activity |
| :--- | :--- |
| 0 to 3 | Read the request alone. Write down three things an agent would have to guess. |
| 3 to 13 | Write the specification in `docs/specs/top-expenses-spec.md`. Run the verification command yourself. |
| 13 to 18 | Ask agent mode for a plan only. Save it in `docs/specs/top-expenses-plan.md`. |
| 18 to 23 | Score every criterion in `docs/specs/top-expenses-plan-score.md` (Round 1). |
| 23 to 33 | Revise the specification once, ask for the plan again, and score Round 2 for every criterion in the final specification. |
| 33 to 36 | Run the checks and fix what they report. |
| 36 to 40 | Prepare the share-out. |

Work in pairs or threes. One person drives the keyboard and one navigates, and you swap at the 18 minute mark. Each group keeps one shared set of files.

## Setup

Open the `start/` folder as the VS Code workspace. Check the baseline and the failing acceptance check from that folder:

```bash
mvn -q test
bash check/check-spec.sh
```

The first command passes quietly because the tracker already works. That is why it cannot be your verification command: a command that is green before any work cannot detect a missing feature. The second command fails, because the specification, the plan, and the score sheet are still templates. Environment setup (JDK 21, Maven, VS Code with GitHub Copilot) is described in the setup repository (build-ai-agents-setup).

## Files You May Change

| File | Purpose |
| :--- | :--- |
| `docs/specs/top-expenses-spec.md` | Your task specification (template provided) |
| `docs/specs/top-expenses-plan.md` | The plan Copilot gave you, round 1 and round 2 |
| `docs/specs/top-expenses-plan-score.md` | Your scores per criterion, round 1 and round 2 |

Do not change anything under `src/`, `pom.xml`, or `check/`. Do not delete, skip, or weaken tests or the check script to obtain a pass. This lab produces documents; the Java code is untouched so the baseline stays green.

## Steps

### 1. Write the Specification

Read `lab/vague-request.md`. Fill in every section of `docs/specs/top-expenses-spec.md`. The verification command goes in backticks as the first code span under `## Verification` and must be a plain `mvn ... test` command that names the test class for this feature, for example `mvn -q test -Dtest=ExpenseServiceTopExpensesTest`. That class does not exist yet, so run it yourself before you go on and confirm it fails with "No tests matching pattern". A command that already passes cannot detect the feature. Each acceptance criterion must be a numbered line that one JUnit 5 test could check. Avoid words such as "correctly", "properly", and "works", because nothing can be scored against them.

### 2. Ask for a Plan

Open the Copilot chat in agent mode and use this prompt. It limits Copilot to planning and keeps it inside your constraints.

```text
I am working in a Java 21 Maven project with JUnit 5, package com.example.expensetracker.
Read docs/specs/top-expenses-spec.md, ExpenseService.java, ExpenseRepository.java, and
ExpenseServiceTest.java. Produce an implementation plan only and do not edit any file.
For each numbered acceptance criterion, name the plan step that implements it and the
test that checks it, and say so if a criterion cannot be planned. Stay inside the
Constraints section and do not propose changes to existing tests.
```

Paste the plan into `docs/specs/top-expenses-plan.md` under a heading such as "Plan after specification v1".

### 3. Score the Plan

Review checkpoint: read the plan yourself before scoring. Do not ask Copilot to score its own plan. In the Round 1 table of the score sheet, write one row per criterion with the plan step that addresses it and a score of 2, 1, or 0 as defined at the top of the sheet.

### 4. Repair the Specification Once

Choose the criteria the plan missed or only partly covered. Edit the specification so the criterion names the exact method, input, exception, or observable result. Add a new criterion if scoring showed a case nobody had written down. Change `Version` to v2, fill in the `- v2:` line in the revision log, and write the Spec Change section of the score sheet. Ask the same prompt again, save the new plan under "Plan after specification v2", and fill in the Round 2 table for every criterion in the final specification.

Judgment point for the share-out: why does the repair belong in the specification and not in a follow-up chat message?

### 5. Run the Checks

```bash
bash check/check-spec.sh
```

The script confirms that the specification has numbered criteria without vague words, that the verification command names a test class for this feature and fails today for the right reason (a missing or failing test), that a stop condition and a v2 revision entry exist, and that the score sheet covers every criterion in the final specification. Fix what it reports in your documents, not in the script.

## Completion Levels

| Level | What you deliver |
| :--- | :--- |
| Basic | A specification with at least three numbered criteria and a verification command that fails before the work, a saved plan, and a Round 1 score |
| Intermediate | Basic plus one revision of the specification, a second plan, and a Round 2 score that covers every criterion; all checks pass |
| Stretch | Intermediate plus a JUnit 5 test for your criterion 1 added to `ExpenseServiceTest` (not to the class named in your verification command) with `@Disabled("pending topExpenses")`, so the suite stays green; confirm `mvn -q test` still exits 0 |

## Definition of Done

`bash check/check-spec.sh` reports "all checks passed" and exits 0, and you can point to the plan step or missing step for each criterion.

## Share-Out (2 minutes per group)

Name one criterion your plan missed or only partly covered in Round 1, show the exact wording you changed in the specification, and say what the Round 2 plan did differently.

## If You Are Stuck

1. Run `bash check/check-spec.sh` and read the first FAIL line.
2. Ask the pair beside you which criterion they would test first.
3. Hint: a good criterion names a method, an input, and a result that a test can assert, such as "returns an empty list when the repository is empty".
4. Hint: if the plan looks perfect, look for criteria that exist nowhere in your specification, such as ties, empty input, or invalid input.
5. Last resort: compare your structure with the files in `solution/docs/specs/`. The solution is one valid answer, not the only one.

## Solution Contents

| File | Content |
| :--- | :--- |
| `solution/docs/specs/top-expenses-spec.v1.md` | First draft with four criteria |
| `solution/docs/specs/top-expenses-spec.md` | Revised specification, v2, with six criteria |
| `solution/docs/specs/top-expenses-plan.md` | Sample plans for v1 and v2, written by the course authors for illustration and not a recorded Copilot output |
| `solution/docs/specs/top-expenses-plan-score.md` | Round 1 and Round 2 scores |

## Instructor Verification

From either `start/` or `solution/`, run `mvn -q test` and then `bash check/check-spec.sh`. The start folder must fail the check script and the solution folder must pass it.

## Outcome

A reusable specification file in the repository and its scored plan.

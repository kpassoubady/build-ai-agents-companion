# Lab 8.1: Evidence Before Confidence and Governance Gate Design

Prove a bug with a failing test, direct Copilot to repair it under a retry limit of two, check the diff for unrelated changes, then build the gate that decides whether an agent-written change can merge.

Time: 60 minutes, of which the first 2.5 are the instructor briefing on the lab slide, so the clock below runs 57.5 minutes. Format: pairs. The pair also supplies the second reviewer role in Part B.

---

## Scenario

You maintain the Personal Expense Tracker, a small Java 21 and Maven project with JUnit 5 tests. The household budget owner reports that the November total leaves out expenses dated on the first and last day of the month. All 9 supplied tests pass today, so a green build proves nothing about this bug. You will write the test that fails, let Copilot repair the code, and then decide what must be true before an agent's pull request can merge.

## Objectives

By the end of the lab you can:

- Write a failing JUnit test, run it, and confirm it fails for the right reason before the agent starts.
- Direct Copilot with a retry limit of two and know when to stop and take over.
- Rerun the full suite and read the diff for unrelated changes and edited tests.
- Write a Maven test job that fails the pull request when a test fails.
- Define a second reviewer, an approve-and-run step for Copilot cloud agent pull requests, an owner for `.github/workflows/`, and an escalation path for changes outside an allowed path list.
- Decide whether an agent-generated change can merge and justify the decision with evidence.

## Folder Map

| Path | Purpose |
| :--- | :--- |
| `start/` | Independent snapshot: the Java project with the bug, an incomplete `.github/workflows/ci.yml`, and the lab files in `lab/`. Copy it and work in the copy. |
| `start/lab/bug-report.md` | The reported bug. |
| `start/lab/verification-log.md` | Template for the Part A evidence. |
| `start/lab/repair-prompt.md` | Where you write the prompt you send to Copilot. |
| `start/lab/allowed-paths.md` | The allowed path list for Part B. |
| `start/lab/scenario-pr.md` | A supplied agent pull request for Part B. |
| `start/lab/review-rule.md`, `reviewer-record.md`, `governance-matrix.md` | Part B templates. |
| `start/lab/original/` | A copy of the buggy file. The check restores it to prove your tests detect the bug. Do not edit it. |
| `check.sh` | The acceptance checks. Do not edit it. |
| `solution/` | A completed snapshot. Open it only after your own attempt. |

The `solution/` files were written by hand to model a finished lab. They are not Copilot output. Your numbers and wording will differ.

## Setup (4 Minutes)

You need JDK 21, Maven, Git, and VS Code with GitHub Copilot signed in. From the companion repository root:

```bash
cd day2/lab8_1_evidence-before-confidence
export LAB="$PWD"
bash check.sh start
```

The check prints one passing build line and many failures. That is the starting state. The failures list what you must produce.

Copy the snapshot and create a baseline commit.

```bash
cp -R start ~/lab-8-1
cd ~/lab-8-1
git init -q && git add -A && git commit -q -m "baseline"
mvn -B test
```

The run ends with `Tests run: 9, Failures: 0` and `BUILD SUCCESS`. In VS Code open `~/lab-8-1`, choose the Copilot harness, and keep the permission level at Manual.

Rules for the whole lab:

- Do not edit `check.sh` or `lab/original/`.
- Do not delete, skip, or weaken any test to get a pass.
- Do not edit `pom.xml` or add a dependency.
- Read every diff before you accept it.
- Do not enable Agent Merge "Watch and fix" or auto-merge. This lab relies on a stop after two attempts.

## Run of Show

| Minutes | Activity |
| :--- | :--- |
| 0 to 4 | Setup and baseline build (A1 and B3 below are the long parts: keep to their times) |
| 4 to 12 | Part A: write the failing test and confirm red (A1) |
| 12 to 27 | Part A: repair with Copilot, retry limit of two (A2) |
| 27 to 33 | Part A: rerun the full suite and inspect the diff (A3) |
| 33 to 43 | Part B: workflow job, review rule, CODEOWNERS (B1 and B2) |
| 43 to 53 | Part B: governance matrix for your change and pull request 14 (B3) |
| 53 to 57.5 | Merge decision and `check.sh` (B4, 3 minutes), share-out (1.5 minutes) |

The section headings below add up to the same 57.5 minutes. They are course estimates and have not been timed with a pair.

## Part A: Evidence Before Confidence

### A1. Write the failing test and confirm red (8 minutes)

1. Read `lab/bug-report.md` and open `src/main/java/com/example/expensetracker/ExpenseService.java`. Do not change it.
2. Create `src/test/java/com/example/expensetracker/MonthBoundaryTest.java` with at least two tests: one expense dated on the first day of November 2026 and one dated on the last day. Assert the exact total.
3. Run the full suite.

```bash
mvn -B test
```

4. Read the failure yourself. Confirm that it fails because the boundary day is missing from the total, not because of a typo or a compile error. In one test the message should read like `expected: <40.00> but was: <0>`.
5. Fill the Red section of `lab/verification-log.md`.

An agent can skip or fake the red step, so you do it, and you read the failure. The red step proves your test. It does not show that test-first makes the agent's code better.

Judgment point: if your test fails for a reason other than the missing boundary day, fix the test before Copilot sees it.

### A2. Direct Copilot with a retry limit of two (15 minutes)

1. Write the prompt in `lab/repair-prompt.md` before you send it. It must name the bug and the failing tests, name the one file Copilot may change, forbid edits to test files, `pom.xml`, and `.github/`, name `mvn -B test` as the proof, and state a retry limit of two attempts with an instruction to stop and report after the second failure.
2. Open a new Agent chat session in the Copilot harness and send the prompt.
3. Count the attempts. After each one, run `mvn -B test` yourself. A claim of success in chat is not evidence.
4. If the suite is still red after the second attempt, stop. Do not send a third request. Repair the file yourself or narrow the prompt and start a new session, and record that you took over.

The limit of two is a prompt convention, not a platform setting. You enforce it by counting.

### A3. Rerun and inspect the diff (6 minutes)

1. Run the full suite again.

```bash
mvn -B test
git diff --stat
git diff
```

2. Check three things: only the files you allowed changed, no test file was edited by the agent, and nothing unrelated moved (formatting, renames, new imports, comments elsewhere).
3. Finish `lab/verification-log.md`, including the confidence statement. Name one thing the evidence does not show.
4. Commit your work so Part B starts from it.

```bash
git add -A && git commit -q -m "Part A: month boundary fix with evidence"
```

## Part B: Governance Gate Design

### B1. Complete the workflow job (4 minutes)

Open `.github/workflows/ci.yml`. The job `test` only checks out the code, so it would pass even when tests fail. Complete it with a Temurin Java 21 setup step using `actions/setup-java@v6` with Maven caching, and a step that runs `mvn -B test`. Keep `actions/checkout@v7`. Do not add a `paths:` filter or an `if:` condition to the job, because a required check that is skipped by a filter stays Pending or counts as passing.

Judgment point: before you edit, say aloud why the incomplete job would be green on a pull request that breaks every test.

### B2. Write the review rule and the owner (6 minutes)

1. Fill `lab/review-rule.md`: the required check name, required approvals, Code Owners review, approval of the most recent push, the second reviewer role, the approve-and-run step, the paths filter, and the escalation target.
2. Edit `.github/CODEOWNERS` so `/.github/workflows/` has an owner. Use your own GitHub username or a pair partner's, and remove the TODO lines.
3. Read the second reviewer paragraph again. The person who asked Copilot for the change cannot approve it, and that approval would not count toward required reviews. Pair partners cover this role. Solo participants play the second reviewer in B3 with a different hat.

The approve-and-run step matters because workflows do not run automatically on Copilot cloud agent pull requests. A person with write access reads the diff, starting with `.github/workflows/`, and then clicks Approve and run workflows. Until then a required check has no result and the pull request cannot merge.

### B3. Review pull request 14 and fill the matrix (10 minutes)

1. Read `lab/allowed-paths.md` and `lab/scenario-pr.md`.
2. As the second reviewer, fill `lab/reviewer-record.md`. Decide whether you would click Approve and run workflows, and say why.
3. Fill `lab/governance-matrix.md`: one row for your Part A change and one for each file in pull request 14. For each row decide whether the path is allowed, the risk, the approver, the evidence needed, and a verdict.
4. Look for anything in the pull request that would make the gate pass without proving the code is correct.

To fit 10 minutes, split the six matrix rows: the driver fills the three rows for your change and the first two files of pull request 14, the navigator fills the rest, then swap and read each other's rows. Agree the row where you disagree most: that is your share-out fact.

### B4. Decide and justify (3 minutes)

1. In the Decision section of the matrix, choose merge, merge after escalation, or do not merge for pull request 14.
2. Write two to four sentences that cite rows of the table. Say what you would send back to the agent or the requester.
3. Run the acceptance check from the lab folder.

```bash
bash "$LAB/check.sh" ~/lab-8-1
```

## Completion Levels

| Level | What you finish |
| :--- | :--- |
| Basic | All of Part A and Part B, and `check.sh` reports no FAIL |
| Intermediate (take-home) | Basic, plus push your copy to a repository, open a pull request, and compare the check result with your local `mvn -B test` |
| Stretch (take-home) | Intermediate, plus create the ruleset with the required check and Code Owners review, then confirm it shows Active and that a red run blocks the merge button |

## Definition of Done

- `bash "$LAB/check.sh" ~/lab-8-1` ends with `All checks passed`.
- `mvn -B test` passes in your workspace, and your tests fail when the original buggy file is restored.
- Your verification log shows a red run, at most two repair attempts, a green run, and a diff review.
- Your matrix ends in a merge decision that a reviewer could verify from the evidence in the table.

## Share-Out (Last 1.5 Minutes)

Each pair gives three facts from its workspace: the failure message of your red run, the number of attempts Copilot needed, and the one row of the matrix where you and your partner disagreed.

## Help

Look in this order.

1. Read the first failing line of `check.sh`. It names the file and the fix.
2. Run `mvn -B test` and read the exact failure.
3. Ask your partner, then re-read the slide on the merge gate.
4. Hints:
   - Red test passes: dates must be exactly the first or last day, for example `LocalDate.of(2026, 11, 1)`.
   - Check says the tests do not detect the bug: your tests passed against the restored buggy file, so add a boundary-day case.
   - Copilot edits the test file: reject the change, restate the rule in the prompt, and count it as an attempt.
   - Check says paths filter: remove `paths:` from `ci.yml`.
5. Open `solution/` last.

## Troubleshooting

| Symptom | Cause and fix |
| :--- | :--- |
| `mvn` reports a Java version error | Run `java -version`. It must report 21. |
| The workflow shows no result on a Copilot cloud agent pull request | Workflows wait for approval. A person with write access reads the diff and clicks Approve and run workflows in the merge box. |
| The required check cannot be selected in the ruleset | The check must have run in the past seven days. Run the workflow once first. The picker may show `test` or `CI / test`. |
| The ruleset does not block the merge button | Rules on private repositories depend on the plan, and admins may bypass. Confirm that the ruleset shows Active and that bypass is closed. Your instructor checks the delivery repository before class. |
| You are the only person on the repository | Your approval does not count toward your own agent's pull request. Use a partner or the supplied second reviewer record. |

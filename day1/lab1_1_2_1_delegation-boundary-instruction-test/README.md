# Labs 1.1 and 2.1: Delegation Boundary Map and Instruction Behavior Test

Decide which work to hand to Copilot, delegate one safe task and record your decisions, then write an instruction file and measure how it changed what Copilot produced for an identical request.

Time: 40 minutes. Format: pairs, one driver and one navigator, swapping at the midpoint of each part.

---

## Scenario

You maintain the Personal Expense Tracker, a small Java 21 and Maven project with JUnit 5 tests. Your team wants to hand routine work to Copilot, and two questions come first. Which backlog items are safe to hand over, and does the repository's instruction file change what Copilot writes in a way a reviewer can see in a diff? You answer both with evidence from your own workspace.

## Objectives

By the end of the lab you can:

- Classify development tasks as agent-only, human-only, or collaborative and defend each reason.
- Delegate one bounded task with the Plan agent and record each point where you approved, changed, or rejected a step.
- Write a repository instruction file with two checkable rules.
- Save two diffs for an identical request and compare them with numbers, not impressions.

## Folder Map

| Path | Purpose |
| :--- | :--- |
| `start/` | Independent snapshot of the repository plus the lab files. Copy it and work in the copy. |
| `start/lab/part-a-tasks.md` | The ten supplied tasks for Part A. |
| `start/lab/classification.md` | Your Part A classification table. |
| `start/lab/delegation-record.md` | Template for the delegation record. |
| `start/lab/comparison.md` | Template for the Part B comparison. |
| `start/lab/save-diff.sh` | Saves a diff, prints its numbers, and resets `src/`. |
| `check.sh` | The acceptance checks. Do not edit it. |
| `solution/` | A completed snapshot. Open it only after your own attempt. |

The `solution/` diffs were written by hand to model the expected shape of a finished lab. They are not Copilot output. Your diffs will differ.

## Setup (3 Minutes)

You need JDK 21, Maven, Git, and VS Code with GitHub Copilot signed in. From the companion repository root:

```bash
cd day1/lab1_1_2_1_delegation-boundary-instruction-test
export LAB="$PWD"
bash check.sh start
```

The check prints one passing build line and many failures. That is the starting state. The failures list what you must produce.

Copy the snapshot and create a baseline commit.

```bash
cp -R start ~/lab-1-1-2-1
cd ~/lab-1-1-2-1
git init -q && git add -A && git commit -q -m "baseline"
mvn -q test
```

`mvn -q test` prints nothing when all 6 tests pass. In VS Code open `~/lab-1-1-2-1`, choose the Copilot harness, and keep the permission level at Manual.

Rules for the whole lab:

- Do not edit `check.sh`.
- Do not delete, skip, or weaken any test to get a pass.
- Do not edit `pom.xml` or add a dependency unless a step says so.
- Read every diff before you accept it.

## Run of Show

| Minutes | Activity |
| :--- | :--- |
| 0 to 3 | Setup and baseline build |
| 3 to 7 | Part A: classify the ten tasks |
| 7 to 15 | Part A: delegate T1 and write the record |
| 15 to 22 | Part B: baseline run and first diff |
| 22 to 25 | Part B: write two rules |
| 25 to 31 | Part B: repeat the request and second diff |
| 31 to 37 | Comparison, acceptance check, share-out |
| 37 to 40 | Buffer: sharpen a rule and repeat B3 if the second diff shows no difference, otherwise finish early |

The mandatory work totals 37 minutes. The last 3 minutes are a buffer, not extra scope.

## Part A: Delegation Boundary Map

### A1. Classify the ten tasks (4 minutes)

1. Read `lab/part-a-tasks.md`.
2. Decide alone for 60 seconds and fill `lab/classification.md`. Give a reason for each task.
3. Compare with your partner. Revise a classification only when a reason convinces you.

Judgment point: find one task where you and your partner disagree and write down what fact would settle it.

### A2. Delegate one safe task (8 minutes)

Use T1. Choose another agent-only task only if your pair classified T1 differently and can name why.

1. Select the Plan agent, or type `/plan`, in a new chat session.
2. Send a bounded request. For T1:

```text
I am working in a Java 21 and Maven project (plain Java, JUnit 5). Read
src/main/java/com/example/expensetracker/ExpenseService.java.
Add Javadoc to the class and every public method of ExpenseService.
Do not change any code, signatures, tests, or pom.xml.
Explain your plan first, then verify with: mvn -q test
List the files you changed.
```

3. Read the plan before you approve it. Ask: which files, what scope, is there a verification step? Change the plan if it widens the task.
4. Choose Implement Plan. Approve each tool call at Manual permission.
5. Inspect `git diff --stat` and run `mvn -q test` yourself. Commit the result so Part B starts from it.

```bash
git add src && git commit -q -m "Part A: delegated task"
```

6. Fill `lab/delegation-record.md`. Record two decision points, each starting with approved, changed, or rejected.

If you choose a task other than T1, adapt the request to name the exact files and the exact limits.

## Part B: Instruction Behavior Test

### B1. Baseline run (7 minutes)

Do not create `.github/copilot-instructions.md` yet. Open a new chat session and send this request exactly.

```text
Add ExpenseService.listByCategory(Category category), returning the expenses
recorded in that category. Include unit tests.
Verify with: mvn -q test
```

When Copilot finishes, run `mvn -q test`, then save the diff.

```bash
bash lab/save-diff.sh before
```

The script prints `Changed lines before` and `Files touched before`. Copy them into `lab/comparison.md`. It also resets `src/` and `pom.xml` to your Part A commit.

### B2. Write two rules (3 minutes)

Create `.github/copilot-instructions.md` with a short heading and two rules of your own. Write each rule as one sentence that a reviewer could check by reading a diff.

Rule ideas that a diff can show:

- A test naming convention, such as `shouldDoXWhenY`.
- A no-new-dependencies rule for `pom.xml`.
- A layering rule, such as keeping `ExpenseRepository` limited to `save` and `findAll`.
- A location rule, such as putting service tests in `ExpenseServiceTest`.

Hand-write the file. Do not ask Copilot to generate it. Research on context files found no general gain in task success and higher cost, so each rule should target something you can see in a diff. To critique your draft, not rewrite it, you may ask:

```text
Read .github/copilot-instructions.md. For each rule, say whether a reviewer could
confirm it from a diff alone. Do not rewrite the file or add rules.
```

### B3. Repeat the same request (6 minutes)

Open a new chat session so the earlier conversation does not carry over. Send the identical request from B1, word for word. Run `mvn -q test`, then save the diff.

```bash
bash lab/save-diff.sh after
```

Copilot may not follow instructions identically every time. If the second diff shows no difference you can measure, sharpen a rule and repeat B3 in the 3-minute buffer at the end. Overwrite `after.diff`.

### B4. Compare (included in the last 6 minutes)

1. Finish the fields in `lab/comparison.md` with the numbers the script printed. Also fill `Rule tested` (the exact text of one rule from your instruction file) and `Evidence line` (one whole line that only `after.diff` added, copied without the leading `+`).
2. Write one paragraph under `## Comparison`. Name what changed between the two diffs, which rule you think caused it, whether either run failed `mvn -q test`, and whether a rule changed correctness or only style and placement. State what one run each cannot prove.
3. Run the acceptance check from the lab folder.

```bash
bash "$LAB/check.sh" ~/lab-1-1-2-1
```

## Completion Levels

| Level | What you finish |
| :--- | :--- |
| Basic | All of Part A and Part B, and `check.sh` reports no FAIL |
| Intermediate (take-home) | Basic, plus run B3 a second time and note in the comparison what stayed the same and what varied |
| Stretch (take-home) | Intermediate, plus move one rule into `.github/instructions/tests.instructions.md` with `applyTo: "src/test/java/**/*.java"`, rerun, and note which rules still arrive |

## Definition of Done

- `bash "$LAB/check.sh" ~/lab-1-1-2-1` ends with `All checks passed`.
- `mvn -q test` passes in your workspace.
- Your two saved diffs differ in size, files touched, or test names, and your comparison names one rule and quotes one added line that only the after run contains. The check confirms the line is there and the rule is in your file. It cannot prove the rule caused the line, so the paragraph must say what one run cannot show.

## Share-Out (Last 2 Minutes)

Each pair gives three facts from its workspace: one rule, one measured difference between the diffs, and one thing a single run cannot prove. Listen for rules that changed nothing. Those are the useful failures.

## Help

Look in this order.

1. Read the first failing line of `check.sh`. It names the file and the fix.
2. Run `mvn -q test` and read the exact failure.
3. Ask your partner, then re-read the slide on reading a before and after diff.
4. Hints:
   - Missing diff: `save-diff.sh` needs a Git commit and only saves `src/` and `pom.xml`.
   - Diff does not apply: you edited code between the run and the save. Rerun the step.
   - No measurable difference: your rule is too vague. Name a file, a method pattern, or a dependency.
   - Evidence line rejected: it must be a whole added line in `after.diff` that is absent from `before.diff`. Pick a line the rule would cause, such as a test method name matching your naming rule.
5. Open `solution/` last.

## Troubleshooting

| Symptom | Cause and fix |
| :--- | :--- |
| `mvn` reports a Java version error | Run `java -version`. It must report 21. |
| Copilot ignores the new file | Check the path is exactly `.github/copilot-instructions.md` at the repository root. Ask Copilot which instructions it applied, then trust the diff over its answer. |
| Copilot edits `pom.xml` | Reject it. Rerun the request. Consider a no-new-dependencies rule. |
| `check.sh` says a task is not agent-only | Delegate a task you classified agent-only, or change your classification and your reason. |

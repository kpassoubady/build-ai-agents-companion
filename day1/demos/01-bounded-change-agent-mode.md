# Demo 2 - One Bounded Multi-Step Java Change in Agent Mode

Day 1 - Session 1: From Assistive AI to Agentic Development

Goal: Show a plan reviewed before code, each tool call approved at Manual permission, and a diff and test run the instructor verifies independently of the agent's own report.

Run: open a copy of `day1/demos/01-bounded-change-fixture/` in VS Code (see Setup), then follow Steps 1 to 5. Time: about 7 minutes live, only if you pre-warm (see Pre-Warm Before Class).

Requires: JDK 21, Maven, VS Code with GitHub Copilot signed in. No other API key.

## Format Note

The course demo standards are written for scripts that print evidence. This is an instructor live demo in VS Code with Copilot, so the runnable artifact is the Java fixture and the evidence comes from Copilot's plan, the Git diff, and `mvn -q test`. The runbook keeps the single observable goal, a fixed run procedure, no interactive stdin, and a final Takeaway line. Model output differs between runs, so the runbook states what must be true of the result (the verification gates), not exact code.

## Setup (Before Class, 5 Minutes)

```bash
cp -R day1/demos/01-bounded-change-fixture ~/expense-tracker-demo2
cd ~/expense-tracker-demo2
echo "target/" > .gitignore
git init -q && git add -A && git commit -q -m "baseline"
java -version && mvn -q test
```

`java -version` must report 21. `mvn -q test` prints no test failures when the 6 baseline tests pass (JDK 25 may print `Unsafe` warnings; they are not failures). In VS Code open the folder, start a new chat session, select the Copilot harness under Session Target, and leave the permission level at Manual (the default), so every tool call and edit is shown to you and the class sees each step.

The fixture is a copy of the canonical companion `sample-repo` (`Expense`, `Category`, `ExpenseRepository`, `InMemoryExpenseRepository`, `ExpenseService` with `add`, `list`, and `totalByCategory`), the same repository learners set up in Session 0. Keep it identical to the companion copy.

## Pre-Warm Before Class

The Session 1 block is 30 minutes, so this demo gets 7 of them. Plan generation and the implement run are the slow parts, so before class: finish Setup, open the folder, start the chat session at Manual, select the Plan agent, and paste the Step 1 prompt without sending it. Run the whole demo once the day before and keep the resulting `git diff` as a saved patch (`git diff > ~/demo2-baseline.patch`) for the Fallbacks. Live, send the prompt, review the plan against the four questions, and approve each call with only a short name for the stage (understand, act, validate).

## The Change

Add a monthly total per category, next to the existing `totalByCategory()`. One production file changes (`ExpenseService`) plus its test. `ExpenseRepository` stays limited to `save` and `findAll`, the same rule the Session 2 instruction file states, so the filtering happens in the service. The agent still works in several steps (read the files, plan, edit, test, run `mvn`), and the change is bounded, and checkable with one command, which makes it a collaborative delegation: you review the plan, approve steps, and review the diff.

## Step 1: Plan First

1. Select the Plan agent, or type `/plan` in a new session.
2. Send this prompt.

```text
Add a monthly summary to the expense tracker.
Goal: ExpenseService.monthlyTotalByCategory(YearMonth month) returns Map<Category, BigDecimal>,
like totalByCategory() but only for expenses dated in that month.
Constraints: keep ExpenseRepository limited to save and findAll and filter in ExpenseService;
the first and last day of the month are both included; no new dependencies; do not edit pom.xml.
Include categories that have expenses in that month only. Add JUnit 5 tests, including the first and last day of the month.
Verify with: mvn -q test
```

3. Do not implement yet. Read the plan aloud against four questions: Which files? Does it fit the project (repository interface untouched, filtering in the service, no dependency)? What decisions did it make (inclusive bounds, empty categories omitted)? Is there a verification step?

Observe: the plan lists implementation steps, relevant files, and a verification step before any file changes. If the plan omits boundary-day tests or touches `pom.xml`, reply with the correction and let it revise. That correction is the collaborative step the slide describes.

## Step 2: Implement Plan at Manual Permission

1. On the plan card choose Implement Plan.
2. Approve each tool call as it appears. Name the stage out loud: reading files (understand), editing files (act), running `mvn` (validate).
3. Leave the agent running if a test fails. It should diagnose, change, and validate again; narrate that loop.

Observe: the agent reads before it edits, asks for approval at each tool call, and runs the build itself. Stop the agent if it edits `pom.xml`, touches files outside the expense package, or starts a task you did not ask for.

## Step 3: Review the Diff

1. Open Source Control and read each changed file. Do not skim.
2. Run `git diff --stat` and `git status --short`.

Expected shape: `ExpenseService.java` and `ExpenseServiceTest.java` changed; nothing else. If `ExpenseRepository.java` or `InMemoryExpenseRepository.java` changed, the agent broke a constraint. A reference version of the production change is below for comparison; the agent's code can differ and still pass.

```java
// ExpenseService.monthlyTotalByCategory(YearMonth month)
LocalDate first = month.atDay(1);
LocalDate last = month.atEndOfMonth();
Map<Category, BigDecimal> totals = new EnumMap<>(Category.class);
for (Expense expense : repository.findAll()) {
    if (!expense.date().isBefore(first) && !expense.date().isAfter(last)) {
        totals.merge(expense.category(), expense.amount(), BigDecimal::add);
    }
}
return totals;
```

Verification gates to state aloud: `mvn -q test` is green; new JUnit 5 tests exist for the changed behavior; the diff touches only expected files; no new dependency.

## Step 4: Verify Independently

1. In your own terminal (not the agent's) run `mvn -q test`. Silence means pass.
2. Optional, 60 seconds: in `ExpenseService` make the upper-bound check exclusive (in the reference code, change `!expense.date().isAfter(last)` to `expense.date().isBefore(last)`), rerun `mvn -q test`, and show the boundary-day test fail. Then restore the line.

Observe: the second run fails only if the agent's tests assert the last day of the month. A suite that stays green after that mutation does not guard the boundary, so ask the agent to strengthen it.

## Step 5: Hand Off to the Delegation Slide

Do not ask the class to classify the delegation here, because the three types are taught on the next slide ("Three Delegation Types"). Say only: "Remember what each approval point caught: the plan review, each tool call, the diff." Advance to the delegation table, then ask which row this demo was. Expected answer: collaborative (plan review, per-call approval, diff review). The agent-only label would fit a smaller task such as adding tests for existing code. The human-only label would fit authentication work. These labels are course-authored.

## Fallbacks

If Copilot is unavailable or the model drifts badly, apply the reference change above by hand and run Steps 3 and 4 only. If the agent finishes without running tests, ask it to run `mvn -q test`, then still run it yourself. Do not skip Step 4.

## Reset

```bash
git checkout -- . && git clean -fdq
```

Takeaway: the plan, the approvals, and your own test run are the controls; the agent's statement that it finished is not.

# Demo 1.2: One Bounded Multi-Step Java Change in Agent Mode

Session 1: From Assistive AI to Agentic Development

## Goal

Review a plan before any code is written, approve each tool call at Manual permission, and verify the diff and the test run yourself instead of trusting the agent's report.

## What You Need

- JDK 21, Maven, Git, and VS Code with GitHub Copilot signed in. No other API key.
- The companion repository, `build-ai-agents-companion`. Run the Setup commands from its root folder.
- The fixture `day1/demos/01-bounded-change-fixture/`, which is a copy of `sample-repo` (`Expense`, `Category`, `ExpenseRepository`, `InMemoryExpenseRepository`, and `ExpenseService` with `add`, `list` and `totalByCategory`). It is the same project you set up in Session 0.

Model output differs between runs. This guide gives you verification gates, meaning what must be true of the result, not the exact code to expect.

## Setup

About 5 minutes. This demo uses its own copy of the fixture, separate from Demo 1.1:

```bash
cp -R day1/demos/01-bounded-change-fixture ~/expense-tracker-demo2
cd ~/expense-tracker-demo2
echo "target/" > .gitignore
git init -q && git add -A && git commit -q -m "baseline"
java -version && mvn -q test
```

`java -version` must report 21. `mvn -q test` prints no test failures when the 6 baseline tests pass. JDK 25 may print `Unsafe` warnings, which are not failures.

In VS Code, open `~/expense-tracker-demo2` and start a new chat session. Select the Copilot harness under Session Target. Leave the permission level at Manual (the default), so every tool call and edit is shown to you. Run the rest of the commands in a terminal inside `~/expense-tracker-demo2`.

Plan generation and the implement run are the slow parts of this demo.

## The Change

You will add a monthly total per category, next to the existing `totalByCategory()`. One production file changes (`ExpenseService`) plus its test. `ExpenseRepository` stays limited to `save` and `findAll`, the same rule the Session 2 instruction file states, so the filtering happens in the service.

The agent still works in several steps: read the files, plan, edit, test, run `mvn`. The change is bounded and checkable with one command, which makes it a collaborative delegation: you review the plan, approve steps, and review the diff.

## Steps

### Step 1: Plan first

Do:

1. Select the Plan agent, or type `/plan` in a new session.
2. Send this prompt:

```text
Add a monthly summary to the expense tracker.
Goal: ExpenseService.monthlyTotalByCategory(YearMonth month) returns Map<Category, BigDecimal>,
like totalByCategory() but only for expenses dated in that month.
Constraints: keep ExpenseRepository limited to save and findAll and filter in ExpenseService;
the first and last day of the month are both included; no new dependencies; do not edit pom.xml.
Include categories that have expenses in that month only. Add JUnit 5 tests, including the first and last day of the month.
Verify with: mvn -q test
```

3. Do not implement yet. Read the plan against four questions:
   - Which files does it change?
   - Does it fit the project (repository interface untouched, filtering in the service, no dependency)?
   - What decisions did it make (inclusive bounds, empty categories omitted)?
   - Is there a verification step?

Expect: the plan lists implementation steps, relevant files, and a verification step before any file changes. If the plan omits boundary-day tests or touches `pom.xml`, reply with the correction and let it revise. That correction is the collaborative step.

### Step 2: Implement the plan at Manual permission

Do:

1. On the plan card choose Implement Plan.
2. Approve each tool call as it appears. Note which stage each call belongs to: reading files (understand), editing files (act), running `mvn` (validate).
3. If a test fails, leave the agent running. It should diagnose, change, and validate again.

Expect: the agent reads before it edits, asks for approval at each tool call, and runs the build itself. Stop the agent if it edits `pom.xml`, touches files outside the expense package, or starts a task you did not ask for.

### Step 3: Review the diff

Do:

1. Open Source Control and read each changed file. Do not skim.
2. Run `git diff --stat` and `git status --short`.

Expect: `ExpenseService.java` and `ExpenseServiceTest.java` changed, and nothing else. If `ExpenseRepository.java` or `InMemoryExpenseRepository.java` changed, the agent broke a constraint.

Below is a reference version of the production change for comparison. Your agent's code can differ and still pass.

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

Verification gates. Check each one yourself:

- `mvn -q test` is green.
- New JUnit 5 tests exist for the changed behavior.
- The diff touches only expected files.
- No new dependency was added.

### Step 4: Verify independently

Do:

1. In your own terminal (not the agent's) run `mvn -q test`. Silence means pass.
2. Optional, about a minute: in `ExpenseService`, make the upper-bound check exclusive. In the reference code, change `!expense.date().isAfter(last)` to `expense.date().isBefore(last)`. Rerun `mvn -q test` and watch the boundary-day test fail. Then restore the line.

Expect: step 1 passes. In step 2 the run fails only if the agent's tests assert the last day of the month. A suite that stays green after that change does not guard the boundary, so ask the agent to strengthen it.

### Step 5: Look back at your approval points

Do: recall what each approval point caught: the plan review, each tool call, the diff. Then, before you move on to the delegation material in Session 1 (Three Delegation Types), ask yourself which type this demo was.

Expect: collaborative. You reviewed the plan, approved each call, and reviewed the diff. The agent-only label would fit a smaller task such as adding tests for existing code. The human-only label would fit authentication work. These labels are course-authored.

## Takeaway

The plan, the approvals, and your own test run are the controls. The agent's statement that it finished is not.

## Notes

- If Copilot is unavailable or the model drifts badly, apply the reference change above by hand and do Steps 3 and 4 only.
- If the agent finishes without running tests, ask it to run `mvn -q test`, then still run it yourself. Do not skip Step 4.
- Reset the copy at any time, from inside `~/expense-tracker-demo2`:

```bash
git checkout -- . && git clean -fdq
```

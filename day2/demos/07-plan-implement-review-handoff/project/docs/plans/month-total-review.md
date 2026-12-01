# Review: Monthly total for the expense service

Plan reviewed: `docs/plans/month-total-plan.md`. Reviewer: `.github/agents/reviewer.agent.md` (tools: read, search).

## Findings

- AC1: `totalForMonth` filters with `YearMonth.from(expense.date())` and sums with `BigDecimal::add`. Matches the plan.
- AC2: an empty stream reduces to `BigDecimal.ZERO`. Matches the plan.
- AC3: the method calls `Objects.requireNonNull(month, "month")` before any work. Matches the plan.
- AC4: `ExpenseServiceTest` is not modified. Matches the plan.

## Could not verify

- The plan names test commands, but the reviewer cannot run them. It read the tests and did not see them pass.
- The plan does not say whether a month boundary uses the date as stored or a time zone. The code uses the stored date.

## Human decision

Accept after you run the four plan commands yourself and see them pass. Reason: the diff matches the plan and touches only the two planned files.

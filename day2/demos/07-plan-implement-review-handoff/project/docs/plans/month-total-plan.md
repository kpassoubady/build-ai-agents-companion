# Plan: Monthly total for the expense service

Written by: planner agent (`.github/agents/planner.agent.md`). Path: `docs/plans/month-total-plan.md`.

## Goal

Add `ExpenseService.totalForMonth(YearMonth)` so a caller can ask what was spent in one calendar month.

## Acceptance criteria

1. `totalForMonth` sums the amounts of expenses dated inside the given month, across all categories.
   Command: `mvn -q test -Dtest=ExpenseServiceMonthTest#sumsOnlyTheRequestedMonth`
2. `totalForMonth` returns `BigDecimal.ZERO` when no expense falls in the month.
   Command: `mvn -q test -Dtest=ExpenseServiceMonthTest#returnsZeroWhenMonthIsEmpty`
3. `totalForMonth` rejects a null month with a `NullPointerException` whose message is `month`.
   Command: `mvn -q test -Dtest=ExpenseServiceMonthTest#rejectsNullMonth`
4. The three existing `ExpenseServiceTest` tests still pass.
   Command: `mvn -q test -Dtest=ExpenseServiceTest`

## Files to change

- `src/main/java/com/example/expensetracker/ExpenseService.java`
- `src/test/java/com/example/expensetracker/ExpenseServiceMonthTest.java` (new file)

## Out of scope

- No change to `Expense`, `Category`, or either repository class.
- No per-category monthly breakdown and no date-range queries.
- No new dependency in `pom.xml`.

## Decisions

- Amounts stay `BigDecimal`; compare months with `YearMonth.from(expense.date())`.
- An empty month returns zero, not an empty `Optional`, so callers need no null handling.
- The tests are written first and confirmed failing before the method exists.

## Open questions

None

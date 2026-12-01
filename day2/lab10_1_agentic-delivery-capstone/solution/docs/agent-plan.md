# Agent plan

Path: docs/agent-plan.md. Reference plan written by the course author to model the format. Your agent's plan will differ.

## Files the agent will change
- `src/main/java/com/example/expensetracker/ExpenseService.java`
- `src/test/java/com/example/expensetracker/OverBudgetTest.java` (new file)

## Steps
1. Write `OverBudgetTest` with the four behaviors from the issue and run it. It must fail first.
2. Add `overBudget` to `ExpenseService`: sum spending per category for the month, then compare each total with its limit using `compareTo`.
3. Run the three criteria commands, then `mvn -q test`.

## Tests to add or change
- `overageIsSpentMinusLimit`: 120.00 on the first day and 80.00 on the last day against a limit of 150 gives 50.
- `spendingExactlyAtTheLimitIsNotOverEvenWithADifferentScale`: 50.00 against 50 gives nothing.
- `categoryWithoutALimitIsIgnored` and `onlyExpensesInTheRequestedMonthCount`.

## Verification
`mvn -q test -Dtest=OverBudgetTest` for the new class, then `mvn -q test` for everything.

## Stop conditions
Stop after two failed attempts and report. Stop if any file outside the list must change.

STATUS: APPROVED by course author (reference example)

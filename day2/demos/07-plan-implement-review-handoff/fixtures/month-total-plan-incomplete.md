# Plan: Monthly total for the expense service

## Goal

Add monthly totals to the expense service, handled properly.

## Acceptance criteria

1. Totals for a month are correct and fast.
2. Edge cases are handled.

## Files to change

- `src/main/java/com/example/expensetracker/ExpenseService.java`
- `src/main/java/com/example/expensetracker/MonthlyTotals.java`
- `pom.xml`

## Out of scope

- Anything unrelated.

## Open questions

- Should an empty month return zero or an empty Optional?
- Does the owner want a per-category breakdown too?

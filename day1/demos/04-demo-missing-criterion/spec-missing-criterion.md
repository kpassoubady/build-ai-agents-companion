# Specification: Monthly Totals (criterion 4 removed)

Version: v1

## Goal

Let a user see how much they spent in each calendar month so they can compare months. Add one read-only method `totalByMonth()` to `ExpenseService`.

## Constraints

- Edit only `ExpenseService.java` and `ExpenseServiceTest.java`.
- Keep the existing public signatures of `add`, `list`, and `totalByCategory`.
- Add no dependencies. Plain Java 21.
- Do not edit or delete existing tests.

## Acceptance criteria

1. `totalByMonth()` returns one total per calendar month that has expenses, and the totals add up to the sum of all expenses.
2. Months with no expenses are absent.
3. Calling `totalByMonth()` leaves `list()` unchanged.

## Verification

`mvn -q test`

Each criterion gets one JUnit 5 test in `ExpenseServiceTest`.

## Stop conditions

- Stop and ask if a criterion cannot be met without changing a signature listed under Constraints.
- Never edit, delete, skip, or weaken an existing test to make the run pass.

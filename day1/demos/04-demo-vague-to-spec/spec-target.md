# Specification: Monthly Totals

Version: v1

Reference for Demo 4.1. Write your own specification first, in your own words, then compare it with this one. It is a target to check against, not a script to copy.

## Goal

Let a user see how much they spent in each calendar month so they can compare months. Add one read-only method to `ExpenseService`.

## Constraints

- Edit only `ExpenseService.java` and `ExpenseServiceTest.java`.
- Keep the existing public signatures of `add`, `list`, and `totalByCategory`. `ExpenseRepository` stays unchanged.
- Add no dependencies. Plain Java 21.
- Do not edit or delete existing tests.

## Acceptance criteria

1. `ExpenseService.totalByMonth()` returns a `Map<YearMonth, BigDecimal>` with one entry per calendar month that has expenses.
2. Each total is the sum of the amounts of the expenses dated in that month.
3. Expenses in the same month of different years are separate entries: March 2025 and March 2026 are two keys.
4. Months with no expenses are absent from the map.
5. Entries are ordered earliest month first.
6. Calling `totalByMonth()` leaves `list()` unchanged: same expenses, same order, before and after.

## Verification

`mvn -q test`

Each criterion gets one JUnit 5 test in `ExpenseServiceTest`, named `totalByMonth` followed by the behavior.

## Stop conditions

- Stop and ask if a criterion cannot be met without changing a signature listed under Constraints.
- Stop after two failed attempts at the same failing test and report the failure output.
- Never edit, delete, skip, or weaken an existing test to make the run pass.
